package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
@ActiveProfiles("test")
class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @Test
  @WithMockUser(username = "admin", roles = "FINANCE_ADMIN")
  void should_ReturnAllAccounts_When_UserIsFinanceAdmin() throws Exception {
    User user = new User();
    user.setUsername("testuser");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC123");
    account.setAccountName("Savings");
    account.setCurrency("USD");
    account.setStatus(0);
    account.setUser(user);

    Page<FinancialAccount> page = new PageImpl<>(List.of(account));
    when(accountService.getAllAccounts(any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("testuser"));
  }

  @Test
  @WithMockUser(username = "admin", roles = "FINANCE_ADMIN")
  void should_ReturnTransactions_When_UserIsFinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setAccountNo("ACC123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");
    record.setStatus(0);

    Page<AccountRecord> page = new PageImpl<>(List.of(record));
    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC123"))
        .andExpect(jsonPath("$.content[0].amount").value(100.00));
  }

  @Test
  @WithMockUser(username = "admin", roles = "FINANCE_ADMIN")
  void should_ExportExcel_When_UserIsFinanceAdmin() throws Exception {
    byte[] excelContent = "test excel content".getBytes();
    when(transactionService.getAllTransactionsList(any(), any())).thenReturn(List.of());
    when(accountService.getAccountNoToNameMap()).thenReturn(Map.of());
    when(excelService.exportExcel(any(), any())).thenReturn(excelContent);

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
  }

  @Test
  @WithMockUser(username = "admin", roles = "FINANCE_ADMIN")
  void should_ReturnStatistics_When_UserIsFinanceAdmin() throws Exception {
    StatisticsResponse stats = new StatisticsResponse(new BigDecimal("500.00"), new BigDecimal("100.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(stats);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(500.00))
        .andExpect(jsonPath("$.totalExpense").value(100.00));
  }

  @Test
  @WithMockUser(username = "user", roles = "USER")
  void should_DenyAccess_When_UserIsRegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
    mockMvc.perform(get("/api/v1/admin/export")).andExpect(status().isForbidden());
    mockMvc.perform(get("/api/v1/admin/transactions/statistics")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_DenyTransactionsAccess_When_UserIsOrgAdmin() throws Exception {
    // ORG_ADMIN can access /accounts but not /transactions
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }
}
