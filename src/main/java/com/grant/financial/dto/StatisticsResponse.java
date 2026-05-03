package com.grant.financial.dto;

import java.math.BigDecimal;

public record StatisticsResponse(
    BigDecimal totalIncome,
    BigDecimal totalExpense
) {}
