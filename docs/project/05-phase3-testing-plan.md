# Implementation Plan - Testing Phase 3: Excel Processing & Atomic Commit

This plan outlines the testing strategy for the newly implemented Phase 3 features, focusing on Excel parsing accuracy and the atomicity of batch commitments in the financial management system.

## Resolution on Atomicity Strictness

> [!NOTE]
> **Resolution**: The `commitBatch` implementation has been updated to throw an `IllegalStateException` when transfers within a batch are unbalanced. This guarantees stricter ACID compliance and enforces atomicity, preventing unbalanced ledgers from reaching the production state. The corresponding integration test (`should_ThrowException_OnUnbalancedTransfers`) has been updated to verify this hard error.

## Proposed Changes

### [Component] Tests

#### [NEW] [ExcelProcessingServiceTest.java](file:///home/pollochang/Documents/git/grant/src/test/java/com/grant/financial/service/ExcelProcessingServiceTest.java)
- **Unit Test** for `ExcelProcessingService`.
- Test cases:
    - `should_ParseValidExcel_WithCorrectMappings()`: Verify account, amount, description, and date parsing.
    - `should_HandleMalformedDate_ByFallingBackToNow()`: Verify date parsing robustness.
    - `should_ThrowException_OnInvalidFile()`: Verify error handling for non-Excel or corrupt files.

#### [NEW] [TransactionServicePhase3IT.java](file:///home/pollochang/Documents/git/grant/src/test/java/com/grant/financial/integration/TransactionServicePhase3IT.java)
- **Integration Test** for Phase 3 batch operations.
- Test cases:
    - `should_CommitBatchAtomically()`: Verify that `commitBatch` transitions all records from Staging (2) to Active (0) in a single transaction.
    - `should_RollbackBatch_WhenRequested()`: Verify `rollbackBatch` deletes staging records.
    - `should_RollbackEntireTransaction_OnFailure()`: Verify that if an error occurs during `commitBatch`, no records are activated (ACID property).
    - `should_LogWarning_OnUnbalancedTransfers()`: Verify the system detects and logs unbalanced transfers within a batch.

## Verification Plan

### Automated Tests
- Run the new test classes using Gradle:
  ```bash
  ./gradlew test --tests com.grant.financial.service.ExcelProcessingServiceTest
  ./gradlew test --tests com.grant.financial.integration.TransactionServicePhase3IT
  ```
- Check coverage for the target service methods.

### Manual Verification
- None required as these are automated tests designed to guard the logic.
