package com.grant.financial.domain.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * 系統使用者實體。
 *
 * <p>角色設計採用多角色 JOIN TABLE（user_roles），以符合「一人可同時擁有多種身份」的真實情境。 角色名稱必須帶 {@code ROLE_} 前綴（如 {@code
 * ROLE_USER}），以符合 Spring Security 的 {@code hasRole()} 機制。
 *
 * <p>{@code status} 欄位繼承自 {@link BaseEntity}：{@code 0} = 啟用，{@code 1} = 已停用（軟刪除）。
 */
@Getter
@Setter
@Entity
@Table(name = "users")
@Audited
public class User extends BaseEntity {

  /** 登入用的使用者名稱，全系統唯一。 */
  @Column(nullable = false, unique = true, length = 100)
  private String username;

  /** BCrypt 加密後的密碼雜湊值，禁止存明文。 */
  @Column(nullable = false, length = 255)
  private String password;

  /** 停用原因（僅在 status=1 時有值）。 */
  @Column(name = "disable_reason")
  private String disableReason;

  /**
   * 使用者所屬角色集合。使用 EAGER 載入，因為每次請求認證時都需要載入完整角色清單，且角色數量極少（通常 1-3 個），不會產生效能問題。
   *
   * <p>對應資料庫 {@code user_roles} 關聯表。
   */
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
  @Column(name = "role", length = 50)
  private Set<String> roles = new HashSet<>();
}
