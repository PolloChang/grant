package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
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
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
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
public class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ListUsers_When_HasOrgAdminRole() throws Exception {
    UserResponse userResponse =
        new UserResponse(
            UUID.randomUUID().toString(),
            "testuser",
            Set.of("ROLE_USER"),
            0,
            null,
            1L,
            "system",
            java.time.LocalDateTime.now(),
            "system",
            java.time.LocalDateTime.now(),
            null,
            null);

    when(userManagementService.listUsers(any(PageRequest.class)))
        .thenReturn(new PageImpl<>(Collections.singletonList(userResponse)));

    Map<String, Integer> body = new HashMap<>();
    body.put("page", 0);
    body.put("size", 10);

    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].username").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void should_ReturnForbidden_When_ListUsersWithUserRole() throws Exception {
    Map<String, Integer> body = new HashMap<>();
    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_CreateUser_When_HasOrgAdminRole() throws Exception {
    CreateUserRequest request =
        new CreateUserRequest("newuser", "password", Set.of("ROLE_USER"));
    UserResponse response =
        new UserResponse(
            UUID.randomUUID().toString(),
            "newuser",
            Set.of("ROLE_USER"),
            0,
            null,
            1L,
            "system",
            java.time.LocalDateTime.now(),
            "system",
            java.time.LocalDateTime.now(),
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
  void should_GetUserDetails_When_HasOrgAdminRole() throws Exception {
    UUID uid = UUID.randomUUID();
    UserResponse response =
        new UserResponse(
            uid.toString(),
            "testuser",
            Set.of("ROLE_USER"),
            0,
            null,
            1L,
            "system",
            java.time.LocalDateTime.now(),
            "system",
            java.time.LocalDateTime.now(),
            null,
            null);

    when(userManagementService.getUserDetail(uid)).thenReturn(response);

    Map<String, String> body = new HashMap<>();
    body.put("uid", uid.toString());

    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_UpdateUser_When_HasOrgAdminRole() throws Exception {
    UUID uid = UUID.randomUUID();
    UpdateUserRequest request = new UpdateUserRequest(uid.toString(), 1L, Set.of("ROLE_ADMIN"), "newpass");
    UserResponse response =
        new UserResponse(
            uid.toString(),
            "testuser",
            Set.of("ROLE_ADMIN"),
            0,
            null,
            2L,
            "system",
            java.time.LocalDateTime.now(),
            "system",
            java.time.LocalDateTime.now(),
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
        .andExpect(jsonPath("$.username").value("testuser"));
  }

  @Test
  @WithMockUser(username = "adminuser", roles = "ORG_ADMIN")
  void should_DisableUser_When_HasOrgAdminRole() throws Exception {
    UUID uid = UUID.randomUUID();
    DisableUserRequest request = new DisableUserRequest(uid.toString(), 1L, "Violation");

    doNothing().when(userManagementService).disableUser(any(DisableUserRequest.class), any());

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_EnableUser_When_HasOrgAdminRole() throws Exception {
    UUID uid = UUID.randomUUID();
    EnableUserRequest request = new EnableUserRequest(uid.toString(), 1L);

    doNothing().when(userManagementService).enableUser(any(EnableUserRequest.class));

    mockMvc
        .perform(
            post("/api/v1/admin/users/enable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());
  }
}
