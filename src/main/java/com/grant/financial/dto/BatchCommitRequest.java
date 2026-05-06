package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 提供 BatchCommitRequest 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchCommitRequest {
  @NotBlank(message = "Batch ID is required")
  private String batchId;
}
