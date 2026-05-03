# Account Record CRUD & Atomic Tracking Guide

本文件旨在為後續參與開發的 AI Agents 與人類工程師提供 `account_record` (帳務紀錄) 的核心設計原則與 CRUD 操作指南。

本專案的核心宗旨為 **「資料所有權歸使用者」** 與 **「不可變的原子性追蹤 (Atomic Tracking & Immutability)」**。因此，傳統的 CRUD 在這裡有著截然不同的實作方式。

---

## 1. 核心設計理念 (Core Philosophy)

### 1.1 不可變性 (Immutability) 與帳本模式 (Ledger Pattern)
- 系統採用類似區塊鏈或會計帳本的設計。
- **絕對禁止硬刪除 (Hard Delete)**。
- **絕對禁止直接覆寫 (In-place Update)** 改變交易的金額或性質。
- 所有的變更（修改、刪除）本質上都是「新增 (Insert)」一筆反向紀錄來達成對沖。

### 1.2 關鍵欄位定義 (`AccountRecord`)
- `id` (Long): 系統代理主鍵 (Surrogate Key)。
- `uid` (UUID): 外部曝露的唯一識別碼，API 傳輸皆使用此欄位。
- `txId` (String): 交易批次/群組識別碼。用來綁定「關聯交易」(例如：轉帳會產生兩筆 `account_record`，但共用同一個 `txId`)。
- `version` (Long): 用於 JPA 樂觀鎖 (Optimistic Locking)，防止併發更新衝突。
- `status` (Integer): 狀態碼。`0` 代表生效 (Active)，`1` 代表已沖銷/作廢 (Reversed)，`2` 代表暫存 (Staging，用於批次匯入)。

---

## 2. CRUD 操作實作指南

### 2.1 Create (新增交易)
新增操作分為三種基本型態：存款 (Deposit)、提款 (Withdraw) 與轉帳 (Transfer)。
- **Deposit**: 產生單筆 `amount > 0` 的紀錄。
- **Withdraw**: 產生單筆 `amount < 0` 的紀錄。
  - **[重要]** 必須先取得行鎖 (`lockActiveRecordsByAccountNo` - `SELECT ... FOR UPDATE`) 進行餘額檢查，避免超額提領 (Race Condition)。
- **Transfer**: 產生兩筆紀錄（A 帳戶扣款 `amount < 0`，B 帳戶入帳 `amount > 0`），兩筆紀錄必須共用同一個 `txId`。同樣需取得扣款方的行鎖檢查餘額。

### 2.2 Read (讀取與查詢)
- **列表查詢**: 使用 `Pageable` 進行分頁，預設以 `transactionDate` 降冪排序。
- **單筆詳情 (View Details)**: 
  - **[資安規範]** 系統登入後的頁面**禁止使用 GET 傳輸具備識別性的業務資料 (如 UID)**。
  - 獲取單筆明細必須使用 **POST** 請求 (例如 `POST /api/v1/transactions/details`)，並在 Request Body 中夾帶 UID，同時前端 `fetch` 必須補上 CSRF Token。
- **透明度原則**: 無論是編輯或純查看，前端介面必須完整揭露業務資料 (Tx ID, Batch ID, Transaction Date) 與審計資料 (Created By, Last Modified Date 等)。

### 2.3 Update (原子性修改)
修改一筆已經生效的交易，必須遵循「先沖銷、後重建」的原子性流程：
1. **驗證版本號**: 比對前端傳入的 `version` 與資料庫是否一致 (Optimistic Locking)。
2. **判斷關聯性**: 透過 `txId` 找出所有關聯紀錄。
   - 如果是單筆交易 (Deposit/Withdraw)，直接沖銷舊紀錄並建立一筆新紀錄。
   - 如果是關聯交易 (如 Transfer，`relatedRecords.size() == 2`)，必須**同時沖銷兩側的舊紀錄**，並根據新金額**同時建立兩筆新的紀錄**。
3. **沖銷與重建**: 呼叫 `reverseTransaction` 作廢舊紀錄，隨後 `save` 帶有全新 `txId` 的新紀錄。

### 2.4 Delete (沖銷/作廢)
系統中沒有真正的 Delete，只有 **Reverse (沖銷)**。
- 傳入 `txId`，將所有共用該 `txId` 且狀態為 `0` (Active) 的紀錄標記為 `status = 1` (Reversed)。
- **對沖機制**: 針對每一筆被標記為 Reversed 的紀錄，系統必須自動產生一筆反向紀錄 (金額加上負號)，其 `txId` 前綴為 `REV-`，以抵銷原本交易對帳戶餘額的影響。

---

## 3. 前端開發與資安注意事項

1. **CSRF 防護**:
   - 所有的 POST, PUT, DELETE 請求（包含 SPA 架構下的 `fetch`）都必須從 HTML `<head>` 讀取 `_csrf` 與 `_csrf_header`，並加入 Request Headers 中。
2. **狀態提示與防呆**:
   - **Edit Modal**: 對於 Active 的紀錄，可進行編輯。前端需自動判斷金額正負，顯示 `Income` 或 `Expense` 視覺標籤。
   - **View Details Modal**: 對於 Reversed 的紀錄，必須將所有輸入框設為唯讀 (`readOnly`)，隱藏儲存按鈕，並顯示黃色的警告提示（"This transaction has been reversed..."），避免使用者誤以為還能修改。
3. **金額正負號處理**:
   - 後端的 `AtomicUpdateRequest` DTO 規範 `amount` 為 `@Positive`。
   - 前端在發送更新請求時，必須統一傳送「絕對值」，由後端 `TransactionService` 根據舊紀錄的性質自動恢復正確的正負號。

---

## 4. 結語
未來的 Agents 在開發新功能（例如報表統計、進階查詢）時，請務必基於 `status = 0` (Active) 的條件進行餘額計算與圖表繪製，並嚴格遵守上述的不修改、不硬刪原則。
