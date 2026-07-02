package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @DisplayName("GET /api/v1/admin/accounts - ORG_ADMIN 可存取帳戶列表")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnAllAccounts_When_UserIsOrgAdmin() throws Exception {
    // Arrange
    FinancialAccount account = new FinancialAccount();
    account.setUid(UUID.randomUUID());
    account.setAccountNo("111");
    account.setAccountName("Org Account");
    User user = new User();
    user.setUsername("owner");
    account.setUser(user);

    Page<FinancialAccount> page = new PageImpl<>(List.of(account));
    when(accountService.getAllAccounts(any(Pageable.class))).thenReturn(page);

    // Act & Assert
    mockMvc
        .perform(get("/api/v1/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].accountNo").value("111"))
        .andExpect(jsonPath("$.content[0].ownerUsername").value("owner"));
  }

  @Test
  @DisplayName("GET /api/v1/admin/accounts - FINANCE_ADMIN 可存取帳戶列表")
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAllAccounts_When_UserIsFinanceAdmin() throws Exception {
    // Arrange
    when(accountService.getAllAccounts(any(Pageable.class))).thenReturn(Page.empty());

    // Act & Assert
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isOk());
  }

  @Test
  @DisplayName("GET /api/v1/admin/accounts - USER 拒絕存取")
  @WithMockUser(roles = "USER")
  void should_DenyAccessToAccounts_When_UserIsRegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/accounts")).andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("GET /api/v1/admin/transactions - FINANCE_ADMIN 可存取交易列表")
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAllTransactions_When_UserIsFinanceAdmin() throws Exception {
    // Arrange
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setTxId("TX-123");
    record.setAccountNo("111");

    Page<AccountRecord> page = new PageImpl<>(List.of(record));
    when(transactionService.getAllTransactions(any(), any(), any(Pageable.class))).thenReturn(page);

    // Act & Assert
    mockMvc
        .perform(get("/api/v1/admin/transactions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].txId").value("TX-123"));
  }

  @Test
  @DisplayName("GET /api/v1/admin/transactions - ORG_ADMIN 拒絕存取交易列表 (Role isolation)")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_DenyTransactions_When_UserIsOrgAdmin() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions")).andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("GET /api/v1/admin/export - FINANCE_ADMIN 可匯出 Excel")
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ExportTransactions_When_UserIsFinanceAdmin() throws Exception {
    // Arrange
    byte[] mockExcel = "excel content".getBytes();
    when(transactionService.getAllTransactionsList(any(), any())).thenReturn(List.of());
    when(accountService.getAccountNoToNameMap()).thenReturn(Map.of());
    when(excelService.exportExcel(any(), any())).thenReturn(mockExcel);

    // Act & Assert
    mockMvc
        .perform(get("/api/v1/admin/export"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions_export.xlsx\""))
        .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .andExpect(content().bytes(mockExcel));
  }

  @Test
  @DisplayName("GET /api/v1/admin/transactions/statistics - FINANCE_ADMIN 可取得統計資料")
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnStatistics_When_UserIsFinanceAdmin() throws Exception {
    // Arrange
    StatisticsResponse stats = new StatisticsResponse(
        new BigDecimal("1000.00"), new BigDecimal("500.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(stats);

    // Act & Assert
    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.0))
        .andExpect(jsonPath("$.totalExpense").value(500.0));
  }
}
