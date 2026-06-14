package com.grant.financial.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.repository.AccountRecordRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class TransactionControllerIT {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private AccountRecordRepository accountRecordRepository;
  @Autowired private TransactionTemplate transactionTemplate;

  @BeforeEach
  void setUp() {
    transactionTemplate.executeWithoutResult(
        status -> {
          accountRecordRepository.deleteAll();
        });
  }

  @AfterEach
  void tearDown() {
    transactionTemplate.executeWithoutResult(
        status -> {
          accountRecordRepository.deleteAll();
        });
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_DepositSuccessfully_When_ValidRequest() throws Exception {
    com.grant.financial.dto.DepositRequest request =
        new com.grant.financial.dto.DepositRequest(
            new java.math.BigDecimal("500.00"), "USD", "Deposit IT");

    mockMvc
        .perform(
            post("/api/v1/transactions/ACC-IT-123/deposit")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.amount").value(500.00))
        .andExpect(jsonPath("$.accountNo").value("ACC-IT-123"));
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_WithdrawSuccessfully_When_ValidRequest() throws Exception {
    // Pre-fund the account
    transactionTemplate.executeWithoutResult(
        status -> {
          com.grant.financial.domain.entity.AccountRecord record =
              new com.grant.financial.domain.entity.AccountRecord();
          record.setUid(java.util.UUID.randomUUID());
          record.setAccountNo("ACC-IT-123");
          record.setAmount(new java.math.BigDecimal("1000.00"));
          record.setCurrency("USD");
          record.setDescription("Initial Deposit");
          record.setStatus(0);
          accountRecordRepository.save(record);
        });

    com.grant.financial.dto.WithdrawRequest request =
        new com.grant.financial.dto.WithdrawRequest(
            new java.math.BigDecimal("200.00"), "USD", "Withdraw IT");

    mockMvc
        .perform(
            post("/api/v1/transactions/ACC-IT-123/withdraw")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.amount").value(-200.00));
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnBadRequest_When_WithdrawInsufficientFunds() throws Exception {
    com.grant.financial.dto.WithdrawRequest request =
        new com.grant.financial.dto.WithdrawRequest(
            new java.math.BigDecimal("2000.00"), "USD", "Withdraw Insufficient IT");

    mockMvc
        .perform(
            post("/api/v1/transactions/ACC-IT-123/withdraw")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Insufficient Funds"));
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnBadRequest_When_WithdrawNegativeAmount() throws Exception {
    String json =
        "{\"amount\": -100.00, \"currency\": \"USD\", \"description\": \"Negative Withdraw\"}";

    mockMvc
        .perform(
            post("/api/v1/transactions/ACC-IT-123/withdraw")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest());
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_TransferSuccessfully_When_ValidRequest() throws Exception {
    // Pre-fund the source account
    transactionTemplate.executeWithoutResult(
        status -> {
          com.grant.financial.domain.entity.AccountRecord record =
              new com.grant.financial.domain.entity.AccountRecord();
          record.setUid(java.util.UUID.randomUUID());
          record.setAccountNo("ACC-SRC-123");
          record.setAmount(new java.math.BigDecimal("1000.00"));
          record.setCurrency("USD");
          record.setDescription("Initial Deposit");
          record.setStatus(0);
          accountRecordRepository.save(record);
        });

    com.grant.financial.dto.TransferRequest request =
        new com.grant.financial.dto.TransferRequest(
            "ACC-DST-456", new java.math.BigDecimal("300.00"), "USD", "Transfer IT");

    mockMvc
        .perform(
            post("/api/v1/transactions/ACC-SRC-123/transfer")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk());
    // Since TransactionService returns a txId string, we can assert it's present.
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_UserLacksPrivileges() throws Exception {
    com.grant.financial.dto.DepositRequest request =
        new com.grant.financial.dto.DepositRequest(
            new java.math.BigDecimal("500.00"), "USD", "Deposit");

    mockMvc
        .perform(
            post("/api/v1/transactions/ACC-IT-123/deposit")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());
  }
}
