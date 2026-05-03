package com.grant.financial.controller;

import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.UpdateUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.service.UserManagementService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 使用者管理 REST API Controller，限 {@code ROLE_ORG_ADMIN} 存取。
 *
 * <p>所有涉及使用者識別碼的操作均採用 POST + Request Body 傳輸，遵循本專案「登入後禁止使用 GET 傳輸敏感識別資料」的資安規範。
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG_ADMIN')")
public class UserManagementController {

  private final UserManagementService userManagementService;

  /**
   * 分頁查詢使用者列表。
   *
   * @param body 包含分頁參數的請求體（page, size）
   * @return 分頁後的使用者列表
   */
  @PostMapping("/list")
  public ResponseEntity<Page<UserResponse>> listUsers(@RequestBody Map<String, Integer> body) {
    int page = body.getOrDefault("page", 0);
    int size = body.getOrDefault("size", 20);
    PageRequest pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
    return ResponseEntity.ok(userManagementService.listUsers(pageable));
  }

  /**
   * 新增使用者。
   *
   * @param request 包含使用者名稱、密碼與角色的請求
   * @return 建立後的使用者詳情
   */
  @PostMapping("/create")
  public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
    return ResponseEntity.ok(userManagementService.createUser(request));
  }

  /**
   * 查詢單一使用者詳情。
   *
   * <p>依照本專案資安規範，使用 POST 傳輸 UID，避免出現在 URL / Server Log 中。
   *
   * @param body 包含 uid 字串的請求體
   * @return 使用者詳情
   */
  @PostMapping("/details")
  public ResponseEntity<UserResponse> getUserDetail(@RequestBody Map<String, String> body) {
    UUID uid = UUID.fromString(body.get("uid"));
    return ResponseEntity.ok(userManagementService.getUserDetail(uid));
  }

  /**
   * 修改使用者角色與/或密碼。
   *
   * @param request 修改請求
   * @return 修改後的使用者詳情
   */
  @PostMapping("/update")
  public ResponseEntity<UserResponse> updateUser(@Valid @RequestBody UpdateUserRequest request) {
    return ResponseEntity.ok(userManagementService.updateUser(request));
  }

  /**
   * 停用使用者（軟刪除）。
   *
   * @param request 停用請求
   * @param principal 目前操作者（防止自我停用）
   * @return 204 No Content
   */
  @PostMapping("/disable")
  public ResponseEntity<Void> disableUser(
      @Valid @RequestBody DisableUserRequest request, Principal principal) {
    userManagementService.disableUser(request, principal.getName());
    return ResponseEntity.noContent().build();
  }

  /**
   * 恢復使用者（啟用）。
   *
   * @param request 恢復請求
   * @return 204 No Content
   */
  @PostMapping("/enable")
  public ResponseEntity<Void> enableUser(
      @Valid @RequestBody com.grant.financial.dto.EnableUserRequest request) {
    userManagementService.enableUser(request);
    return ResponseEntity.noContent().build();
  }
}
