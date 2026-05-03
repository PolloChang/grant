# Phase 3 Implementation Plan: Atomic Data Import and Excel Export

This document outlines the implementation plan for Phase 3 of the Financial Management System, focusing on the atomic staging, commit, and Excel export features.

## Goal Description

Enable bulk uploading and downloading of financial records via Excel (.xlsx) files while strictly adhering to the ACID and atomicity constraints of the system. The import process will be a two-step "Staging-to-Production" flow:
1. **Shadow Staging**: Parse the Excel file and write records to the database with `status = 2` (Staging) bound to a unique `batchId`.
2. **Atomic Commit**: A user approves the batch, and all staging records for that `batchId` are atomically moved to active (`status = 0`). If linked transfers are unbalanced, the commit fails.

## Key Decisions
1. **Database Expansion**: Adding `batch_id` and `transaction_date` to support batch rollbacks and record the actual business date (decoupled from the DB `created_date`).
2. **Virtual Threads**: Utilizing the application's default Java 21 Virtual Threads per request.
3. **Transfer Match**: Generating `linkId` heuristically during parsing based on matched amount and dates for Transfer (轉帳) records.

## Proposed Changes

### Entity & Database Migration

#### [MODIFY] `BaseEntity.java`
- Add `private String batchId;` to track staging batches.
- Add `private LocalDateTime transactionDate;` to record the actual business date.

#### [NEW] `V2__add_batch_import_columns.sql`
- Add `batch_id` VARCHAR(100) and `transaction_date` TIMESTAMP columns to `account_record` and `account_record_aud` tables.

### DTOs & Payloads
#### [NEW] `BatchImportResponse.java`
- Returns the generated `batchId` and the number of records staged.
#### [NEW] `BatchCommitRequest.java`
- Accepts `batchId` to trigger the atomic commit.

### Service Layer
#### [NEW] `ExcelProcessingService.java`
- Service leveraging Apache POI to parse `.xlsx` files into a list of `AccountRecord` objects.
#### [MODIFY] `TransactionService.java`
- `stageImport(MultipartFile file)`: Stages records.
- `commitBatch(String batchId)`: Commits batch to active status.
- `rollbackBatch(String batchId)`: Reverses staging records.

### Controller Layer
#### [MODIFY] `TransactionController.java`
- `POST /api/v1/transactions/import`
- `POST /api/v1/transactions/import/{batchId}/commit`
- `DELETE /api/v1/transactions/import/{batchId}`
- `GET /api/v1/transactions/export`
