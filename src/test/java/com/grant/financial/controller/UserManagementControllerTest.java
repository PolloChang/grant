package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.EnableUserRequest;
import com.grant.financial.dto.UpdateUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.repository.UserRepository;
import com.grant.financial.service.UserManagementService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserManagementController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @DisplayName("POST /api/v1/admin/users/list - ORG_ADMIN 可存取使用者列表")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ListUsers_When_UserIsOrgAdmin() throws Exception {
    // Arrange
    UserResponse response = new UserResponse(
        UUID.randomUUID().toString(), "testUser", Set.of("ROLE_USER"), 1, null, 0L, null, null, null, null, null, null);
    Page<UserResponse> page = new PageImpl<>(List.of(response));
    when(userManagementService.listUsers(any(Pageable.class))).thenReturn(page);

    Map<String, Integer> requestBody = Map.of("page", 0, "size", 10);

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].username").value("testUser"));
  }

  @Test
  @DisplayName("POST /api/v1/admin/users/list - USER 拒絕存取")
  @WithMockUser(roles = "USER")
  void should_DenyListUsers_When_UserIsRegularUser() throws Exception {
    Map<String, Integer> requestBody = Map.of("page", 0, "size", 10);
    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("POST /api/v1/admin/users/create - ORG_ADMIN 可建立使用者")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_CreateUser_When_RequestIsValid() throws Exception {
    // Arrange
    CreateUserRequest request = new CreateUserRequest("newUser", "password", Set.of("ROLE_USER"));
    UserResponse response = new UserResponse(
        UUID.randomUUID().toString(), "newUser", Set.of("ROLE_USER"), 1, null, 0L, null, null, null, null, null, null);

    when(userManagementService.createUser(any(CreateUserRequest.class))).thenReturn(response);

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/admin/users/create")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("newUser"));
  }

  @Test
  @DisplayName("POST /api/v1/admin/users/details - ORG_ADMIN 可查詢使用者詳情")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ReturnUserDetails_When_ValidUidProvided() throws Exception {
    // Arrange
    UUID userUid = UUID.randomUUID();
    UserResponse response = new UserResponse(
        userUid.toString(), "targetUser", Set.of("ROLE_USER"), 1, null, 0L, null, null, null, null, null, null);
    when(userManagementService.getUserDetail(eq(userUid))).thenReturn(response);

    Map<String, String> requestBody = Map.of("uid", userUid.toString());

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("targetUser"));
  }

  @Test
  @DisplayName("POST /api/v1/admin/users/update - ORG_ADMIN 可更新使用者")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_UpdateUser_When_RequestIsValid() throws Exception {
    // Arrange
    UUID userUid = UUID.randomUUID();
    UpdateUserRequest request = new UpdateUserRequest(userUid.toString(), 0L, Set.of("ROLE_FINANCE_ADMIN"), "newPassword");
    UserResponse response = new UserResponse(
        userUid.toString(), "targetUser", Set.of("ROLE_FINANCE_ADMIN"), 1, null, 0L, null, null, null, null, null, null);

    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(response);

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/admin/users/update")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.roles[0]").value("ROLE_FINANCE_ADMIN"));
  }

  @Test
  @DisplayName("POST /api/v1/admin/users/disable - ORG_ADMIN 可停用使用者")
  @WithMockUser(roles = "ORG_ADMIN", username = "adminUser")
  void should_DisableUser_When_RequestIsValid() throws Exception {
    // Arrange
    UUID userUid = UUID.randomUUID();
    DisableUserRequest request = new DisableUserRequest(userUid.toString(), 0L, "Violation");

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());

    verify(userManagementService).disableUser(any(DisableUserRequest.class), eq("adminUser"));
  }

  @Test
  @DisplayName("POST /api/v1/admin/users/enable - ORG_ADMIN 可啟用使用者")
  @WithMockUser(roles = "ORG_ADMIN")
  void should_EnableUser_When_RequestIsValid() throws Exception {
    // Arrange
    UUID userUid = UUID.randomUUID();
    EnableUserRequest request = new EnableUserRequest(userUid.toString(), 0L);

    // Act & Assert
    mockMvc
        .perform(
            post("/api/v1/admin/users/enable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());

    verify(userManagementService).enableUser(any(EnableUserRequest.class));
  }
}
