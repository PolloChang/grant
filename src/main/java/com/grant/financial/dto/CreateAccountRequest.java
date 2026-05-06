package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 代表 CreateAccountRequest 的資料傳輸物件。
 *
 * @param accountName accountName 參數
 * @param currency currency 參數
 */
public record CreateAccountRequest(
    @NotBlank @Size(max = 100) String accountName,
    @NotBlank @Size(min = 3, max = 3) String currency) {}
