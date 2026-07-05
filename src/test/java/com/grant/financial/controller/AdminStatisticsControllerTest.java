package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.config.SecurityConfig;
import com.grant.financial.dto.StatisticsResponse;
import com.grant.financial.service.FinancialAccountService;
import com.grant.financial.service.TransactionService;
import com.grant.financial.service.ExcelProcessingService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.grant.financial.repository.UserRepository;
import com.grant.financial.config.CustomUserDetailsService;

@WebMvcTest(AdminAccountController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
public class AdminStatisticsControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private TransactionService transactionService;

  @MockitoBean private ExcelProcessingService excelProcessingService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_AllowFinanceAdminToGetGlobalStatistics() throws Exception {
    StatisticsResponse mockResponse =
        new StatisticsResponse(new BigDecimal("1000.00"), new BigDecimal("500.00"));

    when(transactionService.getStatistics(any(), any(), any())).thenReturn(mockResponse);

    mockMvc
        .perform(get("/api/v1/admin/transactions/statistics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.00))
        .andExpect(jsonPath("$.totalExpense").value(500.00));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_DenyOrgAdminToGetGlobalStatistics() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions/statistics")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_DenyRegularUserToGetGlobalStatistics() throws Exception {
    mockMvc.perform(get("/api/v1/admin/transactions/statistics")).andExpect(status().isForbidden());
  }
}
