package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 批次提交請求 DTO。 用於確認並提交處於 Staging 狀態的批次匯入交易。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchCommitRequest {
  @NotBlank(message = "Batch ID is required")
  private String batchId;
}
