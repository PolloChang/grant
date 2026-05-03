package com.grant.financial.controller;

import com.grant.financial.service.FinancialAccountService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class WebController {

  private final FinancialAccountService accountService;

  @GetMapping("/login")
  public String login() {
    return "login";
  }

  @GetMapping("/")
  public String dashboard(Principal principal) {
    if (principal != null && !accountService.hasAccounts(principal.getName())) {
      return "redirect:/onboarding";
    }
    return "dashboard";
  }

  @GetMapping("/onboarding")
  public String onboarding(Principal principal) {
    if (principal != null && accountService.hasAccounts(principal.getName())) {
      return "redirect:/";
    }
    return "onboarding";
  }
}
