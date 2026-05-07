package com.grant.financial.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 交易紀錄回應 DTO。 用於回傳詳細的單筆或多筆交易紀錄資訊。
 *
 * @param uid 交易的外部 UUID 識別碼
 * @param txId 系統生成的交易編號
 * @param accountNo 關聯的帳戶號碼
 * @param amount 交易金額（正數為收入，負數為支出）
 * @param currency 交易幣別
 * @param description 交易備註
 * @param status 交易狀態（例如 0: 有效, 1: 已沖銷, 2: 暫存）
 * @param createdDate 建立時間
 * @param createdBy 建立者
 * @param lastModifiedDate 最後修改時間
 * @param lastModifiedBy 最後修改者
 * @param transactionDate 交易發生時間
 * @param batchId 批次匯入代碼（若是批次匯入的紀錄）
 * @param version 用於 Optimistic Locking 的版本號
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
