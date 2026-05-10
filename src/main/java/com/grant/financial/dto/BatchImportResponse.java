package com.grant.financial.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 類別說明。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchImportResponse {
  private String batchId;
  private int recordsStaged;
  private List<String> warnings;
}
