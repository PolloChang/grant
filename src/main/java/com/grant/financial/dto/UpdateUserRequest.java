package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

/**
 * 修改使用者請求 DTO。
 *
 * <p>使用 {@code uid} 定位使用者，{@code version} 用於 Optimistic Locking 防止並發覆寫。 若 {@code newPassword} 為空或
 * null，則不更新密碼；若 {@code roles} 為 null，則不更新角色。
 *
 * @param uid 外部 UUID 識別碼
 * @param version Optimistic Locking 版本號
 * @param roles 新角色集合（null 表示不修改）
 * @param newPassword 新密碼（null 或空白表示不修改）
 */
public record UpdateUserRequest(
    @NotBlank(message = "UID is required") String uid,
    long version,
    Set<@NotBlank String> roles,
    String newPassword) {}
