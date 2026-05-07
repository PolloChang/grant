package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 原子性更新交易請求 DTO。 用於修改現有交易金額與描述，並包含版本號以進行樂觀鎖驗證。
 *
 * @param amount 更新後的交易金額，必須為正數
 * @param currency 交易幣別，不可空白
 * @param description 交易備註描述
 * @param version 用於 Optimistic Locking 的版本號，避免併發修改衝突
 */
public record AtomicUpdateRequest(
    @NotNull @Positive BigDecimal amount,
    @NotBlank String currency,
    String description,
    @NotNull Long version) {}
