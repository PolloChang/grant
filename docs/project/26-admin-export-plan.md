# Implementation Plan - Admin Transaction Export to Excel (Finance Restricted)

This plan outlines the implementation of an organization-wide transaction export feature. This feature will be restricted exclusively to the **Finance Administrator (`FINANCE_ADMIN`)**, as per the security boundaries defined in the RFP.

## User Review Required

> [!IMPORTANT]
> **Security Boundary Adjustment**: Previously, the Admin Account Portal was shared between `ORG_ADMIN` and `FINANCE_ADMIN`. In accordance with the RFP, `ORG_ADMIN` should not see detailed transaction amounts. This update will restrict the export and the "Audit Trail" view to users with the `ROLE_FINANCE_ADMIN` role.

> [!IMPORTANT]
> The current `AccountRecord` entity stores most metadata (Merchant, Category, Type) in a concatenated `description` field. The export will attempt to parse these back or provide them in the description column to maintain MOZE format structure, but some detailed field mapping might be lossy if the original import didn't store them in a structured way.

## Proposed Changes

### 1. Backend: Data Access & Processing

#### [MODIFY] [TransactionService.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/service/TransactionService.java)
- Add `getAllTransactionsList(String accountNo, BigDecimal minAmount)` method.
- This method will return a `List<AccountRecord>` instead of a `Page` to allow full export of the filtered set.
- It will use the same `Specification` logic as `getAllTransactions`.

#### [MODIFY] [ExcelProcessingService.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/service/ExcelProcessingService.java)
- Update `exportExcel(List<AccountRecord> records)` to follow the 16-column MOZE format:
    1.  帳戶 (Account)
    2.  幣種 (Currency)
    3.  記錄類型 (Type: 支出/收入/轉出/轉入)
    4.  主類別 (Main Category)
    5.  子類別 (Sub Category)
    6.  金額 (Amount)
    7.  手續費 (Fee)
    8.  折扣 (Discount)
    9.  名稱 (Name)
    10. 商家 (Merchant)
    11. 日期 (Date: yyyy/MM/dd)
    12. 時間 (Time: HH:mm)
    13. 專案 (Project)
    14. 描述 (Description)
    15. 標籤 (Tags)
    16. 對象 (Payer/Payee)

### 2. Backend: API Layer

#### [MODIFY] [AdminAccountController.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/controller/AdminAccountController.java)
- Add `GET /api/v1/admin/export` endpoint.
- **Strict Security**: Apply `@PreAuthorize("hasRole('FINANCE_ADMIN')")` specifically to export and transaction listing endpoints.
- Accept optional filters: `accountNo`, `minAmount`.
- Return `ResponseEntity<byte[]>` with `Content-Disposition: attachment; filename="transactions_export.xlsx"`.
- Media type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`.

### 3. Frontend: User Interface

#### [MODIFY] [accounts.html](file:///home/pollochang/Documents/git/grant/src/main/resources/templates/admin/accounts.html)
- Add an "Export to Excel" button in the `filters-container` of the "Audit Trail" tab.
- Use a premium icon (or text-based button matching the theme).

#### [MODIFY] [admin-accounts.js](file:///home/pollochang/Documents/git/grant/src/main/resources/static/js/admin-accounts.js)
- Implement `exportTransactions()` function.
- It will collect current filter values and trigger a browser download by setting `window.location.href` or using a hidden anchor.

---

## Verification Plan

### Automated Tests
- Create `AdminExportIT.java`:
    - Test that `FINANCE_ADMIN` can download the file.
    - Test that `ORG_ADMIN` is forbidden from downloading (403 Forbidden).
    - Test that `USER` is forbidden from downloading.
    - Verify the exported file contains the expected number of records based on filters.

### Manual Verification
1.  Log in as `finance` (FINANCE_ADMIN).
2.  Navigate to "Admin Controls" -> "Audit Trail".
3.  Apply filters (e.g., Account No).
4.  Click "Export to Excel".
5.  Log in as `admin` (ORG_ADMIN).
6.  Verify that "Audit Trail" and "Export" are inaccessible or restricted.
