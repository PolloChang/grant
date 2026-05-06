package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 代表 WithdrawRequest 的資料傳輸物件。
 *
 * @param amount amount 參數
 * @param currency currency 參數
 * @param description description 參數
 */
public record WithdrawRequest(
    @NotNull @Positive BigDecimal amount, @NotBlank String currency, String description) {}
