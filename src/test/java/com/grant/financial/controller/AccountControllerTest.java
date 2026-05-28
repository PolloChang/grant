package com.grant.financial.controller;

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
  void getAccounts_ReturnsOk() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("My Wallet");
    account.setCurrency("TWD");
    account.setStatus(0);

    when(accountService.getAccountsByUser("testuser")).thenReturn(List.of(account));

    mockMvc
        .perform(get("/api/v1/user/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$[0].accountName").value("My Wallet"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void createAccount_ReturnsOk() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("New Bank", "TWD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-456");
    account.setAccountName("New Bank");
    account.setCurrency("TWD");
    account.setStatus(0);

    when(accountService.createAccount(eq("testuser"), eq("New Bank"), eq("TWD")))
        .thenReturn(account);

    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("ACC-456"))
        .andExpect(jsonPath("$.accountName").value("New Bank"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void updateAccount_ReturnsOk() throws Exception {
    UUID uid = UUID.randomUUID();
    CreateAccountRequest request = new CreateAccountRequest("Updated Name", "TWD");

    FinancialAccount account = new FinancialAccount();
    account.setUid(uid);
    account.setAccountNo("ACC-789");
    account.setAccountName("Updated Name");
    account.setCurrency("TWD");
    account.setStatus(0);

    when(accountService.updateAccount(eq(uid), eq("Updated Name"))).thenReturn(account);

    mockMvc
        .perform(
            put("/api/v1/user/accounts/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("ACC-789"))
        .andExpect(jsonPath("$.accountName").value("Updated Name"));
  }
}
