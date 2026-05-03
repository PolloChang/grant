# Phase 4 Walkthrough: Security RBAC & Thymeleaf UI

## Overview

We have successfully completed Phase 4 by integrating Spring Security with our database using a custom `UserDetailsService`, and creating a premium Thymeleaf-based UI. The application is now fully packaged as a single WAR and supports Role-Based Access Control (RBAC).

## Implementation Details

### 1. Spring Security & Custom Authentication
- Created `config/SecurityConfig.java` to define the `SecurityFilterChain`. We configured:
  - Form-based login via `/login`.
  - BCrypt password encoding.
  - Interceptors: `/api/v1/admin/**` requires `FINANCE_ADMIN` or `ORG_ADMIN`, `/api/v1/transactions/**` requires `USER`, and all other endpoints require authentication.
- Created `config/CustomUserDetailsService.java` which queries the `UserRepository` to load users and their assigned roles dynamically.

### 2. Default User Seeding (Flyway)
- Created `db/migration/V3__insert_default_users.sql` to initialize three accounts:
  - `admin` (Role: `ROLE_ORG_ADMIN`)
  - `finance` (Role: `ROLE_FINANCE_ADMIN`)
  - `user` (Role: `ROLE_USER`)
- **Password**: All seeded accounts have the password `password` (hashed with BCrypt).
- UUID generation uses `uuid_generate_v4()` provided by the `uuid-ossp` extension to ensure compatibility with PostgreSQL 14.

### 3. Thymeleaf Views & Premium UI
- **Controller**: Created `WebController.java` to map `/login` and `/` (Dashboard).
- **Templates**: 
  - `login.html`: A glassmorphism login form with error/logout alert support.
  - `dashboard.html`: The main user dashboard featuring stat cards for "Admin Controls", "Excel Import", and "My Accounts" that conditionally render based on the user's role using `sec:authorize`.
- **CSS**: Developed `style.css` implementing a vibrant dark-mode UI with dynamic gradients, micro-animations on hover, and modern typography (`Inter`).

## Verification & Next Steps
- The code was successfully formatted using `./gradlew spotlessApply`.
- **Action Required**: Since Flyway V3 is added, please run `DROP TABLE flyway_schema_history;` or recreate the `grant_dev` database as discussed earlier so Flyway can correctly baseline and execute V1, V2, and the new V3 script.
- **Login Test**: After restarting IDEA, access `http://localhost:8080/`, log in with `admin` / `password`, and experience the new dashboard!
