package com.grant.financial.dto;

import java.math.BigDecimal;

/**
 * 代表 StatisticsResponse 的資料傳輸物件。
 *
 * @param totalIncome totalIncome 參數
 * @param totalExpense totalExpense 參數
 */
public record StatisticsResponse(BigDecimal totalIncome, BigDecimal totalExpense) {}
