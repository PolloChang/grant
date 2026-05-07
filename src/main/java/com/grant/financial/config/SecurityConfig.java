package com.grant.financial.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** 系統安全設定類別，配置 Spring Security。 */
@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

  /**
   * 設定安全過濾鏈，定義不同路徑的存取權限規則與登入/登出行為。
   *
   * @param http HttpSecurity 實例
   * @return SecurityFilterChain 實例
   * @throws Exception 設定過程中發生的異常
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(
            auth ->
                auth.requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**")
                    .permitAll()
                    .requestMatchers("/admin/**")
                    .hasAnyRole("FINANCE_ADMIN", "ORG_ADMIN")
                    .requestMatchers("/api/v1/admin/transactions", "/api/v1/admin/export")
                    .hasRole("FINANCE_ADMIN")
                    .requestMatchers("/api/v1/admin/**")
                    .hasAnyRole("FINANCE_ADMIN", "ORG_ADMIN")
                    .requestMatchers("/api/v1/transactions/**")
                    .hasRole("USER")
                    .anyRequest()
                    .authenticated())
        .formLogin(
            form ->
                form.loginPage("/login")
                    .loginProcessingUrl("/login")
                    .defaultSuccessUrl("/", true)
                    .permitAll())
        .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login").permitAll());

    return http.build();
  }

  /**
   * 提供密碼加密器，採用 BCrypt 加密演算法。
   *
   * @return PasswordEncoder 實例
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * 提供身份驗證管理器，結合自訂的使用者詳情服務與密碼加密器。
   *
   * @param userDetailsService 自訂的 UserDetailsService 實例
   * @param passwordEncoder 密碼加密器實例
   * @return AuthenticationManager 實例
   */
  @Bean
  public AuthenticationManager authenticationManager(
      CustomUserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
    DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
    authenticationProvider.setUserDetailsService(userDetailsService);
    authenticationProvider.setPasswordEncoder(passwordEncoder);
    return new ProviderManager(authenticationProvider);
  }
}
