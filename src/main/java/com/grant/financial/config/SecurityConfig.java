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

/** 類別說明。 */
@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

  /**
   * 方法說明。
   *
   * @param http 參數 http
   * @return 傳回 SecurityFilterChain
   * @throws Exception 例外 Exception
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
   * 方法說明。
   *
   * @return 傳回 PasswordEncoder
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * 方法說明。
   *
   * @param userDetailsService 參數 userDetailsService
   * @param passwordEncoder 參數 passwordEncoder
   * @return 傳回 AuthenticationManager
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
