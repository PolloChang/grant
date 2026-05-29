package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.dto.AtomicUpdateRequest;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TransactionController.class)
@org.springframework.context.annotation.Import({com.grant.financial.config.SecurityConfig.class})
public class TransactionControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private com.grant.financial.service.ExcelProcessingService excelProcessingService;

  @MockitoBean private com.grant.financial.config.CustomUserDetailsService customUserDetailsService;
  @MockitoBean private com.grant.financial.service.FinancialAccountService accountService;

  @Test
  @WithMockUser(roles = "USER")
  void updateTransaction_ValidRequest_ReturnsOk() throws Exception {
    // Arrange
    UUID uid = UUID.randomUUID();
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated description", 1L);

    AccountRecord record = new AccountRecord();
    record.setUid(uid);
    record.setAmount(new BigDecimal("150.00"));
    record.setCurrency("USD");
    record.setDescription("Updated description");
    record.setStatus(0);

    when(transactionService.updateTransaction(eq(uid), any(AtomicUpdateRequest.class)))
        .thenReturn(record);

    // Act & Assert
    mockMvc
        .perform(
            put("/api/v1/transactions/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.amount").value(150.00))
        .andExpect(jsonPath("$.description").value("Updated description"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void updateTransaction_ValidationFailure_ReturnsBadRequest() throws Exception {
    // Arrange
    UUID uid = UUID.randomUUID();
    // Invalid amount (negative)
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("-10.00"), "USD", "Updated description", 1L);

    // Act & Assert
    mockMvc
        .perform(
            put("/api/v1/transactions/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(roles = "USER")
  void updateTransaction_OptimisticLocking_ReturnsConflict() throws Exception {
    // Arrange
    UUID uid = UUID.randomUUID();
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated description", 1L);

    when(transactionService.updateTransaction(eq(uid), any(AtomicUpdateRequest.class)))
        .thenThrow(new ObjectOptimisticLockingFailureException(AccountRecord.class, 1L));

    // Act & Assert
    mockMvc
        .perform(
            put("/api/v1/transactions/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error").value("Concurrent Update Detected"));
  }

  @Test
  void should_ReturnUnauthorized_When_NotAuthenticated() throws Exception {
    UUID uid = UUID.randomUUID();
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated", 1L);

    // Act & Assert
    mockMvc
        .perform(
            put("/api/v1/transactions/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnBalance_When_Authorized() throws Exception {
    // Arrange
    when(transactionService.getBalance("ACC-123")).thenReturn(new BigDecimal("1000.00"));

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                "/api/v1/accounts/ACC-123/balance"))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string("1000.00"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_DepositSuccessfully_When_Authorized() throws Exception {
    // Arrange
    com.grant.financial.dto.DepositRequest request =
        new com.grant.financial.dto.DepositRequest(new BigDecimal("500.00"), "USD", "Deposit");
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("500.00"));
    record.setCurrency("USD");
    record.setDescription("Deposit");
    record.setStatus(0);

    when(transactionService.deposit("ACC-123", new BigDecimal("500.00"), "USD", "Deposit"))
        .thenReturn(record);

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/ACC-123/deposit")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.amount").value(500.00));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_WithdrawSuccessfully_When_Authorized() throws Exception {
    // Arrange
    com.grant.financial.dto.WithdrawRequest request =
        new com.grant.financial.dto.WithdrawRequest(new BigDecimal("200.00"), "USD", "Withdrawal");
    AccountRecord record = new AccountRecord();
    record.setUid(UUID.randomUUID());
    record.setAccountNo("ACC-123");
    record.setAmount(new BigDecimal("-200.00"));
    record.setCurrency("USD");
    record.setDescription("Withdrawal");
    record.setStatus(0);

    when(transactionService.withdraw("ACC-123", new BigDecimal("200.00"), "USD", "Withdrawal"))
        .thenReturn(record);

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/ACC-123/withdraw")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.amount").value(-200.00));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_TransferSuccessfully_When_Authorized() throws Exception {
    // Arrange
    com.grant.financial.dto.TransferRequest request =
        new com.grant.financial.dto.TransferRequest(
            "ACC-456", new BigDecimal("300.00"), "USD", "Transfer");

    when(transactionService.transfer("ACC-123", "ACC-456", new BigDecimal("300.00"), "USD"))
        .thenReturn("TX-123");

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/ACC-123/transfer")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string("TX-123"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReverseTransaction_When_Authorized() throws Exception {
    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                    "/api/v1/transactions/tx/TX-123")
                .with(csrf()))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ImportExcel_When_Authorized() throws Exception {
    // Arrange
    org.springframework.mock.web.MockMultipartFile file =
        new org.springframework.mock.web.MockMultipartFile(
            "file",
            "test.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "data".getBytes());
    when(excelProcessingService.parseExcel(any(), any(), any()))
        .thenReturn(java.util.Collections.emptyList());

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(
                    "/api/v1/transactions/import")
                .file(file)
                .with(csrf()))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_CommitBatch_When_Authorized() throws Exception {
    // Arrange
    com.grant.financial.dto.BatchCommitRequest request =
        new com.grant.financial.dto.BatchCommitRequest("BATCH-123");
    when(transactionService.commitBatch("BATCH-123")).thenReturn(5);

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/import/BATCH-123/commit")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string("Committed 5 records."));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnBadRequest_When_CommitBatchIdMismatch() throws Exception {
    // Arrange
    com.grant.financial.dto.BatchCommitRequest request =
        new com.grant.financial.dto.BatchCommitRequest("BATCH-456");

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/import/BATCH-123/commit")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_RollbackBatch_When_Authorized() throws Exception {
    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                    "/api/v1/transactions/import/BATCH-123")
                .with(csrf()))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ExportExcel_When_Authorized() throws Exception {
    // Arrange
    org.springframework.data.domain.Page<AccountRecord> page =
        new org.springframework.data.domain.PageImpl<>(java.util.Collections.emptyList());
    when(transactionService.getTransactionsByAccount(eq("ACC-123"), any())).thenReturn(page);
    when(accountService.getAccountNoToNameMap()).thenReturn(java.util.Collections.emptyMap());
    when(excelProcessingService.exportExcel(any(), any())).thenReturn("excel-data".getBytes());

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    "/api/v1/transactions/export")
                .param("accountNo", "ACC-123"))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                .string("Content-Disposition", "attachment; filename=export.xlsx"))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .bytes("excel-data".getBytes()));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnStatistics_When_Authorized() throws Exception {
    // Arrange
    com.grant.financial.dto.StatisticsResponse response =
        new com.grant.financial.dto.StatisticsResponse(
            new BigDecimal("1000.00"), new BigDecimal("500.00"));

    when(transactionService.getStatistics(eq("ACC-123"), any(), any())).thenReturn(response);

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    "/api/v1/accounts/ACC-123/statistics")
                .param("startDate", "2026-05-01T00:00:00")
                .param("endDate", "2026-05-07T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.00))
        .andExpect(jsonPath("$.totalExpense").value(500.00));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnBadRequest_When_WithdrawInsufficientFunds() throws Exception {
    // Arrange
    com.grant.financial.dto.WithdrawRequest request =
        new com.grant.financial.dto.WithdrawRequest(new BigDecimal("2000.00"), "USD", "Withdrawal");

    when(transactionService.withdraw(any(), any(), any(), any()))
        .thenThrow(
            new com.grant.financial.exception.InsufficientFundsException("Insufficient funds"));

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/ACC-123/withdraw")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Insufficient Funds"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnBadRequest_When_WithdrawNegativeAmount() throws Exception {
    // Arrange
    // We send a negative amount in the JSON, which should fail @Positive validation
    String json = "{\"amount\": -100.00, \"currency\": \"USD\", \"description\": \"Withdraw\"}";

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/ACC-123/withdraw")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_DenyAccess_When_RoleIsFinanceAdmin() throws Exception {
    // Arrange
    com.grant.financial.dto.DepositRequest request =
        new com.grant.financial.dto.DepositRequest(new BigDecimal("500.00"), "USD", "Deposit");

    // Act & Assert
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                    "/api/v1/transactions/ACC-123/deposit")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());
  }
}
