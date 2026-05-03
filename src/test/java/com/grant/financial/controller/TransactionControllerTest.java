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
public class TransactionControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private TransactionService transactionService;

  @org.springframework.test.context.bean.override.mockito.MockitoBean
  private com.grant.financial.service.ExcelProcessingService excelProcessingService;

  @Test
  @WithMockUser
  void should_ReturnOk_When_ValidUpdateRequest() throws Exception {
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
  @WithMockUser
  void should_ReturnBadRequest_When_UpdateValidationFails() throws Exception {
    UUID uid = UUID.randomUUID();
    // Invalid amount (negative)
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("-10.00"), "USD", "Updated description", 1L);

    mockMvc
        .perform(
            put("/api/v1/transactions/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser
  void should_ReturnConflict_When_UpdateOptimisticLockFails() throws Exception {
    UUID uid = UUID.randomUUID();
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated description", 1L);

    when(transactionService.updateTransaction(eq(uid), any(AtomicUpdateRequest.class)))
        .thenThrow(new ObjectOptimisticLockingFailureException(AccountRecord.class, 1L));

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
  void should_Return401_When_UnauthorizedAccessToUpdateTransaction() throws Exception {
    UUID uid = UUID.randomUUID();
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated", 1L);

    mockMvc
        .perform(
            put("/api/v1/transactions/" + uid)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }
}
