package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.grant.financial.domain.entity.User;
import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.EnableUserRequest;
import com.grant.financial.dto.UpdateUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.repository.UserRepository;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserManagementServiceTest {

  @Mock private UserRepository userRepository;

  @Mock private PasswordEncoder passwordEncoder;

  @InjectMocks private UserManagementService userManagementService;

  private UUID testUid;
  private User testUser;

  @BeforeEach
  void setUp() {
    testUid = UUID.randomUUID();
    testUser = new User();
    testUser.setUid(testUid);
    testUser.setUsername("testuser");
    testUser.setPassword("encoded_password");
    testUser.getRoles().add("ROLE_USER");
    testUser.setStatus(0);
    testUser.setVersion(1L);
  }

  @Test
  void should_CreateUser_When_ValidRequest() {
    CreateUserRequest request =
        new CreateUserRequest("newuser", "password123", Set.of("ROLE_USER"));
    when(userRepository.existsByUsername("newuser")).thenReturn(false);
    when(passwordEncoder.encode("password123")).thenReturn("encoded_pwd");

    User savedUser = new User();
    savedUser.setUid(UUID.randomUUID());
    savedUser.setUsername("newuser");
    savedUser.setPassword("encoded_pwd");
    savedUser.getRoles().add("ROLE_USER");
    savedUser.setStatus(0);
    savedUser.setVersion(0L);
    when(userRepository.save(any(User.class))).thenReturn(savedUser);

    UserResponse response = userManagementService.createUser(request);

    assertNotNull(response);
    assertEquals("newuser", response.username());
    assertTrue(response.roles().contains("ROLE_USER"));
    assertEquals(0, response.status());
    verify(userRepository, times(1)).save(any(User.class));
  }

  @Test
  void should_ThrowException_When_UsernameExists() {
    CreateUserRequest request =
        new CreateUserRequest("existinguser", "password123", Set.of("ROLE_USER"));
    when(userRepository.existsByUsername("existinguser")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> userManagementService.createUser(request));
    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void should_UpdateUser_When_ValidRequest() {
    UpdateUserRequest request =
        new UpdateUserRequest(testUid.toString(), 1L, Set.of("ROLE_ADMIN"), "newpassword");
    when(userRepository.findByUid(testUid)).thenReturn(Optional.of(testUser));
    when(passwordEncoder.encode("newpassword")).thenReturn("new_encoded_pwd");
    when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

    UserResponse response = userManagementService.updateUser(request);

    assertNotNull(response);
    assertTrue(response.roles().contains("ROLE_ADMIN"));
    assertFalse(response.roles().contains("ROLE_USER")); // Roles should be replaced
    verify(passwordEncoder, times(1)).encode("newpassword");
    verify(userRepository, times(1)).save(testUser);
    assertEquals("new_encoded_pwd", testUser.getPassword());
  }

  @Test
  void should_ThrowOptimisticLockException_When_UpdateWithWrongVersion() {
    UpdateUserRequest request =
        new UpdateUserRequest(
            testUid.toString(), 2L, Set.of("ROLE_ADMIN"), "newpassword"); // Wrong version
    when(userRepository.findByUid(testUid)).thenReturn(Optional.of(testUser));

    assertThrows(
        ObjectOptimisticLockingFailureException.class,
        () -> userManagementService.updateUser(request));
    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void should_DisableUser_When_ValidRequest() {
    DisableUserRequest request = new DisableUserRequest(testUid.toString(), 1L, "Left company");
    when(userRepository.findByUid(testUid)).thenReturn(Optional.of(testUser));

    userManagementService.disableUser(request, "adminuser"); // current user is different

    assertEquals(1, testUser.getStatus());
    assertEquals("Left company", testUser.getDisableReason());
    verify(userRepository, times(1)).save(testUser);
  }

  @Test
  void should_ThrowException_When_DisablingOwnAccount() {
    DisableUserRequest request = new DisableUserRequest(testUid.toString(), 1L, "Left company");
    when(userRepository.findByUid(testUid)).thenReturn(Optional.of(testUser));

    assertThrows(
        IllegalArgumentException.class,
        () -> userManagementService.disableUser(request, "testuser"));
    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void should_EnableUser_When_ValidRequest() {
    testUser.setStatus(1);
    testUser.setDisableReason("Left company");
    EnableUserRequest request = new EnableUserRequest(testUid.toString(), 1L);
    when(userRepository.findByUid(testUid)).thenReturn(Optional.of(testUser));

    userManagementService.enableUser(request);

    assertEquals(0, testUser.getStatus());
    assertNull(testUser.getDisableReason());
    verify(userRepository, times(1)).save(testUser);
  }

  /**
   * 測試 {@link UserManagementService#listUsers(org.springframework.data.domain.Pageable)} 方法。
   * <p>應傳回包含使用者回應 DTO 的分頁結果。</p>
   */
  @Test
  void should_ReturnUsers_When_ListUsers() {
    org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
    org.springframework.data.domain.Page<User> page = new org.springframework.data.domain.PageImpl<>(java.util.List.of(testUser));
    when(userRepository.findAll(pageable)).thenReturn(page);

    org.springframework.data.domain.Page<UserResponse> result = userManagementService.listUsers(pageable);

    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    UserResponse response = result.getContent().get(0);
    assertEquals("testuser", response.username());
    assertTrue(response.roles().contains("ROLE_USER"));
    assertEquals(0, response.status());
    verify(userRepository, times(1)).findAll(pageable);
  }

  /**
   * 測試 {@link UserManagementService#getUserDetail(UUID)} 方法。
   * <p>當使用者存在時，應傳回使用者回應 DTO。</p>
   */
  @Test
  void should_ReturnUserDetail_When_GetUserDetail() {
    when(userRepository.findByUid(testUid)).thenReturn(Optional.of(testUser));

    UserResponse response = userManagementService.getUserDetail(testUid);

    assertNotNull(response);
    assertEquals(testUid.toString(), response.uid());
    assertEquals("testuser", response.username());
    assertTrue(response.roles().contains("ROLE_USER"));
    assertEquals(0, response.status());
    verify(userRepository, times(1)).findByUid(testUid);
  }

  /**
   * 測試 {@link UserManagementService#getUserDetail(UUID)} 方法。
   * <p>當使用者不存在時，應拋出 IllegalArgumentException 例外。</p>
   */
  @Test
  void should_ThrowException_When_UserNotFoundOnGetUserDetail() {
    UUID unknownUid = UUID.randomUUID();
    when(userRepository.findByUid(unknownUid)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> userManagementService.getUserDetail(unknownUid));
    verify(userRepository, times(1)).findByUid(unknownUid);
  }
}
