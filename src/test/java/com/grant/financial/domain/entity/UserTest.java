package com.grant.financial.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UserTest {

  @Test
  void testUserGettersAndSetters() {
    User user = new User();
    user.setUsername("john_doe");
    user.setPassword("securePassword123");
    // Directly setting the roles list for testing purposes (since getRoles() shouldn't be used to add roles)
    java.util.Set<String> roles = new java.util.HashSet<>();
    roles.add("ROLE_USER");
    roles.add("ROLE_FINANCE_ADMIN");
    user.setRoles(roles);

    assertThat(user.getUsername()).isEqualTo("john_doe");
    assertThat(user.getPassword()).isEqualTo("securePassword123");
    assertThat(user.getRoles()).containsExactlyInAnyOrder("ROLE_USER", "ROLE_FINANCE_ADMIN");
  }

  @Test
  void should_ReturnUnmodifiableSet_When_GetRolesIsCalled() {
    User user = new User();
    java.util.Set<String> roles = new java.util.HashSet<>();
    roles.add("ROLE_USER");
    user.setRoles(roles);

    // The requirement states getRoles() should return an unmodifiable set to prevent internal state exposure.
    // This test verifies that UnsupportedOperationException is thrown when attempting to modify it.
    assertThrows(UnsupportedOperationException.class, () -> user.getRoles().add("ROLE_NEW"));
  }
}
