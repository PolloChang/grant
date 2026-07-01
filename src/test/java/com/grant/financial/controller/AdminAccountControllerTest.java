package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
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
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import(SecurityConfig.class)
public class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAllAccounts_When_HasFinanceAdminRole() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);
    User user = new User();
    user.setUsername("testuser");
    account.setUser(user);

    when(accountService.getAllAccounts(any(Pageable.class)))
        .thenReturn(new PageImpl<>(Collections.singletonList(account)));

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_GetAccountsWithUserRole() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnTransactions_When_HasFinanceAdminRole() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setTxId("TX-123");
    record.setAccountNo("ACC123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");

    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(Collections.singletonList(record)));

    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"))
        .andExpect(jsonPath("$.content[0].amount").value(100.00));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnForbidden_When_GetTransactionsWithOrgAdminRole() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ExportTransactions_When_HasFinanceAdminRole() throws Exception {
    when(transactionService.getAllTransactionsList(any(), any()))
        .thenReturn(Collections.emptyList());
    when(accountService.getAccountNoToNameMap()).thenReturn(Collections.emptyMap());
    when(excelService.exportExcel(any(), any())).thenReturn(new byte[] {1, 2, 3});

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string("Content-Disposition", "attachment; filename=\"transactions_export.xlsx\""));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnForbidden_When_ExportTransactionsWithOrgAdminRole() throws Exception {
    mockMvc.perform(get("/api/v1/admin/export")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnStatistics_When_HasFinanceAdminRole() throws Exception {
    StatisticsResponse response =
        new StatisticsResponse(new BigDecimal("1000.00"), new BigDecimal("500.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(response);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions/statistics")
                .param("startDate", "2026-05-01T00:00:00")
                .param("endDate", "2026-05-07T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.00))
        .andExpect(jsonPath("$.totalExpense").value(500.00));
  }
}
