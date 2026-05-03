# Task: 管理員資料匯出 (Finance Restricted)

## Phase 1: Backend Service & Repository
- [ ] 修改 `TransactionService`：新增 `getAllTransactionsList` (不分頁)
- [ ] 修改 `ExcelProcessingService`：更新 `exportExcel` 以支援 16 欄位 MOZE 格式

## Phase 2: Controller Layer
- [ ] 修改 `AdminAccountController`：
    - [ ] 調整 `/transactions` 權限為僅限 `FINANCE_ADMIN`
    - [ ] 新增 `/export` 接口 (僅限 `FINANCE_ADMIN`)

## Phase 3: Frontend UI
- [ ] 修改 `accounts.html`：
    - [ ] 新增「Export to Excel」按鈕
    - [ ] 根據角色隱藏/顯示「Audit Trail」分頁 (若使用者非 FINANCE_ADMIN)
- [ ] 修改 `admin-accounts.js`：實作 `exportTransactions` 邏輯

## Phase 4: Verification
- [ ] 實作 `AdminExportIT.java` 整合測試
- [ ] 執行 `./gradlew spotlessApply`
- [ ] 執行 `./gradlew test`
- [ ] 同步 Walkthrough 文件
