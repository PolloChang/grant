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
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class})
public class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;
  @MockitoBean private TransactionService transactionService;
  @MockitoBean private ExcelProcessingService excelService;
  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  private FinancialAccount account;
  private AccountRecord record;

  @BeforeEach
  void setUp() {
    User user = new User();
    user.setUsername("testuser");

    account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC123");
    account.setAccountName("Test Account");
    account.setCurrency("USD");
    account.setStatus(0);
    account.setUser(user);

    record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setTxId("TX-123");
    record.setAccountNo("ACC123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");
    record.setDescription("Deposit");
    record.setStatus(0);
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_GetAllAccounts_When_UserIsOrgAdmin() throws Exception {
    when(accountService.getAllAccounts(any(Pageable.class)))
        .thenReturn(new PageImpl<>(Collections.singletonList(account)));

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_GetAllTransactions_When_UserIsFinanceAdmin() throws Exception {
    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(Collections.singletonList(record)));

    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"))
        .andExpect(jsonPath("$.content[0].amount").value(100.00));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_DenyTransactions_When_UserIsRegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ExportTransactions_When_UserIsFinanceAdmin() throws Exception {
    when(transactionService.getAllTransactionsList(any(), any()))
        .thenReturn(Collections.singletonList(record));
    Map<String, String> namesMap = Map.of("ACC123", "Test Account");
    when(accountService.getAccountNoToNameMap()).thenReturn(namesMap);
    byte[] excelContent = "dummy_excel_content".getBytes();
    when(excelService.exportExcel(any(), any())).thenReturn(excelContent);

    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(content().bytes(excelContent));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_GetGlobalStatistics_When_UserIsFinanceAdmin() throws Exception {
    StatisticsResponse stats = new StatisticsResponse(new BigDecimal("100.00"), new BigDecimal("0.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(stats);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(100.00))
        .andExpect(jsonPath("$.totalExpense").value(0.00));
  }
}
