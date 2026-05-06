package com.grant.financial.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * 提供 AccountRecord 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Getter
@Setter
@Entity
@Table(name = "account_record")
@Audited
public class AccountRecord extends BaseEntity {

  @Column(name = "account_no", nullable = false, length = 50)
  private String accountNo;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(nullable = false, length = 3)
  private String currency;

  @Column(columnDefinition = "TEXT")
  private String description;
}
