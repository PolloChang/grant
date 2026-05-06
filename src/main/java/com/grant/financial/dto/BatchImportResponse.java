package com.grant.financial.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 提供 BatchImportResponse 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchImportResponse {
  private String batchId;
  private int recordsStaged;
  private List<String> warnings;
}
