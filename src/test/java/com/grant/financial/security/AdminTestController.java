package com.grant.financial.security;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * A dummy controller used only for integration testing of RBAC rules.
 * This ensures that paths under /api/v1/admin/** are correctly protected.
 */
@RestController
@RequestMapping("/api/v1/admin")
public class AdminTestController {

  @GetMapping("/status")
  public ResponseEntity<String> getAdminStatus() {
    return ResponseEntity.ok("Admin access granted");
  }
}
