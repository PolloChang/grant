package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should get all accounts for admin")
  void should_GetAllAccounts_When_UserIsAdmin() throws Exception {
    User user = new User();
    user.setUsername("testuser");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);
    account.setUser(user);

    Page<FinancialAccount> page = new PageImpl<>(List.of(account));
    when(accountService.getAllAccounts(any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should get all transactions")
  void should_GetAllTransactions_When_UserIsFinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");
    record.setStatus(0);

    Page<AccountRecord> page = new PageImpl<>(List.of(record));
    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$.content[0].amount").value(100.00));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should export transactions to excel")
  void should_ExportTransactionsToExcel_When_UserIsFinanceAdmin() throws Exception {
    byte[] excelData = "excel content".getBytes();
    when(transactionService.getAllTransactionsList(any(), any())).thenReturn(Collections.emptyList());
    when(accountService.getAccountNoToNameMap()).thenReturn(Map.of());
    when(excelService.exportExcel(any(), any())).thenReturn(excelData);

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string("Content-Disposition", "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should get global statistics")
  void should_GetGlobalStatistics_When_UserIsFinanceAdmin() throws Exception {
    StatisticsResponse stats = new StatisticsResponse(new BigDecimal("5000.00"), new BigDecimal("2000.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(stats);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(5000.00))
        .andExpect(jsonPath("$.totalExpense").value(2000.00));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should forbid access for regular users")
  void should_ForbidAccess_When_UserIsRegular() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
  }
}
