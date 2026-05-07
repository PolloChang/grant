package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 轉帳請求 DTO。 用於使用者發起跨帳戶資金轉移。
 *
 * @param toAccount 目的帳戶號碼，不可空白
 * @param amount 轉帳金額，必須為正數
 * @param currency 轉帳幣別，不可空白
 * @param description 轉帳備註
 */
public record TransferRequest(
    @NotBlank String toAccount,
    @NotNull @Positive BigDecimal amount,
    @NotBlank String currency,
    String description) {}
