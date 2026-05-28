package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
  @WithMockUser(roles = "ORG_ADMIN")
  void getAllAccounts_ReturnsOk() throws Exception {
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("ACC-123");
    account.setAccountName("My Wallet");
    account.setCurrency("TWD");
    account.setStatus(0);

    Page<FinancialAccount> page = new PageImpl<>(List.of(account));

    when(accountService.getAllAccounts(any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("ACC-123"))
        .andExpect(jsonPath("$.content[0].accountName").value("My Wallet"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void getAllTransactions_ReturnsOk() throws Exception {
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("100.00"));
    record.setCurrency("USD");
    record.setDescription("Deposit");
    record.setStatus(0);

    Page<AccountRecord> page = new PageImpl<>(List.of(record));

    when(transactionService.getAllTransactions(eq("ACC-123"), eq(new BigDecimal("50.00")), any(Pageable.class)))
        .thenReturn(page);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions")
                .param("accountNo", "ACC-123")
                .param("minAmount", "50.00"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].amount").value(100.00))
        .andExpect(jsonPath("$.content[0].description").value("Deposit"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void exportTransactions_ReturnsOk() throws Exception {
    AccountRecord record = new AccountRecord();
    List<AccountRecord> records = List.of(record);
    Map<String, String> accountNames = Map.of("ACC-123", "Wallet");
    byte[] excelContent = "dummy_excel_content".getBytes();

    when(transactionService.getAllTransactionsList(eq("ACC-123"), eq(new BigDecimal("50.00"))))
        .thenReturn(records);
    when(accountService.getAccountNoToNameMap()).thenReturn(accountNames);
    when(excelService.exportExcel(records, accountNames)).thenReturn(excelContent);

    mockMvc
        .perform(
            get("/api/v1/admin/export")
                .param("accountNo", "ACC-123")
                .param("minAmount", "50.00"))
        .andExpect(status().isOk())
        .andExpect(
            header().string("Content-Disposition", "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .bytes(excelContent));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void getGlobalStatistics_ReturnsOk() throws Exception {
    StatisticsResponse response = new StatisticsResponse(new BigDecimal("200.00"), new BigDecimal("50.00"));

    when(transactionService.getStatistics(eq("ACC-123"), any(LocalDateTime.class), any(LocalDateTime.class)))
        .thenReturn(response);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123")
                .param("startDate", "2026-05-01T00:00:00")
                .param("endDate", "2026-05-31T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(200.00))
        .andExpect(jsonPath("$.totalExpense").value(50.00));
  }
}
