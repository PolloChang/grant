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
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.CreateAccountRequest;
import com.grant.financial.service.FinancialAccountService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
@ActiveProfiles("test")
class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @Test
  @WithMockUser(username = "user1", roles = "USER")
  void should_ReturnAccounts_When_UserIsAuthenticated() throws Exception {
    FinancialAccount account1 = new FinancialAccount();
    account1.setUid(UUID.randomUUID());
    account1.setAccountNo("ACC123");
    account1.setAccountName("Savings");
    account1.setCurrency("USD");
    account1.setStatus(0);

    when(accountService.getAccountsByUser("user1")).thenReturn(List.of(account1));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountNo").value("ACC123"))
        .andExpect(jsonPath("$[0].accountName").value("Savings"))
        .andExpect(jsonPath("$[0].currency").value("USD"));
  }

  @Test
  @WithMockUser(username = "user1", roles = "USER")
  void should_CreateAccount_When_RequestIsValid() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("New Account", "USD");

    FinancialAccount createdAccount = new FinancialAccount();
    createdAccount.setUid(UUID.randomUUID());
    createdAccount.setAccountNo("NEW_ACC_001");
    createdAccount.setAccountName("New Account");
    createdAccount.setCurrency("USD");
    createdAccount.setStatus(0);

    when(accountService.createAccount("user1", "New Account", "USD")).thenReturn(createdAccount);

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("NEW_ACC_001"))
        .andExpect(jsonPath("$.accountName").value("New Account"));
  }

  @Test
  @WithMockUser(username = "user1", roles = "USER")
  void should_UpdateAccount_When_RequestIsValid() throws Exception {
    UUID accountUid = UUID.randomUUID();
    CreateAccountRequest request = new CreateAccountRequest("Updated Name", "USD");

    FinancialAccount updatedAccount = new FinancialAccount();
    updatedAccount.setUid(accountUid);
    updatedAccount.setAccountNo("ACC_002");
    updatedAccount.setAccountName("Updated Name");
    updatedAccount.setCurrency("USD");
    updatedAccount.setStatus(0);

    when(accountService.updateAccount(eq(accountUid), eq("Updated Name"))).thenReturn(updatedAccount);

    mockMvc
        .perform(
            put("/api/v1/user/accounts/{uid}", accountUid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Updated Name"));
  }

  @Test
  void should_RedirectToLogin_When_UserIsNotAuthenticated() throws Exception {
    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().is3xxRedirection());
  }
}
