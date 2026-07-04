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
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import(SecurityConfig.class)
class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = {"ORG_ADMIN", "FINANCE_ADMIN"})
  @DisplayName("Should return all accounts for ADMINs")
  void should_ReturnAllAccounts_When_Admin() throws Exception {
    User user = new User();
    user.setUsername("owner");

    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("My Account");
    account.setCurrency("TWD");
    account.setStatus(0);
    account.setUser(user);

    Page<FinancialAccount> page = new PageImpl<>(List.of(account));
    when(accountService.getAllAccounts(any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("owner"));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should deny accounts list for regular USER")
  void should_DenyAllAccounts_When_RegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should return all transactions for FINANCE_ADMIN")
  void should_ReturnAllTransactions_When_FinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setTxId("TX-123");
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");
    record.setDescription("Deposit");

    Page<AccountRecord> page = new PageImpl<>(List.of(record));
    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should deny transactions list for ORG_ADMIN")
  void should_DenyAllTransactions_When_OrgAdmin() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should export transactions for FINANCE_ADMIN")
  void should_ExportTransactions_When_FinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    when(transactionService.getAllTransactionsList(any(), any())).thenReturn(List.of(record));
    when(accountService.getAccountNoToNameMap()).thenReturn(Map.of("ACC-123", "Account Name"));
    when(excelService.exportExcel(any(), any())).thenReturn("excel-data".getBytes());

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should return global statistics for FINANCE_ADMIN")
  void should_ReturnGlobalStatistics_When_FinanceAdmin() throws Exception {
    StatisticsResponse stats = new StatisticsResponse(new BigDecimal("5000.00"), new BigDecimal("-1000.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(stats);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(5000.00))
        .andExpect(jsonPath("$.totalExpense").value(-1000.00));
  }
}
