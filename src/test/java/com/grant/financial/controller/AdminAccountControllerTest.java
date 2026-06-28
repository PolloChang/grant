package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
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
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should return all accounts for ORG_ADMIN")
  void should_ReturnAllAccounts_When_OrgAdmin() throws Exception {
    User user = new User();
    user.setUsername("someuser");
    FinancialAccount account = new FinancialAccount();
    UUID uid = UUID.randomUUID();
    account.setUid(uid);
    account.setAccountNo("ACC-111");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);
    account.setUser(user);

    when(accountService.getAllAccounts(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(account)));

    mockMvc
        .perform(get("/api/v1/admin/accounts").param("page", "0").param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].uid").value(uid.toString()))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("someuser"));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should forbid access to all accounts for USER")
  void should_ForbidAllAccounts_When_User() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should return all transactions for FINANCE_ADMIN")
  void should_ReturnAllTransactions_When_FinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    UUID uid = UUID.randomUUID();
    record.setUid(uid);
    record.setTxId("TX-123");
    record.setAccountNo("ACC-111");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");

    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(record)));

    mockMvc
        .perform(get("/api/v1/admin/transactions").param("page", "0").param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].uid").value(uid.toString()))
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should forbid transactions for ORG_ADMIN (only FINANCE_ADMIN allowed)")
  void should_ForbidTransactions_When_OrgAdmin() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should export transactions to excel for FINANCE_ADMIN")
  void should_ExportTransactions_When_FinanceAdmin() throws Exception {
    AccountRecord record = new AccountRecord();
    when(transactionService.getAllTransactionsList(any(), any())).thenReturn(List.of(record));
    when(accountService.getAccountNoToNameMap()).thenReturn(Map.of("ACC-111", "Test Account"));
    when(excelService.exportExcel(any(), any())).thenReturn("excel-data".getBytes());

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(
            header()
                .string(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(
            content()
                .contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .andExpect(content().bytes("excel-data".getBytes()));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should return statistics for FINANCE_ADMIN")
  void should_ReturnStatistics_When_FinanceAdmin() throws Exception {
    StatisticsResponse response =
        new StatisticsResponse(new BigDecimal("1000.00"), new BigDecimal("500.00"));
    when(transactionService.getStatistics(eq("ACC-111"), any(), any())).thenReturn(response);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics").param("accountNo", "ACC-111"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.00))
        .andExpect(jsonPath("$.totalExpense").value(500.00));
  }
}
