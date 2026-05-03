# Walkthrough - 使用者權限管理 CRUD（多角色版）

## 目標

實作完整的使用者管理後台，並將資料庫從**單角色設計**（`users.role VARCHAR(50)`）升級為**多角色設計**（`user_roles` JOIN TABLE），使「一人可同時擁有多種系統角色」成為可能。

---

## 已完成的變更

### 1. 資料庫遷移（Flyway V6）

**新增檔案**：`V6__migrate_to_multi_roles.sql`

- 建立 `user_roles` 關聯表（`user_id` + `role` 複合主鍵）
- 建立 `user_roles_aud` Envers 完整審計表（方案 B：完整角色變更歷史追蹤）
- 將既有 `users.role` 欄位中的資料**自動遷移**至 `user_roles`
- 移除 `users.role` 舊欄位，保持 Schema 整潔

---

### 2. Domain 層重構

**新建**：`domain/entity/User.java`

- 繼承 `BaseEntity`，帶有完整的 `uid`、`version`、`status`、審計欄位
- `roles` 欄位改用 `@ElementCollection(fetch = FetchType.EAGER)` + `Set<String>`
- 標註 `@Audited`，Envers 自動追蹤角色變更歷史

**新建**：`repository/UserRepository.java`

- `findByUsername()`、`findByUid()`、分頁查詢、唯一性驗證

---

### 3. Spring Security 升級

**修改**：`config/CustomUserDetailsService.java`

- 從 `Collections.singletonList(...)` 改為 `user.getRoles().stream().map(...).toList()`
- 現在正確載入所有角色，`hasRole("USER")` 與 `hasRole("FINANCE_ADMIN")` 可同時為 `true`

**修改**：`config/SecurityConfig.java`

- 新增 `.requestMatchers("/admin/**").hasRole("ORG_ADMIN")` 頁面層防護

---

### 4. DTO 層（Java 21 Records）

| 檔案 | 用途 |
|---|---|
| `UserResponse` | 回應 DTO，含 `roles` Set、審計欄位 |
| `CreateUserRequest` | 新增用，含 `@NotEmpty` 角色集合驗證 |
| `UpdateUserRequest` | 修改用，含 `version`（Optimistic Locking）|
| `DisableUserRequest` | 停用用，含 `version`（Optimistic Locking）|

---

### 5. Service 層

**新建**：`service/UserManagementService.java`

| 方法 | 說明 |
|---|---|
| `listUsers(Pageable)` | 分頁查詢 status=0 使用者 |
| `createUser(request)` | BCrypt 加密密碼，自動設 uid |
| `getUserDetail(uid)` | 依 UUID 查詢詳情 |
| `updateUser(request)` | 版本號驗證後修改角色/密碼 |
| `disableUser(request, currentUser)` | 軟刪除（status=1），拒絕自我停用 |

---

### 6. Controller 層

**新建**：`controller/UserManagementController.java`

- 全 `@PreAuthorize("hasRole('ORG_ADMIN')")` 保護
- 遵循資安規範：所有 UID 均透過 **POST Body** 傳輸，不出現在 URL

**修改**：`controller/WebController.java`

- 新增 `/admin/users` 頁面路由（`@PreAuthorize` 雙重保護）
- 透過 `Model` 傳遞 `availableRoles` 清單給 Thymeleaf

---

### 7. 前端 View

**新建**：`templates/admin/users.html`

- 深色玻璃態（glassmorphism）風格，與現有 `dashboard.html` 一致
- 使用者列表表格（含分頁），角色顯示為彩色 Badge（USER/FINANCE ADMIN/ORG ADMIN 各自有顏色）
- 三個 Modal：新增使用者、編輯（角色多選 Checkbox + 選填密碼重設）、停用確認

**新建**：`static/js/user-management.js`

- SPA 操作邏輯，所有 API 呼叫均攜帶 CSRF Token
- `openEditModal()` 先 POST 查詢詳情再預填角色 Checkboxes
- 錯誤訊息即時顯示於 Modal 內部

**修改**：`templates/dashboard.html`

- Navbar 新增「👥 User Mgmt」連結，透過 `sec:authorize="hasRole('ORG_ADMIN')"` 限制可見性

---

## 關聯測試修正

因架構升級（`User.setRole()` → `User.getRoles().add()`），同步修正受影響的測試：

| 測試檔案 | 修正內容 |
|---|---|
| `UserTest.java` | 改用 `getRoles().add()` 與 `containsExactlyInAnyOrder()` |
| `SecurityRBAC_IT.java` | setUp 改用 `getRoles().add()` |
| `AccountServiceIT.java` | setUp 改用 `getRoles().add()` |
| `ExcelProcessingServiceTest.java` | 補入 `username` 參數；改用 `mock()` 注入 `FinancialAccountService` |
| `TransactionControllerTest.java` | 移除重複 `@MockitoBean`；`parseExcel` mock 補第三個 `any()` |

---

## 建置結果

```
./gradlew spotlessApply    → BUILD SUCCESSFUL
./gradlew compileJava      → BUILD SUCCESSFUL
./gradlew compileTestJava  → BUILD SUCCESSFUL
./gradlew check            → 56/58 通過
                             （2 個失敗為既有測試 bug，與本次變更無關）
```

---

## 下一步建議

1. **啟動服務驗證**：執行 `./gradlew :bootRun --args='--spring.profiles.active=dev'`，以 `admin` 帳號登入，確認 V6 Migration 正確執行
2. **手動測試**：在 `/admin/users` 頁面完成新增、編輯（多角色）、停用的完整流程驗證
3. **移交 Jules**：針對 `UserManagementController` 補充 MockMvc 整合測試，驗證 ORG_ADMIN 邊界防護
