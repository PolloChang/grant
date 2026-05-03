# Core CRUD API 擴充實作計畫

本計畫旨在根據 RFP 需求（Phase 2: Core CRUD and Atomic Transaction Logic），擴充並實作核心的 RESTful CRUD API。

## User Review Required

> [!WARNING]
> 本次實作包含 REST API 端點的設計以及「原子性修改 (Atomic Update)」的業務邏輯。
> 在「修改 (Update)」與「刪除 (Delete)」的實作上，為了維持不可變性 (Immutability) 與 ACID，系統不會執行傳統的 SQL `UPDATE` 或 `DELETE`，而是透過 **沖銷 (Reversal)** 機制來處理。請確認此 API 設計與業務流程是否符合您的預期。

## Open Questions

> [!IMPORTANT]
> 1. **修改 (Update) 的範圍定義**：
>    當使用者執行「修改」時，由於我們是透過先「沖銷原交易 (利用 `txId`)」再「新增一筆新交易」來達成原子性修改。如果原交易是一筆「轉帳 (包含轉出與轉入兩筆紀錄)」，目前的修改 API 是否允許直接修改整筆轉帳？還是只能針對「單筆存款/提款」進行修改？
>    *建議*：為求安全，初版 `PUT /api/v1/transactions/{uid}` 先限定只能修改單筆非轉帳紀錄，或透過給定新的正負金額來重塑紀錄。
> 2. **列表查詢分頁 (Pagination)**：
>    `GET /api/v1/accounts/{accountNo}/transactions` 是否需要預設加上 Spring Data 的分頁 (`Pageable`) 支援？
>    *建議*：加上分頁與日期範圍過濾，以避免單一帳戶紀錄過多造成效能瓶頸。

## Proposed Changes

---

### API 層 (Controller & DTO)

#### [NEW] `com/grant/financial/dto/TransactionRequest.java` (及相關子類別)
新增各種 API 請求的 Payload 定義：
*   `DepositRequest` (amount, currency, description)
*   `WithdrawRequest` (amount, currency, description)
*   `TransferRequest` (toAccount, amount, currency, description)
*   `AtomicUpdateRequest` (amount, currency, description, version)

#### [NEW] `com/grant/financial/dto/TransactionResponse.java`
統一的 API 回應格式，包含 `uid`, `txId`, `accountNo`, `amount`, `currency`, `status`, `createdDate`。

#### [NEW] `com/grant/financial/controller/TransactionController.java`
實作 REST 端點：
*   `POST /api/v1/transactions/{accountNo}/deposit` - 存款
*   `POST /api/v1/transactions/{accountNo}/withdraw` - 提款
*   `POST /api/v1/transactions/{accountNo}/transfer` - 轉帳
*   `PUT /api/v1/transactions/{uid}` - 原子性修改 (Atomic Update)
*   `DELETE /api/v1/transactions/tx/{txId}` - 軟刪除 (沖銷整筆交易)
*   `GET /api/v1/accounts/{accountNo}/transactions` - 查詢帳戶明細 (支援分頁)
*   `GET /api/v1/accounts/{accountNo}/balance` - 查詢餘額

---

### 業務邏輯層 (Service)

#### [MODIFY] `com/grant/financial/service/TransactionService.java`
擴充以下方法以支援完整的 CRUD 操作：
1.  **新增 `updateTransaction(UUID uid, AtomicUpdateRequest request)`**：
    *   透過 `uid` 找到原始紀錄。
    *   比對 `version`（樂觀鎖校驗），若不符則拋出 `ObjectOptimisticLockingFailureException` 或自訂例外。
    *   若校驗通過，呼叫現有的 `reverseTransaction(oldRecord.getTxId())` 將舊記錄與其反向紀錄寫入。
    *   建立並儲存一筆全新的 `AccountRecord`，填入 request 中新的金額與描述，並賦予全新的 `txId`。
2.  **新增 `getTransactionsByAccount(String accountNo, Pageable pageable)`**：
    *   提供唯讀的列表查詢，供前端展示帳戶明細。

---

### 資料存取層 (Repository)

#### [MODIFY] `com/grant/financial/repository/AccountRecordRepository.java`
*   新增 `Optional<AccountRecord> findByUid(UUID uid);`
*   新增 `Page<AccountRecord> findByAccountNo(String accountNo, Pageable pageable);`

## Verification Plan

### Automated Tests
1.  **單元測試**：撰寫 `TransactionControllerTest`，驗證各 REST 端點是否正確對應 Service 並回傳 200/400 狀態碼。
2.  **整合測試**：擴充 `TransactionServiceTest`，驗證 `updateTransaction` 是否能正確拋出版本衝突例外，並且在成功時正確產生沖銷紀錄與新紀錄。

### Manual Verification
*   啟動 Spring Boot 應用程式，使用 Postman 或是 IntelliJ 內建的 HTTP Client 測試所有 CRUD 端點。
*   確認 `PUT` 修改操作在故意帶入錯誤的 `version` 時會被拒絕。
