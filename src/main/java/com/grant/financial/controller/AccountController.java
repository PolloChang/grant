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

/** 使用者帳戶 REST API 控制器。 提供一般使用者查詢、建立與更新自己財務帳戶的功能。 */
@RestController
@RequestMapping("/api/v1/user/accounts")
@RequiredArgsConstructor
public class AccountController {

  private final FinancialAccountService accountService;

  /**
   * 方法說明。
   *
   * @param principal 參數 principal
   * @return 傳回 ResponseEntity<List<AccountResponse>>
   */
  @GetMapping
  public ResponseEntity<List<AccountResponse>> getAccounts(Principal principal) {
    List<FinancialAccount> accounts = accountService.getAccountsByUser(principal.getName());
    return ResponseEntity.ok(accounts.stream().map(this::mapToResponse).toList());
  }

  /**
   * 為當前登入使用者建立新的財務帳戶。
   *
   * @param principal 當前登入的使用者資訊
   * @param request 建立帳戶的請求內容，包含帳戶名稱與幣別
   * @return 包含剛建立的帳戶回應 DTO 的 ResponseEntity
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
   * 更新指定的財務帳戶名稱。
   *
   * @param uid 欲更新的帳戶外部 UUID
   * @param request 更新帳戶的請求內容，包含新的帳戶名稱
   * @return 包含更新後帳戶回應 DTO 的 ResponseEntity
   */
  @PutMapping("/{uid}")
  public ResponseEntity<AccountResponse> updateAccount(
      @PathVariable UUID uid, @Valid @RequestBody CreateAccountRequest request) {
    FinancialAccount account = accountService.updateAccount(uid, request.accountName());
    return ResponseEntity.ok(mapToResponse(account));
  }

  /**
   * 將財務帳戶實體轉換為帳戶回應 DTO。
   *
   * @param account 財務帳戶實體
   * @return 帳戶回應 DTO
   */
  private AccountResponse mapToResponse(FinancialAccount account) {
    return new AccountResponse(
        account.getUid(),
        account.getAccountNo(),
        account.getAccountName(),
        account.getCurrency(),
        account.getStatus());
  }
}
