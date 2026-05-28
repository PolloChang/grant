package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.grant.financial.service.FinancialAccountService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.context.annotation.Import;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.config.CustomUserDetailsService;

@WebMvcTest(WebController.class)
@Import(SecurityConfig.class)
public class WebControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @Test
  @WithMockUser
  void login_ReturnsLoginPage() throws Exception {
    mockMvc
        .perform(get("/login"))
        .andExpect(status().isOk())
        .andExpect(view().name("login"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void dashboard_WithAccounts_ReturnsDashboard() throws Exception {
    when(accountService.hasAccounts(eq("testuser"))).thenReturn(true);

    mockMvc
        .perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(view().name("dashboard"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void dashboard_WithoutAccounts_RedirectsToOnboarding() throws Exception {
    when(accountService.hasAccounts(eq("testuser"))).thenReturn(false);

    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/onboarding"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void onboarding_WithAccounts_RedirectsToDashboard() throws Exception {
    when(accountService.hasAccounts(eq("testuser"))).thenReturn(true);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void onboarding_WithoutAccounts_ReturnsOnboarding() throws Exception {
    when(accountService.hasAccounts(eq("testuser"))).thenReturn(false);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().isOk())
        .andExpect(view().name("onboarding"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void userManagementPage_ReturnsAdminUsers() throws Exception {
    mockMvc
        .perform(get("/admin/users"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/users"))
        .andExpect(model().attribute("availableRoles", List.of("ROLE_USER", "ROLE_FINANCE_ADMIN", "ROLE_ORG_ADMIN")));
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void adminAccountPage_ReturnsAdminAccounts() throws Exception {
    mockMvc
        .perform(get("/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/accounts"));
  }
}
