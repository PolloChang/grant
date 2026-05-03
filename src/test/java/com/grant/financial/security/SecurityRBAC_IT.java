package com.grant.financial.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grant.financial.domain.entity.User;
import com.grant.financial.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class SecurityRBAC_IT {

  @Autowired private MockMvc mockMvc;
  @Autowired private UserRepository userRepository;
  @Autowired private PasswordEncoder passwordEncoder;

  @BeforeEach
  void setUp() {
    // Ensure we have a test user for formLogin tests
    if (userRepository.findByUsername("testadmin").isEmpty()) {
      User user = new User();
      user.setUsername("testadmin");
      user.setPassword(passwordEncoder.encode("testpassword"));
      user.getRoles().add("ROLE_ORG_ADMIN");
      user.setStatus(0);
      userRepository.save(user);
    }
  }

  @Test
  @DisplayName("Should allow public access to login page and static resources")
  void should_AllowPublicAccess_To_PublicPaths() throws Exception {
    mockMvc.perform(get("/login")).andExpect(status().isOk());
    mockMvc.perform(get("/css/style.css")).andExpect(status().isOk());
  }

  @Test
  @DisplayName("Should redirect unauthenticated users to login for protected paths")
  void should_RedirectToLogin_When_Unauthenticated() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrlPattern("**/login"));

    mockMvc
        .perform(get("/api/v1/transactions/test-account/balance"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrlPattern("**/login"));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should allow ROLE_USER to access transaction endpoints")
  void should_AllowUserRole_To_AccessTransactionEndpoints() throws Exception {
    mockMvc.perform(get("/api/v1/transactions/export")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should allow ROLE_FINANCE_ADMIN to access general account endpoints")
  void should_AllowFinanceAdmin_To_AccessAccountEndpoints() throws Exception {
    mockMvc.perform(get("/api/v1/accounts/test-account/balance")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should deny ROLE_USER from accessing admin endpoints")
  void should_DenyUserRole_From_AdminEndpoints() throws Exception {
    mockMvc.perform(get("/api/v1/admin/status")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should allow ROLE_FINANCE_ADMIN to access admin endpoints")
  void should_AllowFinanceAdminRole_To_AccessAdminEndpoints() throws Exception {
    mockMvc.perform(get("/api/v1/admin/status")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should allow ROLE_ORG_ADMIN to access admin endpoints")
  void should_AllowOrgAdminRole_To_AccessAdminEndpoints() throws Exception {
    mockMvc.perform(get("/api/v1/admin/status")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName(
      "Should deny ROLE_FINANCE_ADMIN from accessing transaction endpoints (Role isolation)")
  void should_DenyFinanceAdminRole_From_TransactionEndpoints() throws Exception {
    mockMvc
        .perform(get("/api/v1/transactions/test-account/balance"))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Should successfully authenticate with valid credentials via form login")
  void should_Authenticate_When_ValidCredentials() throws Exception {
    mockMvc
        .perform(formLogin().user("testadmin").password("testpassword"))
        .andExpect(authenticated().withUsername("testadmin"))
        .andExpect(redirectedUrl("/"));
  }

  @Test
  @DisplayName("Should fail authentication with invalid credentials")
  void should_NotAuthenticate_When_InvalidCredentials() throws Exception {
    mockMvc
        .perform(formLogin().user("testadmin").password("wrongpassword"))
        .andExpect(unauthenticated())
        .andExpect(redirectedUrl("/login?error"));
  }
}
