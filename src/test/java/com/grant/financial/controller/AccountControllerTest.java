package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.CreateAccountRequest;
import com.grant.financial.service.FinancialAccountService;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@WebMvcTest(AccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
public class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private com.grant.financial.repository.UserRepository userRepository;

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnAccounts_When_GetAccountsIsCalled() throws Exception {
    FinancialAccount account = new FinancialAccount();
    UUID uid = UUID.randomUUID();
    account.setUid(uid);
    account.setAccountNo("ACC-123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);

    when(accountService.getAccountsByUser("testuser"))
        .thenReturn(Collections.singletonList(account));

    mockMvc
        .perform(MockMvcRequestBuilders.get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].uid").value(uid.toString()))
        .andExpect(jsonPath("$[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$[0].accountName").value("Test Account"))
        .andExpect(jsonPath("$[0].currency").value("USD"))
        .andExpect(jsonPath("$[0].status").value(0));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnCreatedAccount_When_CreateAccountIsCalled() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("New Account", "EUR");

    FinancialAccount account = new FinancialAccount();
    UUID uid = UUID.randomUUID();
    account.setUid(uid);
    account.setAccountNo("ACC-456");
    account.setAccountName("New Account");
    account.setCurrency("EUR");
    account.setStatus(0);

    when(accountService.createAccount("testuser", "New Account", "EUR")).thenReturn(account);

    mockMvc
        .perform(
            MockMvcRequestBuilders.post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.uid").value(uid.toString()))
        .andExpect(jsonPath("$.accountNo").value("ACC-456"))
        .andExpect(jsonPath("$.accountName").value("New Account"))
        .andExpect(jsonPath("$.currency").value("EUR"))
        .andExpect(jsonPath("$.status").value(0));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnUpdatedAccount_When_UpdateAccountIsCalled() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("Updated Account", "EUR");
    UUID uid = UUID.randomUUID();

    FinancialAccount account = new FinancialAccount();
    account.setUid(uid);
    account.setAccountNo("ACC-789");
    account.setAccountName("Updated Account");
    account.setCurrency("EUR");
    account.setStatus(0);

    when(accountService.updateAccount(eq(uid), eq("Updated Account"))).thenReturn(account);

    mockMvc
        .perform(
            MockMvcRequestBuilders.put("/api/v1/user/accounts/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.uid").value(uid.toString()))
        .andExpect(jsonPath("$.accountNo").value("ACC-789"))
        .andExpect(jsonPath("$.accountName").value("Updated Account"))
        .andExpect(jsonPath("$.currency").value("EUR"))
        .andExpect(jsonPath("$.status").value(0));
  }
}
