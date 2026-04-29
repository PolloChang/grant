# Service Layer Testing Specification: Atomic Update

## Overview
This document specifies the testing strategy for the `updateTransaction` logic in `TransactionService`. The goal is to ensure data integrity and atomicity in the financial ledger when a transaction record is modified.

## Test Scenarios

### 1. Happy Path: Successful Update
- **Input**: Valid UID and `AtomicUpdateRequest` with matching version.
- **Expected Behavior**:
    1. Original record is marked as reversed (`status = 1`).
    2. A reversal record is created (`REV-` prefix).
    3. A new record is created with the updated values.
    4. Method returns the new record.

### 2. Error: Record Not Found
- **Input**: UID that does not exist in the repository.
- **Expected Behavior**: Throws `IllegalArgumentException` with message "Record not found".

### 3. Error: Version Mismatch (Optimistic Locking)
- **Input**: `AtomicUpdateRequest` with a version that differs from the database record.
- **Expected Behavior**: Throws `ObjectOptimisticLockingFailureException`.

### 4. Error: Record Not Active
- **Input**: UID of a record that has already been reversed (`status != 0`).
- **Expected Behavior**: Throws `IllegalArgumentException` with message "Only active records can be updated".

### 5. Error: Linked Transaction (e.g. Transfer)
- **Input**: UID of a record that is part of a multi-leg transaction (detected by `txId` count > 1).
- **Expected Behavior**: Throws `IllegalArgumentException` with message "Cannot update linked transaction".

## Implementation Details
- **Technology**: JUnit 5, Mockito.
- **Pattern**: AAA (Arrange, Act, Assert).
- **Class**: `TransactionServiceTest`.
