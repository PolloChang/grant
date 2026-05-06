package com.grant.financial.controller;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.AccountResponse;
import com.grant.financial.dto.CreateAccountRequest;
import com.grant.financial.service.FinancialAccountService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供 AccountController 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@RestController
@RequestMapping("/api/v1/user/accounts")
@RequiredArgsConstructor
public class AccountController {

  private final FinancialAccountService accountService;

  /**
   * 執行 getAccounts 操作。
   *
   * @param principal 相關的 principal 參數
   * @return 傳回執行結果 (ResponseEntity<List<AccountResponse>>)
   */
  @GetMapping
  public ResponseEntity<List<AccountResponse>> getAccounts(Principal principal) {
    List<FinancialAccount> accounts = accountService.getAccountsByUser(principal.getName());
    return ResponseEntity.ok(accounts.stream().map(this::mapToResponse).toList());
  }

  /**
   * 執行 createAccount 操作。
   *
   * @param principal 相關的 principal 參數
   * @param request 相關的 request 參數
   * @return 傳回執行結果 (ResponseEntity<AccountResponse>)
   */
  @PostMapping
  public ResponseEntity<AccountResponse> createAccount(
      Principal principal, @Valid @RequestBody CreateAccountRequest request) {
    FinancialAccount account =
        accountService.createAccount(
            principal.getName(), request.accountName(), request.currency());
    return ResponseEntity.ok(mapToResponse(account));
  }

  /**
   * 執行 updateAccount 操作。
   *
   * @param uid 相關的 uid 參數
   * @param request 相關的 request 參數
   * @return 傳回執行結果 (ResponseEntity<AccountResponse>)
   */
  @PutMapping("/{uid}")
  public ResponseEntity<AccountResponse> updateAccount(
      @PathVariable UUID uid, @Valid @RequestBody CreateAccountRequest request) {
    FinancialAccount account = accountService.updateAccount(uid, request.accountName());
    return ResponseEntity.ok(mapToResponse(account));
  }

  private AccountResponse mapToResponse(FinancialAccount account) {
    return new AccountResponse(
        account.getUid(),
        account.getAccountNo(),
        account.getAccountName(),
        account.getCurrency(),
        account.getStatus());
  }
}
