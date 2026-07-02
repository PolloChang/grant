package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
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
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class AccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @DisplayName("GET /api/v1/user/accounts - 成功取得帳戶列表")
  @WithMockUser(username = "testUser")
  void should_ReturnAccounts_When_UserIsAuthenticated() throws Exception {
    // Arrange
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("1234567890");
    account.setAccountName("My Test Account");
    account.setCurrency("TWD");
    account.setStatus(1);

    when(accountService.getAccountsByUser("testUser")).thenReturn(List.of(account));

    // Act & Assert
    mockMvc
        .perform(get("/api/v1/user/accounts").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.size()").value(1))
        .andExpect(jsonPath("$[0].accountNo").value("1234567890"))
        .andExpect(jsonPath("$[0].accountName").value("My Test Account"))
        .andExpect(jsonPath("$[0].currency").value("TWD"))
        .andExpect(jsonPath("$[0].status").value(1));

    verify(accountService).getAccountsByUser("testUser");
  }

  @Test
  @DisplayName("GET /api/v1/user/accounts - 未登入應回傳 302 Redirection")
  void should_RedirectToLogin_When_UserIsNotAuthenticatedForGet() throws Exception {
    // Act & Assert
    mockMvc.perform(get("/api/v1/user/accounts")).andExpect(status().is3xxRedirection());
  }

  @Test
  @DisplayName("POST /api/v1/user/accounts - 成功建立帳戶")
  @WithMockUser(username = "testUser")
  void should_CreateAccount_When_RequestIsValid() throws Exception {
    // Arrange
    CreateAccountRequest request = new CreateAccountRequest("New Account", "TWD");
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("0987654321");
    account.setAccountName("New Account");
    account.setCurrency("TWD");
    account.setStatus(1);

    when(accountService.createAccount("testUser", "New Account", "TWD")).thenReturn(account);

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountNo").value("0987654321"))
        .andExpect(jsonPath("$.accountName").value("New Account"))
        .andExpect(jsonPath("$.currency").value("TWD"))
        .andExpect(jsonPath("$.status").value(1));

    verify(accountService).createAccount("testUser", "New Account", "TWD");
  }

  @Test
  @DisplayName("POST /api/v1/user/accounts - 驗證失敗應回傳 400 Bad Request")
  @WithMockUser(username = "testUser")
  void should_ReturnBadRequest_When_CreateAccountRequestIsInvalid() throws Exception {
    // Arrange
    CreateAccountRequest request = new CreateAccountRequest("", "TWD"); // Invalid: empty name

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("POST /api/v1/user/accounts - 未帶 CSRF Token 應回傳 403 Forbidden")
  @WithMockUser(username = "testUser")
  void should_ReturnForbidden_When_CreateAccountLacksCsrf() throws Exception {
    CreateAccountRequest request = new CreateAccountRequest("New Account", "TWD");
    mockMvc
        .perform(
            post("/api/v1/user/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("PUT /api/v1/user/accounts/{uid} - 成功更新帳戶")
  @WithMockUser(username = "testUser")
  void should_UpdateAccount_When_RequestIsValid() throws Exception {
    // Arrange
    UUID accountUid = UUID.randomUUID();
    CreateAccountRequest request = new CreateAccountRequest("Updated Account", "USD");
    FinancialAccount account = new FinancialAccount();
    account.setUid(accountUid);
    account.setAccountNo("1122334455");
    account.setAccountName("Updated Account");
    account.setCurrency("USD"); // Note: currency is not updated by service, but DTO might have it
    account.setStatus(1);

    when(accountService.updateAccount(eq(accountUid), eq("Updated Account"))).thenReturn(account);

    // Act & Assert
    mockMvc
        .perform(
            put("/api/v1/user/accounts/{uid}", accountUid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountName").value("Updated Account"));

    verify(accountService).updateAccount(accountUid, "Updated Account");
  }

  @Test
  @DisplayName("PUT /api/v1/user/accounts/{uid} - 驗證失敗應回傳 400 Bad Request")
  @WithMockUser(username = "testUser")
  void should_ReturnBadRequest_When_UpdateAccountRequestIsInvalid() throws Exception {
    // Arrange
    UUID accountUid = UUID.randomUUID();
    CreateAccountRequest request = new CreateAccountRequest(null, "USD"); // Invalid: null name

    // Act & Assert
    mockMvc
        .perform(
            put("/api/v1/user/accounts/{uid}", accountUid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }
}
