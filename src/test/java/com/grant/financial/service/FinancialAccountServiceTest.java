package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import com.grant.financial.repository.FinancialAccountRepository;
import com.grant.financial.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FinancialAccountServiceTest {

  @Mock private FinancialAccountRepository accountRepository;

  @Mock private UserRepository userRepository;

  @InjectMocks private FinancialAccountService accountService;

  private User testUser;
  private FinancialAccount testAccount;
  private UUID testUid;

  @BeforeEach
  void setUp() {
    testUid = UUID.randomUUID();
    testUser = new User();
    testUser.setUsername("testuser");

    testAccount = new FinancialAccount();
    testAccount.setUid(testUid);
    testAccount.setAccountName("Test Account");
    testAccount.setCurrency("USD");
    testAccount.setUser(testUser);
    testAccount.setStatus(0);
  }

  @Test
  void should_CreateAccount_When_UserExists() {
    when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
    when(accountRepository.save(any(FinancialAccount.class))).thenAnswer(i -> i.getArgument(0));

    FinancialAccount account = accountService.createAccount("testuser", "New Account", "TWD");

    assertNotNull(account);
    assertNotNull(account.getUid());
    assertEquals("New Account", account.getAccountName());
    assertEquals("TWD", account.getCurrency());
    assertEquals(testUser, account.getUser());
    assertEquals(0, account.getStatus());
    verify(accountRepository, times(1)).save(any(FinancialAccount.class));
  }

  @Test
  void should_ThrowException_When_UserNotFoundOnCreate() {
    when(userRepository.findByUsername("unknownuser")).thenReturn(Optional.empty());

    assertThrows(
        RuntimeException.class,
        () -> accountService.createAccount("unknownuser", "New Account", "TWD"));
    verify(accountRepository, never()).save(any(FinancialAccount.class));
  }

  @Test
  void should_UpdateAccount_When_AccountExists() {
    when(accountRepository.findByUid(testUid)).thenReturn(Optional.of(testAccount));
    when(accountRepository.save(any(FinancialAccount.class))).thenAnswer(i -> i.getArgument(0));

    FinancialAccount account = accountService.updateAccount(testUid, "Updated Account");

    assertNotNull(account);
    assertEquals("Updated Account", account.getAccountName());
    verify(accountRepository, times(1)).save(testAccount);
  }

  @Test
  void should_GetAccountsByUser_When_UserExists() {
    when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
    when(accountRepository.findByUser(testUser)).thenReturn(List.of(testAccount));

    List<FinancialAccount> accounts = accountService.getAccountsByUser("testuser");

    assertNotNull(accounts);
    assertEquals(1, accounts.size());
    assertEquals(testAccount, accounts.get(0));
    verify(accountRepository, times(1)).findByUser(testUser);
  }
}
