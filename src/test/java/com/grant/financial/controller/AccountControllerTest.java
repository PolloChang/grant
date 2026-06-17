package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.FinancialAccountService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
@Import(SecurityConfig.class)
class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private UserRepository userRepository;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  private FinancialAccount testAccount;
  private UUID testUid;

  @BeforeEach
  void setUp() {
    testUid = UUID.randomUUID();
    testAccount = new FinancialAccount();
    testAccount.setUid(testUid);
    testAccount.setAccountNo("ACC-12345");
    testAccount.setAccountName("Test Account");
    testAccount.setCurrency("USD");
    testAccount.setStatus(0);
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnAccountsList_When_GetAccountsRequested() throws Exception {
    when(accountService.getAccountsByUser("testuser")).thenReturn(List.of(testAccount));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountName").value("Test Account"))
        .andExpect(jsonPath("$[0].accountNo").value("ACC-12345"))
        .andExpect(jsonPath("$[0].currency").value("USD"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_CreateAccount_When_ValidRequestProvided() throws Exception {
    when(accountService.createAccount("testuser", "New Account", "USD")).thenReturn(testAccount);

    String requestBody = "{\"accountName\":\"New Account\",\"currency\":\"USD\"}";

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Test Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnBadRequest_When_CreateAccountWithInvalidData() throws Exception {
    String invalidRequestBody = "{\"accountName\":\"\",\"currency\":\"USD\"}";

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequestBody))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_UpdateAccount_When_ValidRequestProvided() throws Exception {
    when(accountService.updateAccount(eq(testUid), eq("Updated Account"))).thenReturn(testAccount);

    String requestBody = "{\"accountName\":\"Updated Account\",\"currency\":\"USD\"}";

    mockMvc
        .perform(
            put("/api/v1/user/accounts/{uid}", testUid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Test Account"));
  }
}
