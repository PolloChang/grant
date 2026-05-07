package com.grant.financial.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/** 基礎實體類別。 包含所有實體共用的欄位，如主鍵、版本號、狀態、稽核資訊等，提供其他實體繼承。 */
@Getter
@Setter
@MappedSuperclass
@Audited
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version private Long version;

  @Column(nullable = false, unique = true, updatable = false)
  private UUID uid = UUID.randomUUID();

  @Column(name = "tx_id", length = 100)
  private String txId;

  @Column(nullable = false)
  private Integer status = 0; // 0: Active, 1: Reversed, 2: Staging

  @Column(name = "batch_id", length = 100)
  private String batchId;

  @Column(name = "transaction_date")
  private LocalDateTime transactionDate;

  @CreatedBy
  @Column(name = "created_by", updatable = false, length = 100)
  private String createdBy;

  @CreatedDate
  @Column(name = "created_date", updatable = false)
  private LocalDateTime createdDate;

  @LastModifiedBy
  @Column(name = "last_modified_by", length = 100)
  private String lastModifiedBy;

  @LastModifiedDate
  @Column(name = "last_modified_date")
  private LocalDateTime lastModifiedDate;
}
