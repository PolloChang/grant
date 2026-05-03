# UI & Account Management Implementation Plan

Based on your feedback, we will expand the UI plan to include **Account Management (Onboarding)** and implement the **SPA Modal design** for transactions. 

Since the current system only uses a string `accountNo` and lacks a formal `Account` entity linked to users, we need to add a dedicated backend entity to support account creation, modification, and user onboarding.

## User Review Required

> [!IMPORTANT]  
> This plan introduces database schema changes (Flyway V4) to support user accounts. Please review the proposed `FinancialAccount` entity and the onboarding flow. 

## Open Questions
None at this moment. The requirements are clear: Onboarding for new users without accounts, and SPA Modals for transaction operations.

## Proposed Changes

### 1. Backend Data & API (Account Management)

#### [NEW] `V4__add_financial_account.sql`
- Create `financial_account` and `financial_account_aud` tables to store user accounts (e.g., "My Wallet", "Bank Account").
- Columns: `id`, `uid`, `tx_id`, `version`, `status`, `account_no` (unique), `account_name`, `currency`, `user_id`.

#### [NEW] `FinancialAccount.java`
- JPA Entity mapping for the new table, extending `BaseEntity` and supporting `@Audited`.

#### [NEW] `AccountService.java` & `AccountController.java`
- APIs for users to manage their accounts:
  - `GET /api/v1/user/accounts` (List user's accounts)
  - `POST /api/v1/user/accounts` (Create new account)
  - `PUT /api/v1/user/accounts/{uid}` (Edit account name)

### 2. Frontend UI (Thymeleaf & SPA)

#### [MODIFY] `WebController.java`
- Add an `/onboarding` route.
- Intercept the `/` (dashboard) route: if the logged-in user has 0 accounts, redirect them to `/onboarding`.

#### [NEW] `onboarding.html`
- A clean, welcoming page shown right after a new user logs in, guiding them to create their very first account (e.g., entering "Cash" or "Bank Account" and selecting a base currency).

#### [MODIFY] `dashboard.html`
- **Account Selector**: Add a dropdown to select which account's transactions to view.
- **SPA Modals**: Integrate Bootstrap/Custom modals for "New Transaction" (Deposit/Withdraw/Transfer).
- **Transaction Table**: Display records dynamically via Javascript.

#### [NEW] `static/js/transactions.js` & `static/js/accounts.js`
- Use Fetch API to perform all CRUD operations (新增, 修改, 刪除, 查詢) asynchronously. 
- Ensure smooth, no-refresh UI updates after saving a transaction or switching accounts.

## Verification Plan

### Automated Tests
- Create `AccountServiceIT` to verify account creation and user isolation.
- Update `SecurityRBAC_IT` to ensure users can only access their own accounts.

### Manual Verification
1. **Onboarding**: Log in with a new user -> verify redirect to `/onboarding` -> Create account -> verify redirect to `/`.
2. **Account Management**: Add a second account and verify switching works.
3. **Transaction CRUD**: Create, Edit, Delete transactions via Modals and verify the dashboard balance and transaction list update instantly without page reloads.
