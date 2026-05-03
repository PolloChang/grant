package com.grant.financial.repository;

import com.grant.financial.domain.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** 使用者資料存取介面。 */
public interface UserRepository extends JpaRepository<User, Long> {

  /** 依登入名稱查詢使用者（用於 Spring Security 認證流程）。 */
  Optional<User> findByUsername(String username);

  /** 依外部 UID 查詢使用者（API 傳輸用，避免暴露內部 id）。 */
  Optional<User> findByUid(UUID uid);

  /**
   * 依狀態分頁查詢使用者，以建立日期降冪排序。
   *
   * @param status 0=啟用, 1=已停用
   */
  Page<User> findAllByStatusOrderByCreatedDateDesc(int status, Pageable pageable);

  /** 確認使用者名稱是否已存在（建立新使用者前的唯一性驗證）。 */
  boolean existsByUsername(String username);
}
