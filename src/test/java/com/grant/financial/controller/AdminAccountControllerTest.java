package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import(com.grant.financial.config.SecurityConfig.class)
class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;
  @MockitoBean private TransactionService transactionService;
  @MockitoBean private ExcelProcessingService excelService;
  @MockitoBean private com.grant.financial.config.CustomUserDetailsService customUserDetailsService;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAllAccounts_When_UserIsFinanceAdmin() throws Exception {
    User user = new User();
    user.setUsername("testuser");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);
    account.setUser(user);

    Page<FinancialAccount> page = new PageImpl<>(Collections.singletonList(account));
    when(accountService.getAllAccounts(any())).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_UserIsRegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAllTransactions_When_UserIsFinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setTxId("TX-123");
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");
    record.setStatus(0);

    Page<AccountRecord> page = new PageImpl<>(Collections.singletonList(record));
    when(transactionService.getAllTransactions(any(), any(), any())).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"))
        .andExpect(jsonPath("$.content[0].amount").value(100.00));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnForbidden_When_UserIsOrgAdminTryingToGetTransactions() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ExportTransactionsSuccessfully_When_UserIsFinanceAdmin() throws Exception {
    byte[] excelData = "excel-data".getBytes();
    when(transactionService.getAllTransactionsList(any(), any())).thenReturn(Collections.emptyList());
    when(accountService.getAccountNoToNameMap()).thenReturn(Collections.emptyMap());
    when(excelService.exportExcel(any(), any())).thenReturn(excelData);

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string("Content-Disposition", "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(content().bytes(excelData));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_ExportingAsRegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/export")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnStatistics_When_UserIsFinanceAdmin() throws Exception {
    StatisticsResponse stats = new StatisticsResponse(new BigDecimal("500.00"), new BigDecimal("200.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(stats);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions/statistics")
                .param("startDate", "2026-05-01T00:00:00")
                .param("endDate", "2026-05-31T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(500.00))
        .andExpect(jsonPath("$.totalExpense").value(200.00));
  }
}
