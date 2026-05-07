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

/** 財務帳戶業務邏輯服務。 提供帳戶的新增、修改、查詢等功能。 */
@Service
@RequiredArgsConstructor
public class FinancialAccountService {

  private final FinancialAccountRepository accountRepository;
  private final UserRepository userRepository;

  /**
   * 根據使用者名稱取得其所有財務帳戶。
   *
   * @param username 使用者名稱
   * @return 財務帳戶列表
   * @throws RuntimeException 若找不到使用者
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
   * 為指定使用者建立新的財務帳戶。
   *
   * @param username 使用者名稱
   * @param accountName 帳戶名稱
   * @param currency 帳戶幣別
   * @return 建立完成的財務帳戶
   * @throws RuntimeException 若找不到使用者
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
   * 根據 UID 更新帳戶名稱。
   *
   * @param uid 帳戶的外部 UUID 識別碼
   * @param accountName 新的帳戶名稱
   * @return 更新後的財務帳戶
   * @throws RuntimeException 若找不到指定的帳戶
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
   * 檢查指定使用者是否擁有至少一個帳戶。
   *
   * @param username 使用者名稱
   * @return 若有帳戶則回傳 true，否則回傳 false
   * @throws RuntimeException 若找不到使用者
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
   * 取得系統內所有財務帳戶的分頁資料。
   *
   * @param pageable 分頁參數
   * @return 包含所有財務帳戶的分頁結果
   */
  @Transactional(readOnly = true)
  public org.springframework.data.domain.Page<FinancialAccount> getAllAccounts(
      org.springframework.data.domain.Pageable pageable) {
    return accountRepository.findAllWithUser(pageable);
  }

  /**
   * 取得所有帳戶號碼與帳戶名稱的對應表。
   *
   * @return 帳號與帳戶名稱的 Map 集合
   */
  @Transactional(readOnly = true)
  public java.util.Map<String, String> getAccountNoToNameMap() {
    return accountRepository.findAll().stream()
        .collect(
            java.util.stream.Collectors.toMap(
                FinancialAccount::getAccountNo, FinancialAccount::getAccountName, (a, b) -> a));
  }
}
