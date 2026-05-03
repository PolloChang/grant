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

@Service
@RequiredArgsConstructor
public class FinancialAccountService {

  private final FinancialAccountRepository accountRepository;
  private final UserRepository userRepository;

  @Transactional(readOnly = true)
  public List<FinancialAccount> getAccountsByUser(String username) {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    return accountRepository.findByUser(user);
  }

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

  @Transactional
  public FinancialAccount updateAccount(UUID uid, String accountName) {
    FinancialAccount account =
        accountRepository
            .findByUid(uid)
            .orElseThrow(() -> new RuntimeException("Account not found: " + uid));
    account.setAccountName(accountName);
    return accountRepository.save(account);
  }

  @Transactional(readOnly = true)
  public boolean hasAccounts(String username) {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    return !accountRepository.findByUser(user).isEmpty();
  }

  @Transactional(readOnly = true)
  public org.springframework.data.domain.Page<FinancialAccount> getAllAccounts(
      org.springframework.data.domain.Pageable pageable) {
    return accountRepository.findAllWithUser(pageable);
  }

  @Transactional(readOnly = true)
  public java.util.Map<String, String> getAccountNoToNameMap() {
    return accountRepository.findAll().stream()
        .collect(
            java.util.stream.Collectors.toMap(
                FinancialAccount::getAccountNo, FinancialAccount::getAccountName, (a, b) -> a));
  }
}
