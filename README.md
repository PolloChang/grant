# Grant - Modern Financial Management System

Grant is a financial management system designed for individuals, families, and small businesses. The core design philosophy focuses on **Data Consistency**, **Atomic Operations (ACID)**, and **Extreme Traceability**, ensuring every financial change is trackable and error-free.

---

## 📸 System Interface Showcase

### 1. Secure Access Control
The system provides rigorous Role-Based Access Control (RBAC), ensuring that different types of users (Administrators, Finance Officers, General Users) can only access data within their authorized scope.
![Login Page](docs/demo/login-page.png)

### 2. Comprehensive Transaction Lifecycle Management
Supports full transaction CRUD operations, recording every detail of change.
![User Records](docs/demo/page-user-recored.png)

### 3. Organization & Permission Management
Administrators can easily manage organization members and permission assignments, maintaining the security of organizational operations.
![Admin User Management](docs/demo/page-admin-User-Management.png)

---

## 🌟 Business Features

### 🛡️ Extreme Data Consistency
- **Atomic Bookkeeping**: When adding records, the system guarantees that the main record and balance changes are written synchronously, preventing data discrepancies.
- **Reversal Logic**: When modifying or deleting transactions, the system does not erase data. Instead, it executes "reversal operations" to maintain balance equilibrium, preserving a complete Audit Trail.

### 💸 High-Security Fund Transfers
- **Linked Binding**: When performing transfers, the system strictly binds outgoing and incoming records, ensuring the atomicity of both sides and preventing funds from disappearing or appearing out of thin air during movement.

### 📊 Professional Batch Data Processing
- **Atomic Import Mechanism**: Supports high-volume Excel data imports. All data enters a "Staging Area" for validation and can only be committed to production tables with one click after confirmation.
- **One-Click Batch Rollback**: If imported data is found to be incorrect, an atomic rollback can be executed based on a Batch ID, quickly restoring the system to its pre-import state.

### 📈 Modern Performance Architecture
- **High Concurrency Handling**: Optimized for processing large volumes of financial records. The system remains responsive even when multiple users are performing complex report imports and queries simultaneously.

---

## 📖 More Information

- **Deployment Guide**: Please refer to [DEPLOY.md](./DEPLOY.md) for production environment setup.
- **Developer Guide**: Please refer to [DEVELOP.md](./DEVELOP.md) for local development and contribution guidelines.
- **Traditional Chinese Version**: See [README-zh-TW.md](./README-zh-TW.md).
- **Requirements & Design Decisions**: Product Requirement Documents (PRD) and Architecture Decision Records (ADR) can be found in the `docs/` directory.
