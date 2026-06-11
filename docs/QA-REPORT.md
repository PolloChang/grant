# QA Report: TransactionService Concurrency Vulnerability

## Summary
A high-concurrency integration test reveals that `TransactionService`'s `withdraw` (and similarly `transfer`) methods fail to prevent negative balances under concurrent load. The expected `ObjectOptimisticLockingFailureException` is never thrown, and concurrent requests bypass the balance check.

## Details
The root cause is the way the ledger is implemented: it uses an append-only model for `AccountRecord`.
When `TransactionService.withdraw` checks `getBalance(accountNo)`, it performs a `SELECT SUM(amount)` operation.
Because multiple threads can perform this `SELECT` simultaneously before any `INSERT` occurs, they all read the same starting balance (e.g., `1000.00`). If 50 threads try to withdraw `100.00`, they all perceive the balance as `1000.00`, pass the validation `currentBalance.compareTo(amount) < 0`, and proceed to `INSERT` a `-100.00` record.

The `@Version` annotation on `BaseEntity` triggers JPA's Optimistic Locking mechanism, but this mechanism only protects against concurrent `UPDATE`s or `DELETE`s to the **same entity row**. Since every `deposit`, `withdraw`, or `transfer` simply creates a **new** `AccountRecord` (an `INSERT`), the `@Version` field of existing records is never updated or checked. Thus, optimistic locking never fires.

## Steps to Reproduce
1. Run `TransactionServiceConcurrencyIT`.
2. Observe that 50 threads attempt to withdraw `100.00` concurrently from an account with a `1000.00` initial balance.
3. Over 10 threads succeed, resulting in a final account balance of `-700.00` (or similar negative value depending on thread scheduling).
4. No `ObjectOptimisticLockingFailureException` is observed.

## Recommended Fixes
To resolve this while maintaining the append-only ledger pattern, consider one of the following approaches:
1. **Pessimistic Locking / DB Lock on Account:** Introduce an `Account` entity (separate from `AccountRecord` which is the ledger) with a `balance` or a `@Version` field that is updated with every transaction.
2. **Database Constraint:** Add a materialized view, trigger, or constraint in the database that ensures the `SUM(amount)` for any `account_no` cannot drop below zero.
3. **Application-Level Locks:** Use distributed locks (e.g., Redis or database-based locks via `SELECT ... FOR UPDATE` on an aggregate row) based on `accountNo` before checking balance and inserting records.

## New QA Finding: Test Refactoring

* **Test Methods Renamed**: Fixed several test methods to adhere to the `should_...` naming convention required in the AGENTS.md guidelines.
* **Test Class Fixes**: Fixed `ExcelProcessingServiceTest` and `TransactionServiceTest` assertion/compilation errors that arose due to API changes or missing mock arguments.
* **Added Test**: Included `should_RollbackAllRecords_When_ReversalFailsMidway` in `TransactionServiceTest.java` to test the atomic reversal requirement.

## Test Coverage Update: Controllers
* Added `AccountControllerTest.java` to test user account API endpoints (`GET /api/v1/user/accounts`, `POST /api/v1/user/accounts`, `PUT /api/v1/user/accounts/{uid}`).
* Added `AdminAccountControllerTest.java` to test admin account API endpoints (`GET /api/v1/admin/accounts`, `GET /api/v1/admin/transactions`, `GET /api/v1/admin/export`, `GET /api/v1/admin/transactions/statistics`).
* Added `UserManagementControllerTest.java` to test user management endpoints (`POST /api/v1/admin/users/list`, `POST /api/v1/admin/users/create`, `POST /api/v1/admin/users/details`, `POST /api/v1/admin/users/update`, `POST /api/v1/admin/users/disable`, `POST /api/v1/admin/users/enable`).
* Added `WebControllerTest.java` to test web UI routing (`/login`, `/`, `/onboarding`, `/admin/users`, `/admin/accounts`).
* All newly added tests pass successfully alongside the existing test suite via `./gradlew clean test`.
