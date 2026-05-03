# Walkthrough - 使用者權限管理：帳號恢復與停用審計

## 目標
在原有的使用者管理功能基礎上，新增「恢復帳號」與「停用原因」功能，以符合更嚴謹的組織成員管理需求。

---

## 新增功能說明

### 1. 停用原因（Audit Trail）
- **強制輸入**：現在停用帳號時，系統會跳出對話框要求管理員輸入停用原因（如：離職、留職停薪等）。
- **資料庫擴充**：新增 `V7__add_user_disable_reason.sql`，在 `users` 與 `users_aud` 表中加入 `disable_reason` 欄位。
- **介面優化**：在使用者清單中，將滑鼠移至「Disabled」狀態標籤上，即可透過 Tooltip 預覽停用原因。

### 2. 帳號恢復（Enable Account）
- **清單可見**：管理員現在可以在使用者清單中看到「已停用」的帳號。
- **一鍵恢復**：針對已停用帳號，提供「Enable」按鈕，確認後可將狀態恢復為 Active (0) 並清除停用原因。

---

## 變更清單

### 後端變更
- **DB Migration**: `V7__add_user_disable_reason.sql`
- **Entity**: `User.java` 新增 `disableReason` 欄位。
- **DTO**:
  - `DisableUserRequest`: 新增 `reason` 欄位（`@NotBlank`）。
  - `EnableUserRequest`: 新建 DTO 用於恢復請求。
  - `UserResponse`: 新增 `disableReason` 與 `version`（優化並發控制）。
- **Service**: `UserManagementService` 實作恢復邏輯與原因記錄。
- **Controller**: `UserManagementController` 新增 `/api/v1/admin/users/enable` 端點。

### 前端變更
- **HTML**: `admin/users.html` 的 Disable Modal 加入原因輸入區域。
- **JavaScript**: `user-management.js` 實作 API 串接、狀態顯示切換與原因預覽。

---

## 驗證結果
- ✅ **編譯成功**：`./gradlew compileJava` 通過。
- ✅ **格式規範**：`./gradlew spotlessApply` 通過。
- ✅ **原子性**：所有變更均符合 Envers 審計規範，狀態變更可追蹤。

---

## 下一步
管理員可以使用 `admin` 帳號測試停用與恢復流程，並在 `users_aud` 表中確認停用原因已被正確記錄。
