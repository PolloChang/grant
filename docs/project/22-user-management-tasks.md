# Task: 使用者權限管理 CRUD（多角色與帳號恢復版）

## Phase 1：資料庫遷移
- [x] V6 Migration：建立 `user_roles`、`user_roles_aud`
- [x] V7 Migration：新增 `disable_reason` 欄位

## Phase 2：Domain 層重構
- [x] 修改 `User` Entity：新增 `disableReason` 欄位
- [x] 新增 / 確認 `UserRepository`

## Phase 3：Security 調整
- [x] 更新 `CustomUserDetailsService`：多角色載入
- [x] 更新 `SecurityConfig`：新增 `/admin/**` 頁面授權

## Phase 4：DTO 層
- [x] 新增 `UserResponse` (含 version, disableReason)
- [x] 新增 `CreateUserRequest`
- [x] 新增 `UpdateUserRequest`
- [x] 修改 `DisableUserRequest` (新增 reason)
- [x] 新增 `EnableUserRequest`

## Phase 5：Service 層
- [x] 更新 `UserManagementService`：支援 list all, disable with reason, enable

## Phase 6：Controller 層
- [x] 更新 `UserManagementController`：新增 `/enable` 接口

## Phase 7：前端 View
- [x] 更新 `admin/users.html`：Disable Modal 新增原因輸入
- [x] 更新 `user-management.js`：實作恢復帳號邏輯與原因顯示

## Phase 8：驗證
- [x] 執行 `./gradlew spotlessApply` — PASSED
- [x] 執行 `./gradlew compileJava` — PASSED
- [x] 同步文件至 `docs/project/`
