package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
  @DisplayName("Should return login view")
  void should_ReturnLoginView() throws Exception {
    mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
  }

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should redirect to onboarding if user has no accounts")
  void should_RedirectToOnboarding_When_UserHasNoAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(false);

    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/onboarding"));
  }

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should return dashboard view if user has accounts")
  void should_ReturnDashboardView_When_UserHasAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(true);

    mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("dashboard"));
  }

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should return onboarding view if user has no accounts")
  void should_ReturnOnboardingView_When_UserHasNoAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(false);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().isOk())
        .andExpect(view().name("onboarding"));
  }

  @Test
  @WithMockUser(username = "testuser")
  @DisplayName("Should redirect to dashboard if user has accounts and goes to onboarding")
  void should_RedirectToDashboard_When_UserHasAccountsAndVisitsOnboarding() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(true);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should return admin users view")
  void should_ReturnAdminUsersView_When_UserIsOrgAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/users"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/users"));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  @DisplayName("Should return admin accounts view")
  void should_ReturnAdminAccountsView_When_UserIsFinanceAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/accounts"));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should forbid access to admin users view for regular user")
  void should_ForbidAdminUsersView_When_UserIsRegular() throws Exception {
    mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should forbid access to admin accounts view for regular user")
  void should_ForbidAdminAccountsView_When_UserIsRegular() throws Exception {
    mockMvc.perform(get("/admin/accounts")).andExpect(status().isForbidden());
  }
}
