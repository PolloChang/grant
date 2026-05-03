# Automated Test Expansion Plan

**Goal**: Add comprehensive automated tests covering the newly fixed transaction flows, especially:
1. **Withdraw Insufficient Funds** – ensure the `InsufficientFundsException` is thrown and translated to a proper HTTP 400 response with clear message.
2. **Positive Amount Enforcement** – verify that negative amounts entered on the UI are automatically converted to absolute values before reaching the backend, and that the backend rejects non‑positive amounts.
3. **Transaction CRUD** – unit tests for `TransactionService` (deposit, withdraw, transfer) using Mockito and an in‑memory H2 database.
4. **Controller Integration Tests** – using `@SpringBootTest` and `MockMvc` to test the REST endpoints for deposit, withdraw, transfer, and statistics, including role‑based access (FINANCE_ADMIN, ORG_ADMIN).
5. **Statistics Endpoint** – ensure date‑range filtering works correctly and returns proper income/expense totals.
6. **Edge Cases** – concurrent updates, optimistic locking failures, and validation errors.

## Proposed Changes
- **src/test/java/com/grant/financial/service/TransactionServiceTest.java** – unit tests with mocked `AccountRecordRepository`.
- **src/test/java/com/grant/financial/controller/TransactionControllerIT.java** – integration tests with real DB (H2) and `MockMvc`.
- **src/test/java/com/grant/financial/controller/StatisticsControllerIT.java** – tests for the statistics endpoint, covering weekly/monthly/yearly filters.
- **pom.xml / build.gradle** – ensure `testImplementation` includes `org.mockito:mockito-junit-jupiter` and `org.springframework.boot:spring-boot-starter-test`.
- Update CI pipeline (if exists) to run the new tests.

## Open Questions
- None at this moment; Jules can proceed with the above scoped tests.

## User Review Required
> [!IMPORTANT]
> Please confirm that the outlined test coverage meets your expectations before Jules proceeds.
