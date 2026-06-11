package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.CreateAccountRequest;
import com.grant.financial.service.FinancialAccountService;
import java.util.Collections;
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
@Import({SecurityConfig.class})
public class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  private FinancialAccount testAccount;
  private UUID testUid;

  @BeforeEach
  void setUp() {
    testUid = UUID.randomUUID();
    testAccount = new FinancialAccount();
    testAccount.setUid(testUid);
    testAccount.setAccountNo("ACC123");
    testAccount.setAccountName("Test Account");
    testAccount.setCurrency("USD");
    testAccount.setStatus(0);
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_GetAccounts_When_UserIsAuthenticated() throws Exception {
    when(accountService.getAccountsByUser("testuser"))
        .thenReturn(Collections.singletonList(testAccount));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountNo").value("ACC123"))
        .andExpect(jsonPath("$[0].accountName").value("Test Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_CreateAccount_When_ValidRequest() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("New Account", "TWD");

    FinancialAccount newAccount = new FinancialAccount();
    newAccount.setUid(UUID.randomUUID());
    newAccount.setAccountNo("ACC456");
    newAccount.setAccountName("New Account");
    newAccount.setCurrency("TWD");
    newAccount.setStatus(0);

    when(accountService.createAccount(eq("testuser"), eq("New Account"), eq("TWD")))
        .thenReturn(newAccount);

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("ACC456"))
        .andExpect(jsonPath("$.accountName").value("New Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_UpdateAccount_When_ValidRequest() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("Updated Name", "USD");

    FinancialAccount updatedAccount = new FinancialAccount();
    updatedAccount.setUid(testUid);
    updatedAccount.setAccountNo("ACC123");
    updatedAccount.setAccountName("Updated Name");
    updatedAccount.setCurrency("USD");
    updatedAccount.setStatus(0);

    when(accountService.updateAccount(eq(testUid), eq("Updated Name")))
        .thenReturn(updatedAccount);

    mockMvc
        .perform(
            put("/api/v1/user/accounts/" + testUid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Updated Name"));
  }
}
