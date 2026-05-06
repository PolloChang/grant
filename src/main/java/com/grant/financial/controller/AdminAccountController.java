package com.grant.financial.controller;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.AdminAccountResponse;
import com.grant.financial.dto.TransactionResponse;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供 AdminAccountController 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('FINANCE_ADMIN', 'ORG_ADMIN')")
@RequiredArgsConstructor
public class AdminAccountController {

  private final FinancialAccountService accountService;
  private final TransactionService transactionService;
  private final com.grant.financial.service.ExcelProcessingService excelService;

  /**
   * 執行 getAllAccounts 操作。
   *
   * @param pageable 相關的 pageable 參數
   * @return 傳回執行結果 (ResponseEntity<Page<AdminAccountResponse>>)
   */
  @GetMapping("/accounts")
  public ResponseEntity<Page<AdminAccountResponse>> getAllAccounts(Pageable pageable) {
    Page<FinancialAccount> accounts = accountService.getAllAccounts(pageable);
    return ResponseEntity.ok(accounts.map(this::mapToAdminResponse));
  }

  /**
   * 執行 getAllTransactions 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @param minAmount 相關的 minAmount 參數
   * @param pageable 相關的 pageable 參數
   * @return 傳回執行結果 (ResponseEntity<Page<TransactionResponse>>)
   */
  @GetMapping("/transactions")
  @PreAuthorize("hasRole('FINANCE_ADMIN')")
  public ResponseEntity<Page<TransactionResponse>> getAllTransactions(
      @org.springframework.web.bind.annotation.RequestParam(required = false) String accountNo,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          java.math.BigDecimal minAmount,
      Pageable pageable) {
    Page<AccountRecord> records =
        transactionService.getAllTransactions(accountNo, minAmount, pageable);
    return ResponseEntity.ok(records.map(this::mapToTransactionResponse));
  }

  /**
   * 執行 exportTransactions 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @param minAmount 相關的 minAmount 參數
   * @return 傳回執行結果 (ResponseEntity<byte[]>)
   */
  @GetMapping("/export")
  @PreAuthorize("hasRole('FINANCE_ADMIN')")
  public ResponseEntity<byte[]> exportTransactions(
      @org.springframework.web.bind.annotation.RequestParam(required = false) String accountNo,
      @org.springframework.web.bind.annotation.RequestParam(required = false)
          java.math.BigDecimal minAmount) {
    java.util.List<AccountRecord> records =
        transactionService.getAllTransactionsList(accountNo, minAmount);
    java.util.Map<String, String> accountNames = accountService.getAccountNoToNameMap();
    byte[] excelContent = excelService.exportExcel(records, accountNames);

    return ResponseEntity.ok()
        .header(
            org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"transactions_export.xlsx\"")
        .contentType(
            org.springframework.http.MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(excelContent);
  }

  /**
   * 執行 getGlobalStatistics 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @param startDate 相關的 startDate 參數
   * @param endDate 相關的 endDate 參數
   * @return 傳回執行結果 (ResponseEntity<com.grant.financial.dto.StatisticsResponse>)
   */
  @GetMapping("/transactions/statistics")
  @PreAuthorize("hasRole('FINANCE_ADMIN')")
  public ResponseEntity<com.grant.financial.dto.StatisticsResponse> getGlobalStatistics(
      @org.springframework.web.bind.annotation.RequestParam(required = false) String accountNo,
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

  private AdminAccountResponse mapToAdminResponse(FinancialAccount account) {
    return new AdminAccountResponse(
        account.getUid(),
        account.getAccountNo(),
        account.getAccountName(),
        account.getCurrency(),
        account.getStatus(),
        account.getUser() != null ? account.getUser().getUsername() : "SYSTEM");
  }

  private TransactionResponse mapToTransactionResponse(AccountRecord record) {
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
