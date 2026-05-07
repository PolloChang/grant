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

/** 管理員專用的帳戶與交易 REST API 控制器。 負責處理系統整體的帳戶查詢、交易查詢、匯出與統計等功能。 */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('FINANCE_ADMIN', 'ORG_ADMIN')")
@RequiredArgsConstructor
public class AdminAccountController {

  private final FinancialAccountService accountService;
  private final TransactionService transactionService;
  private final com.grant.financial.service.ExcelProcessingService excelService;

  /**
   * 取得系統中所有財務帳戶的分頁資料。
   *
   * @param pageable 分頁參數
   * @return 包含所有帳戶回應 DTO 的 ResponseEntity
   */
  @GetMapping("/accounts")
  public ResponseEntity<Page<AdminAccountResponse>> getAllAccounts(Pageable pageable) {
    Page<FinancialAccount> accounts = accountService.getAllAccounts(pageable);
    return ResponseEntity.ok(accounts.map(this::mapToAdminResponse));
  }

  /**
   * 根據條件查詢系統中所有交易紀錄的分頁資料。 僅限 ROLE_FINANCE_ADMIN 角色存取。
   *
   * @param accountNo 指定查詢的帳戶號碼 (選填)
   * @param minAmount 最小交易金額 (選填)
   * @param pageable 分頁參數
   * @return 包含交易紀錄回應 DTO 的 ResponseEntity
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
   * 根據條件將所有交易紀錄匯出成 Excel 檔案。 僅限 ROLE_FINANCE_ADMIN 角色存取。
   *
   * @param accountNo 指定匯出的帳戶號碼 (選填)
   * @param minAmount 最小交易金額 (選填)
   * @return 包含 Excel 檔案內容的 ResponseEntity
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
   * 取得全域或指定條件下的交易統計數據 (總收入、總支出)。 僅限 ROLE_FINANCE_ADMIN 角色存取。
   *
   * @param accountNo 指定統計的帳戶號碼 (選填)
   * @param startDate 統計起始時間 (選填)
   * @param endDate 統計結束時間 (選填)
   * @return 包含統計數據回應 DTO 的 ResponseEntity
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

  /**
   * 將財務帳戶實體轉換為管理員視角的帳戶回應 DTO。
   *
   * @param account 財務帳戶實體
   * @return 管理員帳戶回應 DTO
   */
  private AdminAccountResponse mapToAdminResponse(FinancialAccount account) {
    return new AdminAccountResponse(
        account.getUid(),
        account.getAccountNo(),
        account.getAccountName(),
        account.getCurrency(),
        account.getStatus(),
        account.getUser() != null ? account.getUser().getUsername() : "SYSTEM");
  }

  /**
   * 將交易紀錄實體轉換為交易回應 DTO。
   *
   * @param record 交易紀錄實體
   * @return 交易紀錄回應 DTO
   */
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
