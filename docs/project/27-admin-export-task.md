# Task: 管理員資料匯出 (Finance Restricted)

## Phase 1: Backend Service & Repository
- [x] 修改 `TransactionService`：新增 `getAllTransactionsList` (不分頁)
- [x] 修改 `ExcelProcessingService`：更新 `exportExcel` 以支援 16 欄位 MOZE 格式

## Phase 2: Controller Layer
- [x] 修改 `AdminAccountController`：
    - [x] 調整 `/transactions` 權限為僅限 `FINANCE_ADMIN`
    - [x] 新增 `/export` 接口 (僅限 `FINANCE_ADMIN`)

## Phase 3: Frontend UI
- [x] 修改 `accounts.html`：
    - [x] 新增「Export to Excel」按鈕
    - [x] 根據角色隱藏/顯示「Audit Trail」分頁 (若使用者非 FINANCE_ADMIN)
- [x] 修改 `admin-accounts.js`：實作 `exportTransactions` 邏輯

## Phase 4: Verification
- [x] 實作 `AdminExportIT.java` 整合測試
- [x] 執行 `./gradlew spotlessApply`
- [x] 執行 `./gradlew test`
- [x] 修正登入異常 (恢復資料庫預設帳號)
- [x] 優化匯出欄位：將「帳戶」改為顯示 `financial_account.account_name`
- [x] 同步 Walkthrough 文件
