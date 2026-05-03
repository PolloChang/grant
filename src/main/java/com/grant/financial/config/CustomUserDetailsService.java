package com.grant.financial.config;

import com.grant.financial.domain.entity.User;
import com.grant.financial.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自訂 Spring Security 使用者詳情載入服務。
 *
 * <p>支援多角色設計：從 {@code user_roles} 關聯表載入該使用者所有角色， 並轉換為 {@link SimpleGrantedAuthority} 集合，交由 Spring
 * Security 進行授權判斷。
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(
                () -> new UsernameNotFoundException("User not found with username: " + username));

    var authorities = user.getRoles().stream().map(SimpleGrantedAuthority::new).toList();

    return new org.springframework.security.core.userdetails.User(
        user.getUsername(), user.getPassword(), authorities);
  }
}
