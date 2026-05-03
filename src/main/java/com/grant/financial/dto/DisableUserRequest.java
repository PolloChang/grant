package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 停用使用者請求 DTO（軟刪除）。
 *
 * <p>停用操作將 {@code status} 設為 {@code 1}（已停用），不會真正刪除資料。 {@code version} 用於 Optimistic
 * Locking，防止並發操作覆寫。
 *
 * @param uid 外部 UUID 識別碼
 * @param version Optimistic Locking 版本號
 * @param reason 停用原因（必填）
 */
public record DisableUserRequest(
    @NotBlank(message = "UID is required") String uid,
    long version,
    @NotBlank(message = "Reason is required") String reason) {}
