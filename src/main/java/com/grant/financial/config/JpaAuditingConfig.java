package com.grant.financial.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/** JPA 稽核設定類別，負責提供當前操作的使用者資訊給 `@CreatedBy` 及 `@LastModifiedBy` 等標註使用。 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

  /**
   * 提供當前操作使用者的 AuditorAware。 會嘗試從 Spring Security Context 取得，若無認證資訊則回傳系統預設值。
   *
   * @return AuditorAware 實作，包含當前操作者的名稱
   */
  @Bean
  public AuditorAware<String> auditorProvider() {
    return () -> {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
      if (authentication == null
          || !authentication.isAuthenticated()
          || authentication.getPrincipal().equals("anonymousUser")) {
        return Optional.of("SYSTEM"); // 預設系統操作
      }

      Object principal = authentication.getPrincipal();
      if (principal instanceof UserDetails) {
        return Optional.of(((UserDetails) principal).getUsername());
      } else {
        return Optional.of(principal.toString());
      }
    };
  }
}
