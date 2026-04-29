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

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TransactionController {

  private final TransactionService transactionService;

  @GetMapping("/accounts/{accountNo}/balance")
  public ResponseEntity<BigDecimal> getBalance(@PathVariable String accountNo) {
    return ResponseEntity.ok(transactionService.getBalance(accountNo));
  }

  @GetMapping("/accounts/{accountNo}/transactions")
  public ResponseEntity<Page<TransactionResponse>> getTransactions(
      @PathVariable String accountNo, Pageable pageable) {
    Page<AccountRecord> records = transactionService.getTransactionsByAccount(accountNo, pageable);
    return ResponseEntity.ok(records.map(this::mapToResponse));
  }

  @PostMapping("/transactions/{accountNo}/deposit")
  public ResponseEntity<TransactionResponse> deposit(
      @PathVariable String accountNo, @Valid @RequestBody DepositRequest request) {
    AccountRecord record =
        transactionService.deposit(
            accountNo, request.amount(), request.currency(), request.description());
    return ResponseEntity.ok(mapToResponse(record));
  }

  @PostMapping("/transactions/{accountNo}/withdraw")
  public ResponseEntity<TransactionResponse> withdraw(
      @PathVariable String accountNo, @Valid @RequestBody WithdrawRequest request) {
    AccountRecord record =
        transactionService.withdraw(
            accountNo, request.amount(), request.currency(), request.description());
    return ResponseEntity.ok(mapToResponse(record));
  }

  @PostMapping("/transactions/{accountNo}/transfer")
  public ResponseEntity<String> transfer(
      @PathVariable String accountNo, @Valid @RequestBody TransferRequest request) {
    String txId =
        transactionService.transfer(
            accountNo, request.toAccount(), request.amount(), request.currency());
    return ResponseEntity.ok(txId);
  }

  @PutMapping("/transactions/{uid}")
  public ResponseEntity<TransactionResponse> updateTransaction(
      @PathVariable UUID uid, @Valid @RequestBody AtomicUpdateRequest request) {
    AccountRecord record = transactionService.updateTransaction(uid, request);
    return ResponseEntity.ok(mapToResponse(record));
  }

  @DeleteMapping("/transactions/tx/{txId}")
  public ResponseEntity<Void> reverseTransaction(@PathVariable String txId) {
    transactionService.reverseTransaction(txId);
    return ResponseEntity.noContent().build();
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
        record.getCreatedDate());
  }
}
