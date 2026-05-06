package com.grant.financial.service;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import com.grant.financial.repository.FinancialAccountRepository;
import com.grant.financial.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 提供 FinancialAccountService 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Service
@RequiredArgsConstructor
public class FinancialAccountService {

  private final FinancialAccountRepository accountRepository;
  private final UserRepository userRepository;

  /**
   * 執行 getAccountsByUser 操作。
   *
   * @param username 相關的 username 參數
   * @return 傳回執行結果 (List<FinancialAccount>)
   */
  @Transactional(readOnly = true)
  public List<FinancialAccount> getAccountsByUser(String username) {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    return accountRepository.findByUser(user);
  }

  /**
   * 執行 createAccount 操作。
   *
   * @param username 相關的 username 參數
   * @param accountName 相關的 accountName 參數
   * @param currency 相關的 currency 參數
   * @return 傳回執行結果 (FinancialAccount)
   */
  @Transactional
  public FinancialAccount createAccount(String username, String accountName, String currency) {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountName(accountName);
    account.setCurrency(currency);
    account.setAccountNo("ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    account.setUser(user);
    account.setStatus(0); // 0: Active

    return accountRepository.save(account);
  }

  /**
   * 執行 updateAccount 操作。
   *
   * @param uid 相關的 uid 參數
   * @param accountName 相關的 accountName 參數
   * @return 傳回執行結果 (FinancialAccount)
   */
  @Transactional
  public FinancialAccount updateAccount(UUID uid, String accountName) {
    FinancialAccount account =
        accountRepository
            .findByUid(uid)
            .orElseThrow(() -> new RuntimeException("Account not found: " + uid));
    account.setAccountName(accountName);
    return accountRepository.save(account);
  }

  /**
   * 執行 hasAccounts 操作。
   *
   * @param username 相關的 username 參數
   * @return 傳回執行結果 (boolean)
   */
  @Transactional(readOnly = true)
  public boolean hasAccounts(String username) {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    return !accountRepository.findByUser(user).isEmpty();
  }

  /**
   * 執行 getAllAccounts 操作。
   *
   * @param pageable 相關的 pageable 參數
   * @return 傳回執行結果 (org.springframework.data.domain.Page<FinancialAccount>)
   */
  @Transactional(readOnly = true)
  public org.springframework.data.domain.Page<FinancialAccount> getAllAccounts(
      org.springframework.data.domain.Pageable pageable) {
    return accountRepository.findAllWithUser(pageable);
  }

  /**
   * 執行 getAccountNoToNameMap 操作。
   *
   * @return 傳回執行結果 (java.util.Map<String, String>)
   */
  @Transactional(readOnly = true)
  public java.util.Map<String, String> getAccountNoToNameMap() {
    return accountRepository.findAll().stream()
        .collect(
            java.util.stream.Collectors.toMap(
                FinancialAccount::getAccountNo, FinancialAccount::getAccountName, (a, b) -> a));
  }
}
