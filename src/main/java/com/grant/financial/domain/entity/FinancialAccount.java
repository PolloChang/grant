package com.grant.financial.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * 提供 FinancialAccount 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Getter
@Setter
@Entity
@Table(name = "financial_account")
@Audited
public class FinancialAccount extends BaseEntity {

  @Column(name = "account_no", nullable = false, unique = true, length = 50)
  private String accountNo;

  @Column(name = "account_name", nullable = false, length = 100)
  private String accountName;

  @Column(nullable = false, length = 3)
  private String currency;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
