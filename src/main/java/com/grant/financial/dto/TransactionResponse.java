package com.grant.financial.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** 紀錄說明。 */
public record TransactionResponse(
    UUID uid,
    String txId,
    String accountNo,
    BigDecimal amount,
    String currency,
    String description,
    Integer status,
    LocalDateTime createdDate,
    String createdBy,
    LocalDateTime lastModifiedDate,
    String lastModifiedBy,
    LocalDateTime transactionDate,
    String batchId,
    Long version) {}
