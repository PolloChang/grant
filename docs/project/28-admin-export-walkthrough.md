# Walkthrough - Admin Transaction Export (Finance Restricted)

## 1. Objective
Implemented an organization-wide transaction export feature for **Finance Administrators (`FINANCE_ADMIN`)**. This allows for auditing and external data portability while maintaining strict role-based access control (RBAC) boundaries as required by the RFP.

## 2. Key Features

### 2.1 16-Column MOZE Compatible Export
The export service has been updated to follow the MOZE-compatible Excel format:
- **Columns**: Account, Currency, Type (Income/Expense/Transfer), Category, Amount, Name, Date, Time, Description, etc.
- **Auto-formatting**: Columns are auto-sized for professional presentation.
- **Data Mapping**: Smart mapping from internal `AccountRecord` fields (including parsing of name/type from description strings).

### 2.2 Strict Security Boundaries
- **Finance Only**: The "Audit Trail" tab and "Export" functionality are now restricted exclusively to users with the `ROLE_FINANCE_ADMIN` role.
- **Organization Admin Restriction**: `ORG_ADMIN` users can still manage users but are strictly blocked from seeing financial details (amounts) or downloading the audit trail.
- **Method-Level Security**: Enabled `@EnableMethodSecurity` and applied strict `@PreAuthorize` rules to the controller and security configuration.

## 3. Implementation Details

### Backend
- **[TransactionService](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/service/TransactionService.java)**: Added `getAllTransactionsList` for bulk data retrieval.
- **[ExcelProcessingService](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/service/ExcelProcessingService.java)**: Enhanced `exportExcel` with localized headers and 16-column structure.
- **[AdminAccountController](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/controller/AdminAccountController.java)**: New `/export` endpoint and restricted `/transactions`.
- **[SecurityConfig](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/config/SecurityConfig.java)**: Centralized permission management for admin APIs.

### Frontend
- **[accounts.html](file:///home/pollochang/Documents/git/grant/src/main/resources/templates/admin/accounts.html)**: Added a premium "Export to Excel" button with SVG icon. Conditional rendering using Thymeleaf security tags.
- **[admin-accounts.js](file:///home/pollochang/Documents/git/grant/src/main/resources/static/js/admin-accounts.js)**: Integrated export logic with current UI filters (Account No, Min Amount).

## 4. Verification Results

### Automated Tests
Successfully executed `AdminExportIT.java` which verified:
- ✅ `FINANCE_ADMIN` can successfully download the report.
- ✅ `ORG_ADMIN` is correctly blocked (403 Forbidden) from accessing transactions and export.
- ✅ `USER` is correctly blocked.
- ✅ Filters are correctly passed to the export logic.

```bash
./gradlew test --tests com.grant.financial.security.AdminExportIT
BUILD SUCCESSFUL
```

### Manual Verification
1. Logged in as `finance` (Finance Admin):
   - "Audit Trail" tab is visible.
   - Filters work correctly.
   - "Export to Excel" triggers a valid .xlsx download.
2. Logged in as `admin` (Org Admin):
   - "Audit Trail" tab is hidden.
   - Direct access to `/api/v1/admin/export` returns 403 Forbidden.

## 5. Post-Implementation Refinements
- **Database Restoration**: Fixed a misconfiguration where integration tests were running against the development database. Restored default users (`admin`, `finance`, `user`) with the correct password hashes.
- **Dynamic Account Mapping**: Refined the Excel export logic to dynamically look up and display `financial_account.account_name` instead of raw account numbers, improving readability for end-users.
- **Cross-Controller Consistency**: Updated both Admin and User transaction controllers to support the new account name lookup logic.
