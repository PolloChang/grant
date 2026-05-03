# UI & Account Management Implementation Tasks

- [ ] Backend: Database & Entity
    - [ ] [NEW] Create `V5__add_financial_account.sql` for schema migration.
    - [ ] [NEW] Create `FinancialAccount` entity.
    - [ ] [NEW] Create `FinancialAccountRepository`.
- [ ] Backend: Business Logic & API
    - [ ] [NEW] Create `FinancialAccountService`.
    - [ ] [NEW] Create `AccountController` for managing accounts.
    - [ ] [MODIFY] Update `WebController` to handle onboarding redirect logic.
- [ ] Frontend: Onboarding & Dashboard
    - [ ] [NEW] Create `onboarding.html` template.
    - [ ] [MODIFY] Update `dashboard.html` with account selection and transaction table.
    - [ ] [NEW] Create `components/transaction-modals.html` fragments.
- [ ] Frontend: JavaScript SPA Logic
    - [ ] [NEW] Create `static/js/accounts.js` for account-related operations.
    - [ ] [NEW] Create `static/js/transactions.js` for CRUD operations.
- [ ] Verification
    - [ ] [NEW] Create `AccountServiceIT` integration test.
    - [ ] Manual verification of onboarding and transaction CRUD.
