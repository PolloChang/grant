package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 恢復使用者請求 DTO。
 *
 * <p>恢復操作將 {@code status} 設為 {@code 0}（啟用），並清除 {@code disable_reason}。 {@code version} 用於
 * Optimistic Locking。
 *
 * @param uid 外部 UUID 識別碼
 * @param version Optimistic Locking 版本號
 */
public record EnableUserRequest(@NotBlank(message = "UID is required") String uid, long version) {}
