package com.grant.financial.dto;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 使用者資訊回應 DTO。
 *
 * <p>使用 {@code uid}（UUID 字串）作為外部識別碼，避免暴露內部自增主鍵 {@code id}。 {@code roles} 為多角色集合，每個角色帶 {@code ROLE_}
 * 前綴。
 *
 * @param uid 外部 UUID 識別碼
 * @param username 登入名稱
 * @param roles 角色集合（如 ROLE_USER、ROLE_FINANCE_ADMIN）
 * @param status 狀態：0=啟用, 1=已停用
 * @param disableReason 停用原因
 * @param version 版本號 (Optimistic Locking)
 * @param createdBy 建立者
 * @param createdDate 建立時間
 * @param lastModifiedBy 最後修改者
 * @param lastModifiedDate 最後修改時間
 * @param txId 交易關聯 ID
 * @param batchId 批次匯入 ID
 */
public record UserResponse(
    String uid,
    String username,
    Set<String> roles,
    int status,
    String disableReason,
    long version,
    String createdBy,
    LocalDateTime createdDate,
    String lastModifiedBy,
    LocalDateTime lastModifiedDate,
    String txId,
    String batchId) {}
