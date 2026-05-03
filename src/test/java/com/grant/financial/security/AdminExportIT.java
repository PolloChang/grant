package com.grant.financial.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminExportIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRecordRepository accountRecordRepository;

    @BeforeEach
    void setUp() {
        accountRecordRepository.deleteAll();
        
        // Create some test data
        AccountRecord r1 = new AccountRecord();
        r1.setAccountNo("ACC001");
        r1.setAmount(new BigDecimal("1000.00"));
        r1.setCurrency("TWD");
        r1.setDescription("Test Income");
        r1.setTransactionDate(LocalDateTime.now());
        r1.setStatus(0);
        accountRecordRepository.save(r1);

        AccountRecord r2 = new AccountRecord();
        r2.setAccountNo("ACC002");
        r2.setAmount(new BigDecimal("-500.00"));
        r2.setCurrency("TWD");
        r2.setDescription("Test Expense");
        r2.setTransactionDate(LocalDateTime.now());
        r2.setStatus(0);
        accountRecordRepository.save(r2);
    }

    @Test
    @WithMockUser(username = "finance", roles = {"FINANCE_ADMIN"})
    void should_AllowExport_When_UserIsFinanceAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admin/export"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions_export.xlsx\""))
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ORG_ADMIN"})
    void should_DenyExport_When_UserIsOrgAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admin/export"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void should_DenyExport_When_UserIsRegularUser() throws Exception {
        mockMvc.perform(get("/api/v1/admin/export"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "finance", roles = {"FINANCE_ADMIN"})
    void should_ApplyFilters_When_Exporting() throws Exception {
        // Filter by accountNo
        mockMvc.perform(get("/api/v1/admin/export").param("accountNo", "ACC001"))
                .andExpect(status().isOk());
        
        // Filter by minAmount
        mockMvc.perform(get("/api/v1/admin/export").param("minAmount", "800"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ORG_ADMIN"})
    void should_DenyTransactionsList_When_UserIsOrgAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admin/transactions"))
                .andExpect(status().isForbidden());
    }
}
