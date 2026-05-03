# Automated Test Expansion Walkthrough (Jules)

## Overview
As the SDET (Jules), I have expanded the automated test suite to cover the newly implemented statistics features and the fixes for transaction validation (Math.abs and error messaging).

## Changes Made
- **[MODIFY] `TransactionServiceTest.java`**: Added unit tests for `getStatistics` to verify that the service correctly interacts with the repository and returns the aggregated DTO.
- **[MODIFY] `TransactionControllerTest.java`**:
  - Added test for `GET /api/v1/accounts/{accountNo}/statistics`.
  - Added test for `POST /api/v1/transactions/{accountNo}/withdraw` with **Insufficient Funds** to verify the custom exception is caught and returns a 400 status with the correct JSON error.
  - Added test for **Negative Amount Validation** to ensure the `@Positive` constraint on the request DTO is enforced by Spring Validation.
- **[NEW] `AdminStatisticsControllerTest.java`**:
  - Verified `GET /api/v1/admin/transactions/statistics` returns the correct global totals for a `FINANCE_ADMIN`.
  - Verified RBAC isolation: a `USER` role is forbidden (403) from accessing the admin statistics endpoint.

## Verification Results
- All new and existing tests passed successfully:
```bash
./gradlew test --tests "com.grant.financial.controller.TransactionControllerTest" --tests "com.grant.financial.controller.AdminStatisticsControllerTest" --tests "com.grant.financial.service.TransactionServiceTest"
```
**BUILD SUCCESSFUL** in 6s

## QA Observations
- The `Math.abs` logic in `transactions.js` ensures that negative inputs from users never reach the backend, but I have verified that if they *did* (e.g. direct API call), the backend validation correctly rejects them.
- The `InsufficientFundsException` message is successfully surfaced in the REST response, allowing the UI to show descriptive error messages to the user.
