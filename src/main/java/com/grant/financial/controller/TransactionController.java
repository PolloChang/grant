package com.grant.financial.controller;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.dto.AtomicUpdateRequest;
import com.grant.financial.dto.DepositRequest;
import com.grant.financial.dto.TransactionResponse;
import com.grant.financial.dto.TransferRequest;
import com.grant.financial.dto.WithdrawRequest;
import com.grant.financial.service.TransactionService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 交易與帳務 REST API 控制器。 負責處理資金存入、提領、轉帳及交易紀錄查詢等相關功能。 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TransactionController {

  private final TransactionService transactionService;
  private final com.grant.financial.service.ExcelProcessingService excelProcessingService;
  private final com.grant.financial.service.FinancialAccountService accountService;

  /**
   * 取得指定帳戶的當前餘額。
   *
   * @param accountNo 帳戶號碼
   * @return 包含帳戶餘額的 ResponseEntity
   */
  @GetMapping("/accounts/{accountNo}/balance")
  public ResponseEntity<BigDecimal> getBalance(@PathVariable String accountNo) {
    return ResponseEntity.ok(transactionService.getBalance(accountNo));
  }

  /**
   * 取得指定帳戶的交易紀錄分頁資料。
   *
   * @param accountNo 帳戶號碼
   * @param pageable 分頁參數
   * @return 包含交易紀錄回應 DTO 的 ResponseEntity
   */
  @GetMapping("/accounts/{accountNo}/transactions")
  public ResponseEntity<Page<TransactionResponse>> getTransactions(
      @PathVariable String accountNo, Pageable pageable) {
    Page<AccountRecord> records = transactionService.getTransactionsByAccount(accountNo, pageable);
    return ResponseEntity.ok(records.map(this::mapToResponse));
  }

  /**
   * 執行存款操作。
   *
   * @param accountNo 帳戶號碼
   * @param request 存款請求，包含金額、幣別與描述
   * @return 包含新增存款交易紀錄的 ResponseEntity
   */
  @PostMapping("/transactions/{accountNo}/deposit")
  public ResponseEntity<TransactionResponse> deposit(
      @PathVariable String accountNo, @Valid @RequestBody DepositRequest request) {
    AccountRecord record =
        transactionService.deposit(
            accountNo, request.amount(), request.currency(), request.description());
    return ResponseEntity.ok(mapToResponse(record));
  }

  /**
   * 執行提款操作。
   *
   * @param accountNo 帳戶號碼
   * @param request 提款請求，包含金額、幣別與描述
   * @return 包含新增提款交易紀錄的 ResponseEntity
   */
  @PostMapping("/transactions/{accountNo}/withdraw")
  public ResponseEntity<TransactionResponse> withdraw(
      @PathVariable String accountNo, @Valid @RequestBody WithdrawRequest request) {
    AccountRecord record =
        transactionService.withdraw(
            accountNo, request.amount(), request.currency(), request.description());
    return ResponseEntity.ok(mapToResponse(record));
  }

  /**
   * 執行跨帳戶轉帳操作。
   *
   * @param accountNo 來源帳戶號碼
   * @param request 轉帳請求，包含目的帳戶、金額、幣別與描述
   * @return 包含交易編號 (txId) 的 ResponseEntity
   */
  @PostMapping("/transactions/{accountNo}/transfer")
  public ResponseEntity<String> transfer(
      @PathVariable String accountNo, @Valid @RequestBody TransferRequest request) {
    String txId =
        transactionService.transfer(
            accountNo, request.toAccount(), request.amount(), request.currency());
    return ResponseEntity.ok(txId);
  }

  /**
   * 根據外部 UID 取得單筆交易詳情。 採用 POST 避免在 URL 暴露識別碼。
   *
   * @param request 包含 uid 的請求本體
   * @return 包含交易紀錄回應 DTO 的 ResponseEntity
   */
  @PostMapping("/transactions/details")
  public ResponseEntity<TransactionResponse> getTransaction(
      @RequestBody java.util.Map<String, UUID> request) {
    UUID uid = request.get("uid");
    return ResponseEntity.ok(mapToResponse(transactionService.getTransaction(uid)));
  }

  /**
   * 原子性更新指定交易紀錄。
   *
   * @param uid 欲更新交易的外部 UUID
   * @param request 更新請求，包含新金額、幣別、描述及樂觀鎖版本號
   * @return 包含更新後交易紀錄的 ResponseEntity
   */
  @PutMapping("/transactions/{uid}")
  public ResponseEntity<TransactionResponse> updateTransaction(
      @PathVariable UUID uid, @Valid @RequestBody AtomicUpdateRequest request) {
    AccountRecord record = transactionService.updateTransaction(uid, request);
    return ResponseEntity.ok(mapToResponse(record));
  }

  /**
   * 沖銷指定交易編號 (txId) 的整筆交易。
   *
   * @param txId 欲沖銷的交易編號
   * @return 204 No Content
   */
  @DeleteMapping("/transactions/tx/{txId}")
  public ResponseEntity<Void> reverseTransaction(@PathVariable String txId) {
    transactionService.reverseTransaction(txId);
    return ResponseEntity.noContent().build();
  }

  /**
   * 處理 Excel 批次匯入交易紀錄，先暫存至資料庫。
   *
   * @param principal 當前登入的使用者資訊
   * @param file 包含交易紀錄的 Excel 檔案
   * @return 包含批次匯入回應 (batchId 等資訊) 的 ResponseEntity
   * @throws RuntimeException 匯入過程發生錯誤
   */
  @PostMapping("/transactions/import")
  public ResponseEntity<com.grant.financial.dto.BatchImportResponse> importExcel(
      java.security.Principal principal,
      @org.springframework.web.bind.annotation.RequestParam("file")
          org.springframework.web.multipart.MultipartFile file) {
    try {
      String batchId = "BATCH-" + UUID.randomUUID().toString();
      List<AccountRecord> records =
          excelProcessingService.parseExcel(file.getInputStream(), batchId, principal.getName());
      transactionService.stageImport(records);
      return ResponseEntity.ok(
          new com.grant.financial.dto.BatchImportResponse(
              batchId, records.size(), java.util.Collections.emptyList()));
    } catch (Exception e) {
      throw new RuntimeException("Import failed", e);
    }
  }

  /**
   * 提交確認批次匯入的交易紀錄，使其生效。
   *
   * @param batchId 批次匯入的代碼
   * @param request 包含 batchId 的提交請求
   * @return 包含提交筆數訊息的 ResponseEntity
   */
  @PostMapping("/transactions/import/{batchId}/commit")
  public ResponseEntity<String> commitBatch(
      @PathVariable String batchId,
      @Valid @RequestBody com.grant.financial.dto.BatchCommitRequest request) {
    if (!batchId.equals(request.getBatchId())) {
      return ResponseEntity.badRequest().body("Batch ID mismatch");
    }
    int count = transactionService.commitBatch(batchId);
    return ResponseEntity.ok("Committed " + count + " records.");
  }

  /**
   * 回滾 (捨棄) 尚未提交的批次匯入暫存紀錄。
   *
   * @param batchId 欲捨棄的批次匯入代碼
   * @return 204 No Content
   */
  @DeleteMapping("/transactions/import/{batchId}")
  public ResponseEntity<Void> rollbackBatch(@PathVariable String batchId) {
    transactionService.rollbackBatch(batchId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/transactions/export")
  public ResponseEntity<byte[]> exportExcel(
      @org.springframework.web.bind.annotation.RequestParam(required = false) String accountNo) {
    // Dummy export for now, or fetch records
    List<AccountRecord> records =
        accountNo != null
            ? transactionService
                .getTransactionsByAccount(accountNo, Pageable.unpaged())
                .getContent()
            : java.util.Collections.emptyList();
    java.util.Map<String, String> accountNames = accountService.getAccountNoToNameMap();
    byte[] excelData = excelProcessingService.exportExcel(records, accountNames);
    org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
    headers.set(
        org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
        "attachment; filename=export.xlsx");
    return ResponseEntity.ok()
        .headers(headers)
        .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
        .body(excelData);
  }

  /**
   * 取得指定帳戶在時間範圍內的交易統計數據。
   *
   * @param accountNo 帳戶號碼
   * @param startDate 統計起始時間 (選填)
   * @param endDate 統計結束時間 (選填)
   * @return 包含統計結果的 ResponseEntity
   */
  @GetMapping("/accounts/{accountNo}/statistics")
  public ResponseEntity<com.grant.financial.dto.StatisticsResponse> getStatistics(
      @PathVariable String accountNo,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
          java.time.LocalDateTime startDate,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
          java.time.LocalDateTime endDate) {
    return ResponseEntity.ok(transactionService.getStatistics(accountNo, startDate, endDate));
  }

  /**
   * 將帳戶交易紀錄實體轉換為交易回應 DTO。
   *
   * @param record 交易紀錄實體
   * @return 交易回應 DTO
   */
  private TransactionResponse mapToResponse(AccountRecord record) {
    return new TransactionResponse(
        record.getUid(),
        record.getTxId(),
        record.getAccountNo(),
        record.getAmount(),
        record.getCurrency(),
        record.getDescription(),
        record.getStatus(),
        record.getCreatedDate(),
        record.getCreatedBy(),
        record.getLastModifiedDate(),
        record.getLastModifiedBy(),
        record.getTransactionDate(),
        record.getBatchId(),
        record.getVersion());
  }
}
