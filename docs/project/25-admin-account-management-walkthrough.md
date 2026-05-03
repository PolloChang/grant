# Admin Account Management Implementation Walkthrough

## 1. Objective
Implemented a centralized management portal for `FINANCE_ADMIN` and `ORG_ADMIN` to audit and manage organization-wide financial accounts and transaction records, as required by the RFP.

## 2. Changes Summary

### 2.1 Backend (Java / Spring Boot)
- **Repositories**: 
    - `FinancialAccountRepository`: Added `findAllWithUser` with `@Query` and `JOIN FETCH` to efficiently load owners and prevent N+1 issues.
    - `AccountRecordRepository`: Extended `JpaSpecificationExecutor` to support dynamic filtering for audit logs.
- **Services**:
    - `FinancialAccountService`: Added `getAllAccounts(Pageable)` for admin listing.
    - `TransactionService`: Enhanced `getAllTransactions` to support filtering by `accountNo` (fuzzy search) and `minAmount` (absolute value filtering) using JPA Specifications.
- **Controllers**:
    - `AdminAccountController`: New REST controller for organization-wide data access under `/api/v1/admin`.
    - `WebController`: Added `/admin/accounts` route to serve the management UI.
- **Security**:
    - `SecurityConfig`: Updated the security filter chain to allow both `FINANCE_ADMIN` and `ORG_ADMIN` access to `/admin/**` routes.
- **DTOs**:
    - `AdminAccountResponse`: New DTO to include owner information in the account list.

### 2.2 Frontend (Thymeleaf / JavaScript)
- **Templates**:
    - `src/main/resources/templates/admin/accounts.html`: A new admin-specific view with a tabbed interface ("All Accounts" and "Audit Trail").
- **JavaScript**:
    - `src/main/resources/static/js/admin-accounts.js`: Manages async data loading, pagination, and dynamic filtering for the admin portal.
- **UI Integration**:
    - Updated `dashboard.html` to link the "Admin Controls" card to the new portal.

## 3. Security & RBAC
- **Strict Access Control**: Only users with `ROLE_FINANCE_ADMIN` or `ROLE_ORG_ADMIN` can access the `/admin/accounts` page and the `/api/v1/admin/**` endpoints.
- **Regular Users**: Logged-in users with only `ROLE_USER` will receive a 403 Forbidden error if they attempt to access these resources.

## 4. Verification & Testing
- **Integration Tests**: Created `src/test/java/com/grant/financial/security/AdminAccountIT.java` to verify:
    - Successful access for authorized roles.
    - Forbidden access for regular users.
    - Correct functioning of transaction filtering parameters.
- **Manual Verification**:
    - Verified `finance` user (FINANCE_ADMIN) can access the portal and use filters.
    - Verified `admin` user (ORG_ADMIN) has full access.
    - Verified filtering by `accountNo` and `minAmount` correctly narrows down results in the Audit Trail.

## 5. Future Enhancements
- Add "Export All" functionality for administrators to download organization-wide transaction reports in Excel.
- Implement account status toggling (Enable/Disable) directly from the admin interface.
