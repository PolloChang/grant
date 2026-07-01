package com.grant.financial.controller;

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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WebController.class)
@Import(SecurityConfig.class)
public class WebControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @MockitoBean private UserRepository userRepository;

  @Test
  void should_ReturnLoginView_When_GetLogin() throws Exception {
    mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnDashboardView_When_GetDashboardWithAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(true);
    mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("dashboard"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_RedirectToOnboarding_When_GetDashboardWithoutAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(false);
    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/onboarding"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnOnboardingView_When_GetOnboardingWithoutAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(false);
    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().isOk())
        .andExpect(view().name("onboarding"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_RedirectToDashboard_When_GetOnboardingWithAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(true);
    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnUserManagementView_When_HasOrgAdminRole() throws Exception {
    mockMvc
        .perform(get("/admin/users"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/users"))
        .andExpect(model().attributeExists("availableRoles"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_GetUserManagementWithUserRole() throws Exception {
    mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAdminAccountsView_When_HasFinanceAdminRole() throws Exception {
    mockMvc
        .perform(get("/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/accounts"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_GetAdminAccountsWithUserRole() throws Exception {
    mockMvc.perform(get("/admin/accounts")).andExpect(status().isForbidden());
  }
}
