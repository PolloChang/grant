package com.grant.financial.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserTest {

  @Test
  void testUserGettersAndSetters() {
    User user = new User();
    user.setUsername("john_doe");
    user.setPassword("securePassword123");
    user.getRoles().add("ROLE_USER");
    user.getRoles().add("ROLE_FINANCE_ADMIN");

    assertThat(user.getUsername()).isEqualTo("john_doe");
    assertThat(user.getPassword()).isEqualTo("securePassword123");
    assertThat(user.getRoles()).containsExactlyInAnyOrder("ROLE_USER", "ROLE_FINANCE_ADMIN");
  }
}
