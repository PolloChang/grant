package com.grant.financial.controller;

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
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @Test
  @WithMockUser(username = "testuser")
  void should_GetAccounts_ReturnsOk() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.getAccountsByUser("testuser")).thenReturn(List.of(account));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$[0].accountName").value("Test Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_CreateAccount_ReturnsOk() throws Exception {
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
  void should_UpdateAccount_ReturnsOk() throws Exception {
    UUID accountUid = UUID.randomUUID();
    CreateAccountRequest request = new CreateAccountRequest("Updated Account", "USD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(accountUid);
    account.setAccountNo("ACC-789");
    account.setAccountName("Updated Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.updateAccount(eq(accountUid), eq("Updated Account"))).thenReturn(account);

    mockMvc
        .perform(
            put("/api/v1/user/accounts/" + accountUid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("ACC-789"))
        .andExpect(jsonPath("$.accountName").value("Updated Account"));
  }
}
