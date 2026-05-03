# 使用者權限管理 CRUD 實作計畫（多角色版）

## 背景說明

將現有的**單角色設計**（`users.role VARCHAR(50)`）升級為**多角色設計**（`user_roles` JOIN TABLE），同時建立完整的使用者管理後台 CRUD 介面，僅限 `ROLE_ORG_ADMIN` 存取。

---

## 架構升級：單角色 → 多角色

### 資料庫變更示意

```
【現在】
users
  ├── id, uid, version, status, ...
  ├── username
  ├── password
  └── role VARCHAR(50)   ← 只能存一個角色

【升級後】
users
  ├── id, uid, version, status, ...
  ├── username
  └── password            ← 移除 role 欄位

user_roles                ← 新增 JOIN TABLE
  ├── user_id (FK → users.id)
  └── role VARCHAR(50)    ← 每行一個角色，可多筆
```

### 升級策略（零停機遷移）

由於 Flyway 已執行的腳本**不可修改**，採用新腳本 `V6` 完成升級：
1. 建立 `user_roles` 新表
2. 將現有 `users.role` 資料**遷移**至 `user_roles`
3. 移除 `users.role` 欄位（可選，建議移除以保持 Schema 整潔）

---

## Proposed Changes

### 第一層：資料庫遷移

#### [NEW] `V6__migrate_to_multi_roles.sql`
```sql
-- 1. 建立多角色關聯表
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role    VARCHAR(50) NOT NULL,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 2. 將現有的 role 欄位資料遷移至新表
INSERT INTO user_roles (user_id, role)
SELECT id, role FROM users WHERE role IS NOT NULL;

-- 3. 移除舊的 role 欄位
ALTER TABLE users DROP COLUMN role;
```

---

### 第二層：Domain / Repository

#### [MODIFY] `User` Entity (`domain/entity/User.java`)

重構 `roles` 欄位，從 `String` 改為 `Set<String>`，使用 `@ElementCollection`：

```java
@ElementCollection(fetch = FetchType.EAGER)
@CollectionTable(name = "user_roles",
                 joinColumns = @JoinColumn(name = "user_id"))
@Column(name = "role")
private Set<String> roles = new HashSet<>();
```

> **FetchType.EAGER**：因為每次登入都需要載入角色清單，且角色數量極少，EAGER 是合理選擇。

#### [NEW] `UserRepository` (`repository/UserRepository.java`)
```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUid(UUID uid);
    Page<User> findAllByStatusOrderByCreatedDateDesc(int status, Pageable pageable);
    boolean existsByUsername(String username);
}
```

---

### 第三層：DTO (Java 21 Records)

#### [NEW] `UserResponse.java` record
```java
record UserResponse(
    String uid, String username, Set<String> roles,
    int status, String createdBy, LocalDateTime createdDate,
    String lastModifiedBy, LocalDateTime lastModifiedDate)
```

#### [NEW] `CreateUserRequest.java` record
```java
record CreateUserRequest(
    @NotBlank String username,
    @NotBlank @Size(min = 8) String password,
    @NotEmpty Set<@NotBlank String> roles)  // 至少一個角色
```

#### [NEW] `UpdateUserRequest.java` record
```java
record UpdateUserRequest(
    @NotBlank String uid,
    long version,                          // Optimistic Locking
    Set<@NotBlank String> roles,           // 新角色集合（null 表示不改）
    String newPassword)                    // 空白 = 不改密碼
```

#### [NEW] `DisableUserRequest.java` record
```java
record DisableUserRequest(@NotBlank String uid, long version)
```

---

### 第四層：Service

#### [NEW] `UserManagementService.java`

| 方法 | 說明 |
|---|---|
| `listUsers(Pageable)` | 查詢所有 status=0 的使用者（分頁） |
| `createUser(CreateUserRequest)` | 新增使用者，密碼 BCrypt，uid 自動產生，角色多值 |
| `getUserDetail(UUID uid)` | 以 uid 查詢單筆詳情 |
| `updateUser(UpdateUserRequest, String currentUsername)` | 版本號驗證後更新角色集合 / 密碼 |
| `disableUser(DisableUserRequest, String currentUsername)` | 版本號驗證後 status=1，**拒絕自我停用** |

---

### 第五層：Security 調整

#### [MODIFY] `CustomUserDetailsService.java`

從 `singletonList` 改為動態多角色載入：
```java
// 現在
Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))

// 改為
user.getRoles().stream()
    .map(SimpleGrantedAuthority::new)
    .toList()
```

#### [MODIFY] `SecurityConfig.java`

新增頁面路由授權：
```java
.requestMatchers("/admin/**").hasRole("ORG_ADMIN")
```

---

### 第六層：Controller

#### [NEW] `UserManagementController.java`

| Method | URL | 說明 |
|---|---|---|
| `POST` | `/api/v1/admin/users/list` | 分頁查詢 |
| `POST` | `/api/v1/admin/users/create` | 新增使用者 |
| `POST` | `/api/v1/admin/users/details` | 查詢單筆詳情 |
| `POST` | `/api/v1/admin/users/update` | 修改角色/密碼 |
| `POST` | `/api/v1/admin/users/disable` | 停用（軟刪除） |

#### [MODIFY] `WebController.java`
新增 `/admin/users` 頁面路由。

---

### 第七層：前端 View

#### [NEW] `templates/admin/users.html`
- 風格與 dashboard.html 一致
- 使用者列表表格，角色欄位顯示多個 Badge（如 `USER` `FINANCE_ADMIN`）
- 新增 / 編輯 Modal：角色欄位改為**多選 Checkbox**（三個角色任意勾選）
- 停用按鈕加確認 Dialog

#### [NEW] `static/js/user-management.js`
- `loadUsers()` — POST 查詢列表
- `submitCreateUser()` — 收集 Checkbox 勾選的角色 Set
- `openEditModal(uid)` — POST 查詢詳情後，預填角色 Checkboxes
- `submitUpdateUser()` — 提交修改
- `disableUser(uid, version)` — 停用確認

#### [MODIFY] `templates/dashboard.html`
- Navbar 增加「使用者管理」連結（限 `sec:authorize="hasRole('ORG_ADMIN')"` 可見）

---

## 注意事項

> [!WARNING]
> **`@ElementCollection` 與 Envers 審計**：`user_roles` 是輔助集合表，其本身不繼承 `BaseEntity`，因此不需要單獨的 `user_roles_aud`。Envers 會透過 `users_aud` 記錄角色變更快照。需確認 `@Audited(targetAuditMode = NOT_AUDITED)` 或直接在 `User` 上保留 `@Audited` 即可。

> [!NOTE]
> **角色名稱規範**：資料庫中存儲的角色名稱必須帶 `ROLE_` 前綴（如 `ROLE_USER`、`ROLE_ORG_ADMIN`），以符合 Spring Security 的 `hasRole()` 自動補前綴機制。

---

## Verification Plan

### Automated Tests（Jules 負責）
- 存取 `/api/v1/admin/users/**` 以非 ORG_ADMIN 身份 → `403`
- 多角色使用者登入後，`hasRole("USER")` 與 `hasRole("FINANCE_ADMIN")` 同時為 `true`
- Optimistic Lock 版本衝突 → 正確 Rollback

### Manual Verification（Gemini 執行）
1. 啟動服務確認 V6 Migration 成功執行
2. 以 `admin` (ORG_ADMIN) 登入 → 進入 `/admin/users`
3. 新增使用者並同時勾選 `USER` + `FINANCE_ADMIN` 兩個角色
4. 該使用者登入後可同時存取 `/api/v1/transactions/**` 與 `/api/v1/admin/**`
5. 停用使用者，確認列表消失
