package com.grant.financial.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import com.grant.financial.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AccountServiceIT {

  @Autowired
  private FinancialAccountService accountService;

  @Autowired
  private UserRepository userRepository;

  @BeforeEach
  void setUp() {
    if (userRepository.findByUsername("testuser").isEmpty()) {
      User user = new User();
      user.setUsername("testuser");
      user.setPassword("password");
      user.setRole("ROLE_USER");
      user.setUid(java.util.UUID.randomUUID());
      userRepository.save(user);
    }
  }

  @Test
  void should_CreateAndRetrieveAccount() {
    // Given
    String username = "testuser";
    
    // When
    FinancialAccount account = accountService.createAccount(username, "My Wallet", "TWD");
    List<FinancialAccount> accounts = accountService.getAccountsByUser(username);
    
    // Then
    assertThat(account.getUid()).isNotNull();
    assertThat(account.getAccountName()).isEqualTo("My Wallet");
    assertThat(accounts).hasSize(1);
    assertThat(accounts.get(0).getAccountNo()).startsWith("ACC-");
    assertThat(accountService.hasAccounts(username)).isTrue();
  }

  @Test
  void should_UpdateAccountName() {
    // Given
    FinancialAccount account = accountService.createAccount("testuser", "Old Name", "USD");
    
    // When
    FinancialAccount updated = accountService.updateAccount(account.getUid(), "New Name");
    
    // Then
    assertThat(updated.getAccountName()).isEqualTo("New Name");
    assertThat(updated.getUid()).isEqualTo(account.getUid());
  }
}
