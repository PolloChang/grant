package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 提款請求 DTO。 用於使用者發起提領資金操作。
 *
 * @param amount 提款金額，必須為正數
 * @param currency 提款幣別，不可空白
 * @param description 提款備註
 */
public record WithdrawRequest(
    @NotNull @Positive BigDecimal amount, @NotBlank String currency, String description) {}
