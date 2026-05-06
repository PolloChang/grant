package com.grant.financial.controller;

import com.grant.financial.service.FinancialAccountService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 提供 WebController 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Controller
@RequiredArgsConstructor
public class WebController {

  private final FinancialAccountService accountService;

  /**
   * 執行 login 操作。
   *
   * @return 傳回執行結果 (String)
   */
  @GetMapping("/login")
  public String login() {
    return "login";
  }

  /**
   * 執行 dashboard 操作。
   *
   * @param principal 相關的 principal 參數
   * @return 傳回執行結果 (String)
   */
  @GetMapping("/")
  public String dashboard(Principal principal) {
    if (principal != null && !accountService.hasAccounts(principal.getName())) {
      return "redirect:/onboarding";
    }
    return "dashboard";
  }

  /**
   * 執行 onboarding 操作。
   *
   * @param principal 相關的 principal 參數
   * @return 傳回執行結果 (String)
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
   * 執行 adminAccountPage 操作。
   *
   * @return 傳回執行結果 (String)
   */
  @GetMapping("/admin/accounts")
  @PreAuthorize("hasAnyRole('FINANCE_ADMIN', 'ORG_ADMIN')")
  public String adminAccountPage() {
    return "admin/accounts";
  }
}
