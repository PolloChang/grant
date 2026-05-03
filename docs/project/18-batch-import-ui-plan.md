# Phase 3: Batch Excel Import Frontend Implementation

## Goal
Implement the frontend user interface for the Phase 3 大批量 Excel 匯入 (Batch Excel Import) feature. This will allow users to upload Excel files, preview the staging results, and atomically commit or rollback the batch transactions without leaving the Single Page Application (SPA) dashboard.

## Proposed Changes

### HTML & View Changes

#### [MODIFY] [dashboard.html](file:///home/pollochang/Documents/git/grant/src/main/resources/templates/dashboard.html)
- Fix the existing "Download Template" link to point to the correct backend API (`/api/v1/transactions/export`).
- Add an "Upload Excel" button inside the Excel Import card.
- Add a hidden `<input type="file" id="excelFileInput" accept=".xlsx, .xls">` element to trigger the file selection dialog.

#### [MODIFY] [transaction-modals.html](file:///home/pollochang/Documents/git/grant/src/main/resources/templates/components/transaction-modals.html)
- Add a new `batchImportModal` fragment.
- This modal will display the staging results (e.g., "Successfully staged 50 records").
- It will contain two actions:
  - **Commit**: Confirms the batch and writes it to the ledger.
  - **Cancel/Rollback**: Deletes the staged records if the user changes their mind.

### JavaScript SPA Logic

#### [MODIFY] [transactions.js](file:///home/pollochang/Documents/git/grant/src/main/resources/static/js/transactions.js)
- **`uploadExcel()`**: Triggered when a file is selected. It will wrap the file in a `FormData` object, attach the CSRF headers, and `POST` to `/api/v1/transactions/import`.
- **`showBatchModal(batchId, recordsStaged)`**: Opens the confirmation modal upon successful upload.
- **`commitBatch(batchId)`**: Sends a `POST` request to `/api/v1/transactions/import/{batchId}/commit` to finalize the import, then refreshes the transaction list.
- **`cancelBatch(batchId)`**: Sends a `DELETE` request to `/api/v1/transactions/import/{batchId}` to discard the staging data, then closes the modal.

## User Review Required

> [!IMPORTANT]
> The backend Excel parsing logic currently expects the file to match the system's exact layout. If you need any specific visual indicators (like a spinning loader while the Excel is uploading), please let me know, otherwise a standard modal will be used.

## Verification Plan

### Automated Tests
- N/A for frontend UI changes, relying on existing backend unit tests.

### Manual Verification
1. Click "Download Template" to ensure the endpoint works.
2. Click "Upload Excel" and select a valid `.xlsx` file.
3. Verify the staging modal appears showing the correct number of records.
4. Click "Commit" and verify the dashboard transactions table updates automatically.
5. Repeat upload, but click "Cancel", and verify no new transactions are added.
