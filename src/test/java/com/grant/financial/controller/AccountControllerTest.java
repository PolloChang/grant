package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.CreateAccountRequest;
import com.grant.financial.service.FinancialAccountService;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnAccounts_When_UserIsAuthenticated() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.getAccountsByUser("testuser")).thenReturn(Collections.singletonList(account));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$[0].accountName").value("Test Account"))
        .andExpect(jsonPath("$[0].currency").value("USD"));
  }

  @Test
  void should_ReturnUnauthorized_When_GettingAccountsWithoutAuthentication() throws Exception {
    mockMvc.perform(get("/api/v1/user/accounts")).andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_CreateAccountSuccessfully_When_ValidRequest() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("New Account", "USD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-456");
    account.setAccountName("New Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.createAccount("testuser", "New Account", "USD")).thenReturn(account);

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("ACC-456"))
        .andExpect(jsonPath("$.accountName").value("New Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnBadRequest_When_CreateAccountRequestIsInvalid() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("", "USD"); // Invalid blank name

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_UpdateAccountSuccessfully_When_ValidRequest() throws Exception {
    UUID uid = UUID.randomUUID();
    CreateAccountRequest request = new CreateAccountRequest("Updated Account", "USD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(uid);
    account.setAccountNo("ACC-789");
    account.setAccountName("Updated Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.updateAccount(eq(uid), eq("Updated Account"))).thenReturn(account);

    mockMvc
        .perform(
            put("/api/v1/user/accounts/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Updated Account"));
  }
}
