package com.grant.financial.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.grant.financial.config.SecurityConfig;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.service.FinancialAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WebController.class)
@Import({SecurityConfig.class})
public class WebControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private FinancialAccountService accountService;
  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @Test
  void should_ReturnLoginView_When_LoginEndpointIsCalled() throws Exception {
    mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_RedirectToOnboarding_When_UserHasNoAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(false);

    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/onboarding"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnDashboard_When_UserHasAccounts() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(true);

    mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("dashboard"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_RedirectToDashboard_When_UserHasAccountsOnOnboarding() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(true);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/"));
  }

  @Test
  @WithMockUser(username = "testuser")
  void should_ReturnOnboarding_When_UserHasNoAccountsOnOnboarding() throws Exception {
    when(accountService.hasAccounts("testuser")).thenReturn(false);

    mockMvc
        .perform(get("/onboarding"))
        .andExpect(status().isOk())
        .andExpect(view().name("onboarding"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnAdminUsersView_When_UserIsOrgAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/users"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/users"))
        .andExpect(model().attributeExists("availableRoles"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_DenyAdminUsersView_When_UserIsNotOrgAdmin() throws Exception {
    mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "FINANCE_ADMIN")
  void should_ReturnAdminAccountsView_When_UserIsFinanceAdmin() throws Exception {
    mockMvc
        .perform(get("/admin/accounts"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/accounts"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_DenyAdminAccountsView_When_UserIsNeitherAdmin() throws Exception {
    mockMvc.perform(get("/admin/accounts")).andExpect(status().isForbidden());
  }
}
