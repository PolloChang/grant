package com.grant.financial.controller;

import com.grant.financial.service.FinancialAccountService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** 類別說明。 */
@Controller
@RequiredArgsConstructor
public class WebController {

  private final FinancialAccountService accountService;

  /**
   * 方法說明。
   *
   * @return 傳回 String
   */
  @GetMapping("/login")
  public String login() {
    return "login";
  }

  /**
   * 方法說明。
   *
   * @param principal 參數 principal
   * @return 傳回 String
   */
  @GetMapping("/")
  public String dashboard(Principal principal) {
    if (principal != null && !accountService.hasAccounts(principal.getName())) {
      return "redirect:/onboarding";
    }
    return "dashboard";
  }

  /**
   * 方法說明。
   *
   * @param principal 參數 principal
   * @return 傳回 String
   */
  @GetMapping("/onboarding")
  public String onboarding(Principal principal) {
    if (principal != null && accountService.hasAccounts(principal.getName())) {
      return "redirect:/";
    }
    return "onboarding";
  }

  /** 使用者管理後台頁面，限 ROLE_ORG_ADMIN 存取。 */
  @GetMapping("/admin/users")
  @PreAuthorize("hasRole('ORG_ADMIN')")
  public String userManagementPage(Model model) {
    model.addAttribute(
        "availableRoles", List.of("ROLE_USER", "ROLE_FINANCE_ADMIN", "ROLE_ORG_ADMIN"));
    return "admin/users";
  }

  /**
   * 方法說明。
   *
   * @return 傳回 String
   */
  @GetMapping("/admin/accounts")
  @PreAuthorize("hasAnyRole('FINANCE_ADMIN', 'ORG_ADMIN')")
  public String adminAccountPage() {
    return "admin/accounts";
  }
}
