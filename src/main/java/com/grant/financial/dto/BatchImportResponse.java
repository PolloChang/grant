package com.grant.financial.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 批次匯入回應 DTO。 包含匯入處理產生的批次代碼、暫存筆數與警告訊息。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchImportResponse {
  private String batchId;
  private int recordsStaged;
  private List<String> warnings;
}
