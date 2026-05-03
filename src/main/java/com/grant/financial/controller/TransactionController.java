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

/** 類別說明。 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TransactionController {

  private final TransactionService transactionService;
  private final com.grant.financial.service.ExcelProcessingService excelProcessingService;
  private final com.grant.financial.service.FinancialAccountService accountService;

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @return 傳回 ResponseEntity<BigDecimal>
   */
  @GetMapping("/accounts/{accountNo}/balance")
  public ResponseEntity<BigDecimal> getBalance(@PathVariable String accountNo) {
    return ResponseEntity.ok(transactionService.getBalance(accountNo));
  }

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param pageable 參數 pageable
   * @return 傳回 ResponseEntity<Page<TransactionResponse>>
   */
  @GetMapping("/accounts/{accountNo}/transactions")
  public ResponseEntity<Page<TransactionResponse>> getTransactions(
      @PathVariable String accountNo, Pageable pageable) {
    Page<AccountRecord> records = transactionService.getTransactionsByAccount(accountNo, pageable);
    return ResponseEntity.ok(records.map(this::mapToResponse));
  }

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param request 參數 request
   * @return 傳回 ResponseEntity<TransactionResponse>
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
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param request 參數 request
   * @return 傳回 ResponseEntity<TransactionResponse>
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
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param request 參數 request
   * @return 傳回 ResponseEntity<String>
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
   * 方法說明。
   *
   * @param request 參數 request
   * @return 傳回 ResponseEntity<TransactionResponse>
   */
  @PostMapping("/transactions/details")
  public ResponseEntity<TransactionResponse> getTransaction(
      @RequestBody java.util.Map<String, UUID> request) {
    UUID uid = request.get("uid");
    return ResponseEntity.ok(mapToResponse(transactionService.getTransaction(uid)));
  }

  /**
   * 方法說明。
   *
   * @param uid 參數 uid
   * @param request 參數 request
   * @return 傳回 ResponseEntity<TransactionResponse>
   */
  @PutMapping("/transactions/{uid}")
  public ResponseEntity<TransactionResponse> updateTransaction(
      @PathVariable UUID uid, @Valid @RequestBody AtomicUpdateRequest request) {
    AccountRecord record = transactionService.updateTransaction(uid, request);
    return ResponseEntity.ok(mapToResponse(record));
  }

  /**
   * 方法說明。
   *
   * @param txId 參數 txId
   * @return 傳回 ResponseEntity<Void>
   */
  @DeleteMapping("/transactions/tx/{txId}")
  public ResponseEntity<Void> reverseTransaction(@PathVariable String txId) {
    transactionService.reverseTransaction(txId);
    return ResponseEntity.noContent().build();
  }

  /**
   * 方法說明。
   *
   * @param principal 參數 principal
   * @param file 參數 file
   * @return 傳回 ResponseEntity<com.grant.financial.dto.BatchImportResponse>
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
   * 方法說明。
   *
   * @param batchId 參數 batchId
   * @param request 參數 request
   * @return 傳回 ResponseEntity<String>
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
   * 方法說明。
   *
   * @param batchId 參數 batchId
   * @return 傳回 ResponseEntity<Void>
   */
  @DeleteMapping("/transactions/import/{batchId}")
  public ResponseEntity<Void> rollbackBatch(@PathVariable String batchId) {
    transactionService.rollbackBatch(batchId);
    return ResponseEntity.noContent().build();
  }

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @return 傳回 ResponseEntity<byte[]>
   */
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
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param startDate 參數 startDate
   * @param endDate 參數 endDate
   * @return 傳回 ResponseEntity<com.grant.financial.dto.StatisticsResponse>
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
