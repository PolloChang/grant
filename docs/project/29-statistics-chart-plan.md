# Implement Income/Expense Statistics and Charts

The goal is to provide a graphical statistical analysis of income and expenses for both individual users and organization administrators. This involves creating new backend endpoints to calculate aggregate statistics and integrating Chart.js into the Thymeleaf views to render pie/doughnut charts.

## User Review Required

> [!IMPORTANT]  
> Please review the chosen charting library. We will use **Chart.js** via CDN, as it provides a clean, modern aesthetic that fits well with the existing UI, without requiring an npm build step for this project.

## Open Questions

> [!WARNING]  
> - Do we need to filter statistics by date range (e.g., this month, this year), or is an all-time summary sufficient for this iteration? I will implement an all-time summary by default unless specified.
> - For admins, should the global statistics aggregate across *all* accounts, or should it be filterable by specific accounts? I will start with a global overview and an optional account filter.

## Proposed Changes

### Backend - Data Transfer Objects
#### [NEW] [StatisticsResponse.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/dto/StatisticsResponse.java)
- Create a `Record` class holding `BigDecimal totalIncome` and `BigDecimal totalExpense`.

### Backend - Repository & Service Layer
#### [MODIFY] [AccountRecordRepository.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/repository/AccountRecordRepository.java)
- Add a custom JPQL `@Query` to calculate the sum of positive amounts (income) and negative amounts (expense) for a specific account.
- Add a custom JPQL `@Query` to calculate global income/expense (for Admins).

#### [MODIFY] [TransactionService.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/service/TransactionService.java)
- Add `getStatisticsByAccount(String accountNo)` method.
- Add `getGlobalStatistics(String accountNo)` method (accountNo can be null for all accounts).

### Backend - Controllers
#### [MODIFY] [TransactionController.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/controller/TransactionController.java)
- Add `GET /api/v1/accounts/{accountNo}/statistics` to serve data to normal users.

#### [MODIFY] [AdminAccountController.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/controller/AdminAccountController.java)
- Add `GET /api/v1/admin/transactions/statistics` to serve aggregate data to admins (optionally filtered by accountNo).

---

### Frontend - Views & Scripts
#### [MODIFY] [dashboard.html](file:///home/pollochang/Documents/git/grant/src/main/resources/templates/dashboard.html)
- Include Chart.js via CDN.
- Add a new card container in the `.cards-grid` for the statistical chart.
- Ensure it visually matches the premium design requirements.

#### [MODIFY] [admin/accounts.html](file:///home/pollochang/Documents/git/grant/src/main/resources/templates/admin/accounts.html)
- Include Chart.js via CDN.
- Add a graphical summary section (e.g., above the data tables or in a new "Dashboard" tab) to show organization-wide stats.

#### [MODIFY] [transactions.js](file:///home/pollochang/Documents/git/grant/src/main/resources/static/js/transactions.js)
- Add a function `loadStatistics()` that fetches the stats API and renders the Chart.js pie/doughnut chart.

#### [MODIFY] [admin-accounts.js](file:///home/pollochang/Documents/git/grant/src/main/resources/static/js/admin-accounts.js)
- Add Chart.js rendering logic for the admin portal, hooking into the new `/api/v1/admin/transactions/statistics` endpoint.

## Verification Plan

### Automated Tests
- No new complex business logic, but will ensure the new JPQL queries do not throw syntax errors via context load tests or asking Jules to add test coverage for the repository methods.

### Manual Verification
- Log in as `USER`. Check the dashboard to ensure the income/expense chart loads correctly and dynamically updates when changing accounts.
- Log in as `ORG_ADMIN`. Navigate to the admin portal and verify the global statistics chart renders and reflects accurate sums of all transactions.
