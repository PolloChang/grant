# Implementation Plan - Phase 4 Security RBAC Testing

This plan outlines the automated testing strategy to verify the security implementation (RBAC) and authentication logic introduced in Phase 4.

## User Review Required

> [!IMPORTANT]
> **Admin Endpoints**: Currently, there are no endpoints mapped under `/api/v1/admin/**` in the codebase, although the `SecurityConfig` protects this path. I will create a dummy `AdminTestController` within the test source set to verify the RBAC rules for `ROLE_FINANCE_ADMIN` and `ROLE_ORG_ADMIN`.

## Proposed Changes

### [Testing] Security Integration Tests

#### [NEW] [SecurityRBAC_IT.java](file:///home/pollochang/Documents/git/grant/src/test/java/com/grant/financial/security/SecurityRBAC_IT.java)
Implement integration tests using `@SpringBootTest` and `MockMvc` to verify:
- **Public Access**: `/login`, `/css/**`, `/js/**` should be accessible without authentication.
- **Authentication Wall**: `/`, `/api/v1/**` should redirect to `/login` or return 401/403 for unauthenticated users.
- **RBAC - User Role**:
    - Users with `ROLE_USER` can access `/api/v1/transactions/**`.
    - Users with `ROLE_USER` CANNOT access `/api/v1/admin/**`.
- **RBAC - Admin Roles**:
    - Users with `ROLE_FINANCE_ADMIN` or `ROLE_ORG_ADMIN` can access `/api/v1/admin/**`.
    - Users with `ROLE_FINANCE_ADMIN` or `ROLE_ORG_ADMIN` CANNOT access `/api/v1/transactions/**` (unless they also have `ROLE_USER`).
- **Form Login**: Verify `/login` handles valid/invalid credentials correctly.

#### [NEW] [AdminTestController.java](file:///home/pollochang/Documents/git/grant/src/test/java/com/grant/financial/security/AdminTestController.java)
A temporary controller in the `src/test` folder to provide endpoints for RBAC verification:
- `GET /api/v1/admin/status` -> Returns 200 OK if authorized.

## Verification Plan

### Automated Tests
- Run the new integration tests:
  ```bash
  ./gradlew test --tests "com.grant.financial.security.*"
  ```
- Ensure all tests pass and correctly identify security violations.

### Manual Verification
- Not required for this task as it is focused on automation.
