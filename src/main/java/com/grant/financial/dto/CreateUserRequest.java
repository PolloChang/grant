package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * 新增使用者請求 DTO。
 *
 * @param username 登入名稱，不可空白
 * @param password 初始密碼，至少 8 個字元
 * @param roles 角色集合，至少一個角色（帶 ROLE_ 前綴）
 */
public record CreateUserRequest(
    @NotBlank(message = "Username is required") String username,
    @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,
    @NotEmpty(message = "At least one role is required") Set<@NotBlank String> roles) {}
