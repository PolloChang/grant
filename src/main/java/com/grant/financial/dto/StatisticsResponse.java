package com.grant.financial.dto;

import java.math.BigDecimal;

/**
 * 統計數據回應 DTO。 用於回傳指定條件下加總的總收入與總支出。
 *
 * @param totalIncome 總收入
 * @param totalExpense 總支出
 */
public record StatisticsResponse(BigDecimal totalIncome, BigDecimal totalExpense) {}
