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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserManagementController.class)
@Import(SecurityConfig.class)
class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;
  @MockitoBean private CustomUserDetailsService customUserDetailsService;
  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should list users with pagination")
  void should_ListUsers_When_OrgAdmin() throws Exception {
    UserResponse response =
        new UserResponse(
            UUID.randomUUID().toString(),
            "user1",
            Set.of("ROLE_USER"),
            0,
            null,
            1L,
            null,
            null,
            null,
            null,
            null,
            null);
    when(userManagementService.listUsers(any(PageRequest.class)))
        .thenReturn(new PageImpl<>(List.of(response)));

    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("page", 0, "size", 10))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].username").value("user1"));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should deny list users for non-ORG_ADMIN")
  void should_DenyListUsers_When_NotOrgAdmin() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("page", 0, "size", 10))))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should create user")
  void should_CreateUser_When_OrgAdmin() throws Exception {
    CreateUserRequest request = new CreateUserRequest("newuser", "password", Set.of("ROLE_USER"));
    UserResponse response =
        new UserResponse(
            UUID.randomUUID().toString(),
            "newuser",
            Set.of("ROLE_USER"),
            0,
            null,
            1L,
            null,
            null,
            null,
            null,
            null,
            null);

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
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should get user detail")
  void should_GetUserDetail_When_OrgAdmin() throws Exception {
    UUID uid = UUID.randomUUID();
    UserResponse response =
        new UserResponse(
            uid.toString(),
            "userdetail",
            Set.of("ROLE_USER"),
            0,
            null,
            1L,
            null,
            null,
            null,
            null,
            null,
            null);

    when(userManagementService.getUserDetail(uid)).thenReturn(response);

    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("uid", uid.toString()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("userdetail"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should update user")
  void should_UpdateUser_When_OrgAdmin() throws Exception {
    UUID uid = UUID.randomUUID();
    UpdateUserRequest request =
        new UpdateUserRequest(uid.toString(), 1L, Set.of("ROLE_FINANCE_ADMIN"), "newpass");
    UserResponse response =
        new UserResponse(
            uid.toString(),
            "updateduser",
            Set.of("ROLE_FINANCE_ADMIN"),
            0,
            null,
            2L,
            null,
            null,
            null,
            null,
            null,
            null);

    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/v1/admin/users/update")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("updateduser"));
  }

  @Test
  @WithMockUser(username = "adminuser", roles = "ORG_ADMIN")
  @DisplayName("Should disable user")
  void should_DisableUser_When_OrgAdmin() throws Exception {
    UUID uid = UUID.randomUUID();
    DisableUserRequest request = new DisableUserRequest(uid.toString(), 1L, "Left company");

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());

    verify(userManagementService).disableUser(any(DisableUserRequest.class), eq("adminuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should enable user")
  void should_EnableUser_When_OrgAdmin() throws Exception {
    UUID uid = UUID.randomUUID();
    EnableUserRequest request = new EnableUserRequest(uid.toString(), 1L);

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
