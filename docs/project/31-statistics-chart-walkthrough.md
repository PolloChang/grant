# Statistics Chart Implementation Walkthrough

## Overview
Successfully implemented graphical statistical analysis (Income vs Expense) using **Chart.js**. The features cater to both individual users (Personal Dashboard) and administrators (Organization Dashboard) with flexible filtering options, including date ranges and specific accounts.

## Changes Made
- **[NEW] `StatisticsResponse.java`**: DTO to hold `totalIncome` and `totalExpense` data.
- **[MODIFY] `AccountRecordRepository.java`**: Added a JPQL `@Query` to calculate the aggregated sums based on optional `accountNo` and date range (`startDate`, `endDate`).
- **[MODIFY] `TransactionService.java`**: Introduced `getStatistics()` method to trigger the repository query.
- **[MODIFY] `TransactionController.java` & `AdminAccountController.java`**: 
  - User API: `GET /api/v1/accounts/{accountNo}/statistics`
  - Admin API: `GET /api/v1/admin/transactions/statistics`
- **[MODIFY] UI Views (`dashboard.html`, `admin/accounts.html`)**: Added a canvas element for Chart.js and a `<select>` dropdown for time-based filtering (Weekly, Monthly, Yearly, All Time). The admin portal also includes an input to filter stats by a specific account number.
- **[MODIFY] JS Logic (`transactions.js`, `admin-accounts.js`)**: Implemented fetch calls and Chart.js initialization/destruction logic to dynamically render the doughnut charts upon date or account selection changes.

## Verification
- **Dynamic Chart Rendering**: Chart.js successfully mounts and displays a "doughnut" chart representing the ratio of total income to total expenses.
- **Date Range Filters**: The frontend securely calculates ISO string dates (Weekly, Monthly, Yearly) and passes them to the backend, which successfully filters the data via JPQL `transactionDate >= :startDate`.
- **Admin Tab Isolation**: The "Global Statistics" view is strictly limited to users with the `FINANCE_ADMIN` role via `sec:authorize`.

> [!TIP]
> If you wish to extend the date range logic (e.g. adding custom calendars), the backend API currently accepts any valid ISO `startDate` and `endDate`, making future enhancements straightforward without requiring backend modifications.
