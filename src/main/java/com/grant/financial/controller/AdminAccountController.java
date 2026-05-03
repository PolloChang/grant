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

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('FINANCE_ADMIN', 'ORG_ADMIN')")
@RequiredArgsConstructor
public class AdminAccountController {

  private final FinancialAccountService accountService;
  private final TransactionService transactionService;

  @GetMapping("/accounts")
  public ResponseEntity<Page<AdminAccountResponse>> getAllAccounts(Pageable pageable) {
    Page<FinancialAccount> accounts = accountService.getAllAccounts(pageable);
    return ResponseEntity.ok(accounts.map(this::mapToAdminResponse));
  }

  @GetMapping("/transactions")
  public ResponseEntity<Page<TransactionResponse>> getAllTransactions(
      @org.springframework.web.bind.annotation.RequestParam(required = false) String accountNo,
      @org.springframework.web.bind.annotation.RequestParam(required = false) java.math.BigDecimal minAmount,
      Pageable pageable) {
    Page<AccountRecord> records =
        transactionService.getAllTransactions(accountNo, minAmount, pageable);
    return ResponseEntity.ok(records.map(this::mapToTransactionResponse));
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
