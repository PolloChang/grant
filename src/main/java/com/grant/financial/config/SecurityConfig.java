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

/**
 * 提供 SecurityConfig 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

  /**
   * 執行 filterChain 操作。
   *
   * @param http 相關的 http 參數
   * @return 傳回執行結果 (SecurityFilterChain)
   * @throws Exception 如果在執行過程中發生 Exception 例外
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
   * 執行 passwordEncoder 操作。
   *
   * @return 傳回執行結果 (PasswordEncoder)
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * 執行 authenticationManager 操作。
   *
   * @param userDetailsService 相關的 userDetailsService 參數
   * @param passwordEncoder 相關的 passwordEncoder 參數
   * @return 傳回執行結果 (AuthenticationManager)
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
