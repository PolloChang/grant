package com.grant.financial.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 代表 TransactionResponse 的資料傳輸物件。
 *
 * @param uid uid 參數
 * @param txId txId 參數
 * @param accountNo accountNo 參數
 * @param amount amount 參數
 * @param currency currency 參數
 * @param description description 參數
 * @param status status 參數
 * @param createdDate createdDate 參數
 * @param createdBy createdBy 參數
 * @param lastModifiedDate lastModifiedDate 參數
 * @param lastModifiedBy lastModifiedBy 參數
 * @param transactionDate transactionDate 參數
 * @param batchId batchId 參數
 * @param version version 參數
 */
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
