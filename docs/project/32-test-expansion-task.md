# Test Expansion Task List (Jules)

- [x] 1. Create `AdminStatisticsControllerTest.java` to test the new statistics REST API (Personal & Admin).
- [x] 2. Update `TransactionServiceTest.java` to include unit tests for `getStatistics`.
- [x] 3. Update `TransactionControllerTest.java` to test error scenarios:
    - [x] Negative amount in withdrawal (should fail validation).
    - [x] Insufficient funds in withdrawal (should return 400 with message).
    - [x] Personal statistics endpoint.
- [x] 4. Add Integration Tests for the `Math.abs` behavior (implicitly tested via REST calls).
- [x] 5. Verify all tests pass using `./gradlew test`.
- [x] 6. Synchronize reports to `docs/project/`.
