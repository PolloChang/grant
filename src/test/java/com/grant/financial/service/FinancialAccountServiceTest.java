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

  /**
   * 測試 {@link FinancialAccountService#hasAccounts(String)} 方法。
   * <p>當使用者存在且有關聯帳戶時，應傳回 true。</p>
   */
  @Test
  void should_ReturnTrue_When_UserHasAccounts() {
    when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
    when(accountRepository.findByUser(testUser)).thenReturn(List.of(testAccount));

    boolean hasAccounts = accountService.hasAccounts("testuser");

    assertTrue(hasAccounts);
    verify(userRepository, times(1)).findByUsername("testuser");
    verify(accountRepository, times(1)).findByUser(testUser);
  }

  /**
   * 測試 {@link FinancialAccountService#hasAccounts(String)} 方法。
   * <p>當使用者存在但沒有關聯帳戶時，應傳回 false。</p>
   */
  @Test
  void should_ReturnFalse_When_UserHasNoAccounts() {
    when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
    when(accountRepository.findByUser(testUser)).thenReturn(List.of());

    boolean hasAccounts = accountService.hasAccounts("testuser");

    assertFalse(hasAccounts);
    verify(userRepository, times(1)).findByUsername("testuser");
    verify(accountRepository, times(1)).findByUser(testUser);
  }

  /**
   * 測試 {@link FinancialAccountService#getAllAccounts(org.springframework.data.domain.Pageable)} 方法。
   * <p>應傳回包含所有帳戶的 Page 物件。</p>
   */
  @Test
  void should_ReturnAllAccounts_When_GetAllAccounts() {
    org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
    org.springframework.data.domain.Page<FinancialAccount> page = new org.springframework.data.domain.PageImpl<>(List.of(testAccount));

    when(accountRepository.findAllWithUser(pageable)).thenReturn(page);

    org.springframework.data.domain.Page<FinancialAccount> result = accountService.getAllAccounts(pageable);

    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals(testAccount, result.getContent().get(0));
    verify(accountRepository, times(1)).findAllWithUser(pageable);
  }

  /**
   * 測試 {@link FinancialAccountService#getAccountNoToNameMap()} 方法。
   * <p>應傳回包含帳戶號碼與名稱對應的 Map。</p>
   */
  @Test
  void should_ReturnAccountMap_When_GetAccountNoToNameMap() {
    testAccount.setAccountNo("ACC-12345");
    when(accountRepository.findAll()).thenReturn(List.of(testAccount));

    java.util.Map<String, String> map = accountService.getAccountNoToNameMap();

    assertNotNull(map);
    assertEquals(1, map.size());
    assertEquals("Test Account", map.get("ACC-12345"));
    verify(accountRepository, times(1)).findAll();
  }
}
