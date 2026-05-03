package com.grant.financial.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.repository.AccountRecordRepository;
import com.grant.financial.repository.FinancialAccountRepository;
import com.grant.financial.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AdminAccountIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin", roles = {"ORG_ADMIN"})
    public void testOrgAdminCanAccessAdminAccounts() throws Exception {
        mockMvc.perform(get("/api/v1/admin/accounts"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "finance", roles = {"FINANCE_ADMIN"})
    public void testFinanceAdminCanAccessAdminAccounts() throws Exception {
        mockMvc.perform(get("/api/v1/admin/accounts"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    public void testRegularUserCannotAccessAdminAccounts() throws Exception {
        mockMvc.perform(get("/api/v1/admin/accounts"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ORG_ADMIN"})
    public void testAdminPageLoad() throws Exception {
        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ORG_ADMIN"})
    public void testTransactionFiltering() throws Exception {
        mockMvc.perform(get("/api/v1/admin/transactions")
                .param("accountNo", "ACC-123")
                .param("minAmount", "100.00"))
                .andExpect(status().isOk());
    }
}
