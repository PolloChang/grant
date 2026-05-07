package com.grant.financial.controller;

import com.grant.financial.service.FinancialAccountService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** 網頁前端控制器。 負責處理系統的畫面路由與導向。 */
@Controller
@RequiredArgsConstructor
public class WebController {

  private final FinancialAccountService accountService;

  /**
   * 登入頁面路由。
   *
   * @return 登入頁面視圖名稱
   */
  @GetMapping("/login")
  public String login() {
    return "login";
  }

  /**
   * 首頁 (Dashboard) 路由。 若使用者尚未建立任何帳戶，將被導向至新手引導頁面。
   *
   * @param principal 當前登入的使用者資訊
   * @return 首頁視圖名稱或重導向至新手引導頁
   */
  @GetMapping("/")
  public String dashboard(Principal principal) {
    if (principal != null && !accountService.hasAccounts(principal.getName())) {
      return "redirect:/onboarding";
    }
    return "dashboard";
  }

  /**
   * 新手引導頁面路由。 若使用者已建立帳戶，將被重導向至首頁。
   *
   * @param principal 當前登入的使用者資訊
   * @return 新手引導頁面視圖名稱或重導向至首頁
   */
  @GetMapping("/onboarding")
  public String onboarding(Principal principal) {
    if (principal != null && accountService.hasAccounts(principal.getName())) {
      return "redirect:/";
    }
    return "onboarding";
  }

  /**
   * 使用者管理後台頁面路由，僅限 ROLE_ORG_ADMIN 存取。
   *
   * @param model Spring MVC 的 Model，用於傳遞可用角色列表至前端
   * @return 使用者管理頁面視圖名稱
   */
  @GetMapping("/admin/users")
  @PreAuthorize("hasRole('ORG_ADMIN')")
  public String userManagementPage(Model model) {
    model.addAttribute(
        "availableRoles", List.of("ROLE_USER", "ROLE_FINANCE_ADMIN", "ROLE_ORG_ADMIN"));
    return "admin/users";
  }

  /**
   * 帳戶管理後台頁面路由，限 ROLE_FINANCE_ADMIN 或 ROLE_ORG_ADMIN 存取。
   *
   * @return 帳戶管理頁面視圖名稱
   */
  @GetMapping("/admin/accounts")
  @PreAuthorize("hasAnyRole('FINANCE_ADMIN', 'ORG_ADMIN')")
  public String adminAccountPage() {
    return "admin/accounts";
  }
}
