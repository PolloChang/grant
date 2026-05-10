package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 類別說明。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchCommitRequest {
  @NotBlank(message = "Batch ID is required")
  private String batchId;
}
