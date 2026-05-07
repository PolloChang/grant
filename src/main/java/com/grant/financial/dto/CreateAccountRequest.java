package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 建立帳戶請求 DTO。 用於使用者新增一筆財務帳戶。
 *
 * @param accountName 帳戶名稱，長度不可超過 100 字元
 * @param currency 帳戶幣別，必須剛好為 3 字元（如 TWD、USD）
 */
public record CreateAccountRequest(
    @NotBlank @Size(max = 100) String accountName,
    @NotBlank @Size(min = 3, max = 3) String currency) {}
