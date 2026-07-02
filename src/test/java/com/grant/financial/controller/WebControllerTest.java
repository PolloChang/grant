package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.FinancialAccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WebController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class WebControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @DisplayName("GET /login - 允許所有人存取登入頁面")
  void should_ReturnLoginPage_When_AccessingLogin() throws Exception {
    mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
  }

  @Test
  @DisplayName("GET / - 已有帳戶應顯示 dashboard")
  @WithMockUser(username = "testUser")
  void should_ReturnDashboard_When_UserHasAccounts() throws Exception {
    when(accountService.hasAccounts("testUser")).thenReturn(true);

    mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("dashboard"));
  }

  @Test
  @DisplayName("GET / - 沒有帳戶應重導向至 onboarding")
  @WithMockUser(username = "testUser")
  void should_RedirectToOnboarding_When_UserHasNoAccounts() throws Exception {
    when(accountService.hasAccounts("testUser")).thenReturn(false);

    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/onboarding"));
  }

  @Test
  @DisplayName("GET /onboarding - 已有帳戶應重導向至 dashboard")
  @WithMockUser(username = "testUser")
  void should_RedirectToDashboard_When_UserHasAccountsInOnboarding() throws Exception {
    when(accountService.hasAccounts("testUser")).thenReturn(true);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/"));
  }

  @Test
  @DisplayName("GET /onboarding - 沒有帳戶應顯示 onboarding")
  @WithMockUser(username = "testUser")
  void should_ReturnOnboarding_When_UserHasNoAccounts() throws Exception {
    when(accountService.hasAccounts("testUser")).thenReturn(false);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().isOk())
        .andExpect(view().name("onboarding"));
  }

  @Test
  @DisplayName("GET /admin/users - ORG_ADMIN 允許存取使用者管理頁面")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnUserManagementPage_When_UserIsOrgAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/users"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/users"))
        .andExpect(model().attributeExists("availableRoles"));
  }

  @Test
  @DisplayName("GET /admin/users - 非 ORG_ADMIN 拒絕存取")
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_DenyUserManagementPage_When_UserIsNotOrgAdmin() throws Exception {
    mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("GET /admin/accounts - FINANCE_ADMIN 允許存取管理員帳戶頁面")
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAdminAccountPage_When_UserIsFinanceAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/accounts"));
  }

  @Test
  @DisplayName("GET /admin/accounts - ORG_ADMIN 允許存取管理員帳戶頁面")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnAdminAccountPage_When_UserIsOrgAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/accounts"));
  }

  @Test
  @DisplayName("GET /admin/accounts - 一般使用者拒絕存取管理員帳戶頁面")
  @WithMockUser(roles = "USER")
  void should_DenyAdminAccountPage_When_UserIsRegularUser() throws Exception {
    mockMvc.perform(get("/admin/accounts")).andExpect(status().isForbidden());
  }
}
