package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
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
import com.grant.financial.service.UserManagementService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserManagementController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
@ActiveProfiles("test")
class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  private UserResponse createUserResponse(String username) {
      return new UserResponse(
          UUID.randomUUID().toString(),
          username,
          Set.of("ROLE_USER"),
          0,
          null,
          0L,
          "admin",
          null,
          "admin",
          null,
          "tx-123",
          "batch-123"
      );
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_ListUsers_When_UserIsOrgAdmin() throws Exception {
    UserResponse user = createUserResponse("testuser");
    Page<UserResponse> page = new PageImpl<>(List.of(user));
    when(userManagementService.listUsers(any(PageRequest.class))).thenReturn(page);

    Map<String, Integer> request = Map.of("page", 0, "size", 10);

    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].username").value("testuser"));
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_CreateUser_When_RequestIsValid() throws Exception {
    CreateUserRequest request = new CreateUserRequest("newuser", "password123", Set.of("ROLE_USER"));
    UserResponse response = createUserResponse("newuser");

    when(userManagementService.createUser(any(CreateUserRequest.class))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/v1/admin/users/create")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("newuser"));
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_GetUserDetail_When_UserIsOrgAdmin() throws Exception {
    UUID uid = UUID.randomUUID();
    UserResponse response = createUserResponse("testuser");

    when(userManagementService.getUserDetail(uid)).thenReturn(response);

    Map<String, String> request = Map.of("uid", uid.toString());

    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("testuser"));
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_UpdateUser_When_RequestIsValid() throws Exception {
    String uid = UUID.randomUUID().toString();
    UpdateUserRequest request = new UpdateUserRequest(uid, 0L, Set.of("ROLE_USER"), "newpass");

    UserResponse response = new UserResponse(
          uid,
          "testuser",
          Set.of("ROLE_USER"),
          0,
          null,
          1L,
          "admin",
          null,
          "admin",
          null,
          "tx-123",
          "batch-123"
      );

    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/v1/admin/users/update")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.version").value(1));
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_DisableUser_When_RequestIsValid() throws Exception {
    String uid = UUID.randomUUID().toString();
    DisableUserRequest request = new DisableUserRequest(uid, 0L, "Left company");

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(username = "org_admin", roles = "ORG_ADMIN")
  void should_EnableUser_When_RequestIsValid() throws Exception {
    String uid = UUID.randomUUID().toString();
    EnableUserRequest request = new EnableUserRequest(uid, 0L);

    mockMvc
        .perform(
            post("/api/v1/admin/users/enable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(username = "finance_admin", roles = "FINANCE_ADMIN")
  void should_DenyAccess_When_UserIsFinanceAdmin() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("page", 0, "size", 10))))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "user", roles = "USER")
  void should_DenyAccess_When_UserIsRegularUser() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("page", 0, "size", 10))))
        .andExpect(status().isForbidden());
  }
}
