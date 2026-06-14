package com.grant.financial.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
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
public class StatisticsControllerIT {

  @Autowired private MockMvc mockMvc;
  @Autowired private AccountRecordRepository accountRecordRepository;
  @Autowired private TransactionTemplate transactionTemplate;

  @BeforeEach
  void setUp() {
    transactionTemplate.executeWithoutResult(status -> accountRecordRepository.deleteAll());
  }

  @AfterEach
  void tearDown() {
    transactionTemplate.executeWithoutResult(status -> accountRecordRepository.deleteAll());
  }

  private void seedData() {
    transactionTemplate.executeWithoutResult(
        status -> {
          LocalDateTime now = LocalDateTime.now();

          // Income today
          AccountRecord r1 = new AccountRecord();
          r1.setUid(UUID.randomUUID());
          r1.setAccountNo("ACC-STAT-123");
          r1.setAmount(new BigDecimal("1000.00"));
          r1.setCurrency("USD");
          r1.setDescription("Income");
          r1.setStatus(0);
          r1.setTransactionDate(now);
          accountRecordRepository.save(r1);

          // Expense today
          AccountRecord r2 = new AccountRecord();
          r2.setUid(UUID.randomUUID());
          r2.setAccountNo("ACC-STAT-123");
          r2.setAmount(new BigDecimal("-200.00"));
          r2.setCurrency("USD");
          r2.setDescription("Expense");
          r2.setStatus(0);
          r2.setTransactionDate(now);
          accountRecordRepository.save(r2);

          // Income last month
          AccountRecord r3 = new AccountRecord();
          r3.setUid(UUID.randomUUID());
          r3.setAccountNo("ACC-STAT-123");
          r3.setAmount(new BigDecimal("500.00"));
          r3.setCurrency("USD");
          r3.setDescription("Old Income");
          r3.setStatus(0);
          r3.setTransactionDate(now.minusMonths(1));
          accountRecordRepository.save(r3);
        });
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnProperTotals_When_WeeklyFilterApplied() throws Exception {
    seedData();

    LocalDateTime now = LocalDateTime.now();
    String start = now.minusDays(7).toString();
    String end = now.plusDays(1).toString();

    mockMvc
        .perform(
            get("/api/v1/accounts/ACC-STAT-123/statistics")
                .param("startDate", start)
                .param("endDate", end))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1000.00))
        .andExpect(jsonPath("$.totalExpense").value(200.00));
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnProperTotals_When_MonthlyFilterApplied() throws Exception {
    seedData();

    LocalDateTime now = LocalDateTime.now();
    String start = now.minusDays(45).toString();
    String end = now.plusDays(1).toString();

    mockMvc
        .perform(
            get("/api/v1/accounts/ACC-STAT-123/statistics")
                .param("startDate", start)
                .param("endDate", end))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1500.00))
        .andExpect(jsonPath("$.totalExpense").value(200.00));
  }

  @org.junit.jupiter.api.Test
  @org.springframework.security.test.context.support.WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnProperTotals_When_YearlyFilterApplied() throws Exception {
    seedData();

    LocalDateTime now = LocalDateTime.now();
    String start = now.minusDays(365).toString();
    String end = now.plusDays(1).toString();

    mockMvc
        .perform(
            get("/api/v1/accounts/ACC-STAT-123/statistics")
                .param("startDate", start)
                .param("endDate", end))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalIncome").value(1500.00))
        .andExpect(jsonPath("$.totalExpense").value(200.00));
  }
}
