# Phase 4 Implementation Plan: Security RBAC & Thymeleaf UI

## Goal
Implement Phase 4 of the financial management system. This phase bridges the backend logic developed in Phases 1-3 with the frontend by implementing **Spring Security (RBAC)** and a **Thymeleaf-based View Layer**. This ensures that the system is fully packaged as a single WAR file with Server-Side Rendering (SSR) as required by the RFP.

## User Review Required

> [!IMPORTANT]
> **Password Encryption**: I plan to use `BCryptPasswordEncoder`. Should the default admin user be seeded via a Flyway migration script (e.g., `V3__insert_default_admin.sql`) or a Spring `CommandLineRunner`? A Flyway script is generally preferred for production consistency, but requires generating the BCrypt hash manually for the script.
> 
> **UI Aesthetics**: The system will feature a premium, dynamic design with dark mode support and micro-animations using vanilla CSS to wow the user.

## Open Questions

1. Do we want to apply CSRF protection? Since we are using Thymeleaf and Session-based login, CSRF is highly recommended and enabled by default in Spring Security.
2. For the API endpoints (`/api/v1/**`), should they remain session-based (since the UI will consume them via AJAX/Fetch), or do you want a separate JWT mechanism for APIs? (Session-based is much simpler for a single WAR architecture).

## Proposed Changes

### 1. Security Configuration
- **[NEW] `config/SecurityConfig.java`**: 
  - Configure `SecurityFilterChain`.
  - Enable form login with a custom `/login` page.
  - Set up RBAC rules:
    - `/api/v1/admin/**` -> `ROLE_FINANCE_ADMIN` or `ROLE_ORG_ADMIN`
    - `/api/v1/transactions/**` -> `ROLE_USER`
    - `/` (Dashboard) -> Authenticated users
- **[NEW] `security/CustomUserDetailsService.java`**: 
  - Implement `UserDetailsService` to fetch users from the existing `UserRepository`.
  - Map the `role` field from the `User` entity to Spring Security `GrantedAuthority`.

### 2. Database Seeding
- **[NEW] `db/migration/V3__insert_default_users.sql`**:
  - Insert initial accounts so we can log in:
    - `admin` (ROLE_ORG_ADMIN)
    - `finance` (ROLE_FINANCE_ADMIN)
    - `user1` (ROLE_USER)
  - Passwords will be pre-hashed using BCrypt (default password: `password`).

### 3. View Layer (Thymeleaf Controllers & Templates)
- **[NEW] `controller/WebController.java`**:
  - A standard `@Controller` to serve HTML pages.
  - Endpoints: `/login`, `/` (Dashboard), `/transactions` (History).
- **[NEW] `src/main/resources/templates/login.html`**:
  - A premium, glassmorphism-styled login page with dynamic interactions.
- **[NEW] `src/main/resources/templates/dashboard.html`**:
  - The main application interface displaying account balances, recent transactions, and Excel import capabilities.
- **[NEW] `src/main/resources/static/css/style.css`**:
  - Centralized design system with modern typography (Inter/Roboto), vibrant gradients, and dark mode support.

## Verification Plan

### Automated Tests (by Jules in the future)
- Mock MVC tests for `/login` authentication success/failure.
- `@WithMockUser` tests to verify RBAC access denial for unauthorized roles.

### Manual Verification
1. Start the application and navigate to `http://localhost:8080/`.
2. Verify redirection to the premium `/login` page.
3. Login using the seeded `admin` credentials.
4. Verify access to the dashboard and test the session-based API interactions (e.g., fetching transactions).
