package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
public class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private FinancialAccountService accountService;
  @MockitoBean private TransactionService transactionService;
  @MockitoBean private ExcelProcessingService excelService;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_GetAllAccounts_ReturnsOk() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("Test Admin Account");
    account.setCurrency("USD");
    account.setStatus(0);
    User user = new User();
    user.setUsername("testuser");
    account.setUser(user);

    Page<FinancialAccount> page = new PageImpl<>(List.of(account));
    when(accountService.getAllAccounts(any())).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_GetAllTransactions_ReturnsOk() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setTxId("TX-123");
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");

    Page<AccountRecord> page = new PageImpl<>(List.of(record));
    when(transactionService.getAllTransactions(eq("ACC-123"), any(), any())).thenReturn(page);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions")
                .param("accountNo", "ACC-123")
                .param("minAmount", "50.00")
                .param("page", "0")
                .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"))
        .andExpect(jsonPath("$.content[0].amount").value(100.00));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ExportTransactions_ReturnsOk() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setTxId("TX-123");

    when(transactionService.getAllTransactionsList(eq("ACC-123"), any()))
        .thenReturn(List.of(record));
    when(accountService.getAccountNoToNameMap()).thenReturn(Map.of("ACC-123", "Test Account"));
    when(excelService.exportExcel(any(), any())).thenReturn("excel-data".getBytes());

    mockMvc
        .perform(
            get("/api/v1/admin/export").param("accountNo", "ACC-123").param("minAmount", "50.00"))
        .andExpect(status().isOk())
        .andExpect(
            header()
                .string(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(
            content()
                .contentType(
                    MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")))
        .andExpect(content().bytes("excel-data".getBytes()));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_GetGlobalStatistics_ReturnsOk() throws Exception {
    StatisticsResponse stats =
        new StatisticsResponse(new BigDecimal("5000.00"), new BigDecimal("1000.00"));

    when(transactionService.getStatistics(eq("ACC-123"), any(), any())).thenReturn(stats);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123")
                .param("startDate", "2026-05-01T00:00:00")
                .param("endDate", "2026-05-31T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(5000.00))
        .andExpect(jsonPath("$.totalExpense").value(1000.00));
  }
}
