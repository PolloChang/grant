package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class})
public class AdminAccountControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @Autowired private ObjectMapper objectMapper;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void getGlobalStatistics_ReturnsOk_When_UserIsFinanceAdmin() throws Exception {
    StatisticsResponse response =
        new StatisticsResponse(new BigDecimal("1500.00"), new BigDecimal("500.00"));

    when(transactionService.getStatistics(eq("ACC-123"), any(), any())).thenReturn(response);

    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    "/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123")
                .param("startDate", "2026-05-01T00:00:00")
                .param("endDate", "2026-05-07T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1500.00))
        .andExpect(jsonPath("$.totalExpense").value(500.00));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void getGlobalStatistics_ReturnsForbidden_When_UserIsOrgAdmin() throws Exception {
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    "/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123"))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "USER")
  void getGlobalStatistics_ReturnsForbidden_When_UserIsRegularUser() throws Exception {
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    "/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123"))
        .andExpect(status().isForbidden());
  }

  @Test
  void getGlobalStatistics_ReturnsFound_When_Unauthenticated() throws Exception {
    // Unauthenticated requests should be redirected to login page (302 Found) due to formLogin
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    "/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123"))
        .andExpect(status().isFound());
  }
}
