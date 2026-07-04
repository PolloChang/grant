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
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.FinancialAccountService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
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

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should return accounts for current user")
  void should_ReturnAccounts_For_CurrentUser() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("My Account");
    account.setCurrency("TWD");
    account.setStatus(0);

    when(accountService.getAccountsByUser("testuser")).thenReturn(List.of(account));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$[0].accountName").value("My Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should create account")
  void should_CreateAccount_When_ValidRequest() throws Exception {
    CreateAccountRequest req = new CreateAccountRequest("New Account", "USD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-999");
    account.setAccountName("New Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.createAccount("testuser", "New Account", "USD")).thenReturn(account);

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("ACC-999"))
        .andExpect(jsonPath("$.accountName").value("New Account"));
  }

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should update account name")
  void should_UpdateAccount_When_ValidRequest() throws Exception {
    UUID uid = UUID.randomUUID();
    CreateAccountRequest req = new CreateAccountRequest("Updated Account", "USD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(uid);
    account.setAccountNo("ACC-999");
    account.setAccountName("Updated Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.updateAccount(eq(uid), eq("Updated Account"))).thenReturn(account);

    mockMvc
        .perform(
            put("/api/v1/user/accounts/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Updated Account"));
  }

  @Test
  @DisplayName("Should redirect unauthenticated users")
  void should_Redirect_When_Unauthenticated() throws Exception {
    mockMvc.perform(get("/api/v1/user/accounts")).andExpect(status().is3xxRedirection());
  }
}
