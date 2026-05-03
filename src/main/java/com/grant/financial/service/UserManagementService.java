package com.grant.financial.service;

import com.grant.financial.domain.entity.User;
import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.EnableUserRequest;
import com.grant.financial.dto.UpdateUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.repository.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 使用者管理業務邏輯服務，僅限 {@code ROLE_ORG_ADMIN} 呼叫。
 *
 * <p>所有的修改操作（update、disable）必須傳入 {@code version} 版本號，以確保 Optimistic Locking 的正確運作。
 * 停用操作採用軟刪除策略（{@code status = 1}），永久保留稽核軌跡，絕不硬刪除。
 */
@Service
@RequiredArgsConstructor
public class UserManagementService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * 分頁查詢所有使用者（包含啟用 0 與停用 1）。
   *
   * @param pageable 分頁與排序參數
   * @return 使用者回應 DTO 的分頁結果
   */
  @Transactional(readOnly = true)
  public Page<UserResponse> listUsers(Pageable pageable) {
    return userRepository.findAll(pageable).map(this::toResponse);
  }

  /**
   * 建立新使用者。
   *
   * <p>密碼以 BCrypt 雜湊後儲存，{@code uid} 由 {@link User} 的 {@link
   * com.grant.financial.domain.entity.BaseEntity} 自動產生。
   *
   * @param request 包含使用者名稱、密碼與角色集合的請求
   * @return 建立後的使用者回應 DTO
   * @throws IllegalArgumentException 若使用者名稱已存在
   */
  @Transactional(rollbackFor = Exception.class)
  public UserResponse createUser(CreateUserRequest request) {
    if (userRepository.existsByUsername(request.username())) {
      throw new IllegalArgumentException("Username already exists: " + request.username());
    }

    User user = new User();
    user.setUsername(request.username());
    user.setPassword(passwordEncoder.encode(request.password()));
    user.getRoles().addAll(request.roles());
    user.setStatus(0);

    return toResponse(userRepository.save(user));
  }

  /**
   * 依 UID 查詢單一使用者詳情。
   *
   * @param uid 使用者的外部 UUID 識別碼
   * @return 使用者回應 DTO
   * @throws IllegalArgumentException 若使用者不存在
   */
  @Transactional(readOnly = true)
  public UserResponse getUserDetail(UUID uid) {
    User user =
        userRepository
            .findByUid(uid)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + uid));
    return toResponse(user);
  }

  /**
   * 修改使用者的角色與/或密碼。
   *
   * <p>若 {@code request.newPassword()} 為空白，則不修改密碼。 若 {@code request.roles()} 不為
   * null，則以新角色集合完整取代原有角色。 透過 Optimistic Locking 防止並發修改覆寫。
   *
   * @param request 修改請求，含 uid、version、roles、newPassword
   * @return 修改後的使用者回應 DTO
   * @throws IllegalArgumentException 若使用者不存在
   * @throws ObjectOptimisticLockingFailureException 若 version 不符（並發衝突）
   */
  @Transactional(rollbackFor = Exception.class)
  public UserResponse updateUser(UpdateUserRequest request) {
    UUID uid = UUID.fromString(request.uid());
    User user =
        userRepository
            .findByUid(uid)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + uid));

    if (!user.getVersion().equals(request.version())) {
      throw new ObjectOptimisticLockingFailureException(User.class, uid);
    }

    if (request.roles() != null && !request.roles().isEmpty()) {
      user.getRoles().clear();
      user.getRoles().addAll(request.roles());
    }

    if (StringUtils.hasText(request.newPassword())) {
      user.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    return toResponse(userRepository.save(user));
  }

  /**
   * 停用使用者（軟刪除）。
   *
   * <p>將 {@code status} 設為 {@code 1}（已停用），並記錄原因。 禁止操作者停用自己的帳號，以防止鎖死情況。
   *
   * @param request 停用請求，含 uid、version、reason
   * @param currentUsername 目前操作者的登入名稱
   * @throws IllegalArgumentException 若使用者不存在或試圖停用自己
   * @throws ObjectOptimisticLockingFailureException 若 version 不符
   */
  @Transactional(rollbackFor = Exception.class)
  public void disableUser(DisableUserRequest request, String currentUsername) {
    UUID uid = UUID.fromString(request.uid());
    User user =
        userRepository
            .findByUid(uid)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + uid));

    if (user.getUsername().equals(currentUsername)) {
      throw new IllegalArgumentException("Cannot disable your own account.");
    }

    if (!user.getVersion().equals(request.version())) {
      throw new ObjectOptimisticLockingFailureException(User.class, uid);
    }

    user.setStatus(1);
    user.setDisableReason(request.reason());
    userRepository.save(user);
  }

  /**
   * 恢復使用者。
   *
   * <p>將 {@code status} 設為 {@code 0}（啟用），並清除停用原因。
   *
   * @param request 恢復請求，含 uid 與 version
   * @throws IllegalArgumentException 若使用者不存在
   * @throws ObjectOptimisticLockingFailureException 若 version 不符
   */
  @Transactional(rollbackFor = Exception.class)
  public void enableUser(EnableUserRequest request) {
    UUID uid = UUID.fromString(request.uid());
    User user =
        userRepository
            .findByUid(uid)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + uid));

    if (!user.getVersion().equals(request.version())) {
      throw new ObjectOptimisticLockingFailureException(User.class, uid);
    }

    user.setStatus(0);
    user.setDisableReason(null);
    userRepository.save(user);
  }

  /** 將 {@link User} Entity 轉換為 {@link UserResponse} DTO。 */
  private UserResponse toResponse(User user) {
    return new UserResponse(
        user.getUid().toString(),
        user.getUsername(),
        user.getRoles(),
        user.getStatus(),
        user.getDisableReason(),
        user.getVersion(),
        user.getCreatedBy(),
        user.getCreatedDate(),
        user.getLastModifiedBy(),
        user.getLastModifiedDate(),
        user.getTxId(),
        user.getBatchId());
  }
}
