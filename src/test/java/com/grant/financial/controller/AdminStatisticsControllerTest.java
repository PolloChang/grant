package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.ExcelProcessingService;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
@ActiveProfiles("test")
public class AdminStatisticsControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private ExcelProcessingService excelService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnStatistics_When_UserIsFinanceAdmin() throws Exception {
    StatisticsResponse response =
        new StatisticsResponse(new BigDecimal("5000.00"), new BigDecimal("2000.00"));
    when(transactionService.getStatistics(any(), any(), any())).thenReturn(response);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(5000.00))
        .andExpect(jsonPath("$.totalExpense").value(2000.00));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_DenyStatisticsAccess_When_UserIsOrgAdmin() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions/statistics")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_DenyStatisticsAccess_When_UserIsRegularUser() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions/statistics")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ApplyFilters_When_RetrievingStatistics() throws Exception {
    StatisticsResponse response =
        new StatisticsResponse(new BigDecimal("1000.00"), new BigDecimal("500.00"));
    when(transactionService.getStatistics(eq("ACC-123"), any(), any())).thenReturn(response);

    mockMvc
        .perform(
            get("/api/v1/admin/transactions/statistics")
                .param("accountNo", "ACC-123")
                .param("startDate", "2026-01-01T00:00:00")
                .param("endDate", "2026-12-31T23:59:59"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.00));
  }
}
