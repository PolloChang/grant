package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 存款請求 DTO。 代表使用者存入資金的請求資料。
 *
 * @param amount 存款金額，必須大於零
 * @param currency 存款幣別，不可空白
 * @param description 存款備註描述
 */
public record DepositRequest(
    @NotNull @Positive BigDecimal amount, @NotBlank String currency, String description) {}
