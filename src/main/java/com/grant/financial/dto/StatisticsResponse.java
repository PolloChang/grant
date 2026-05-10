package com.grant.financial.dto;

import java.math.BigDecimal;

/** 紀錄說明。 */
public record StatisticsResponse(BigDecimal totalIncome, BigDecimal totalExpense) {}
