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
import java.time.LocalDateTime;
import java.util.Collections;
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
@Import(SecurityConfig.class)
class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;

  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @MockitoBean private UserRepository userRepository;

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should return user list for ORG_ADMIN")
  void should_ReturnUserList_When_OrgAdmin() throws Exception {
    UserResponse userResp = new UserResponse(
        UUID.randomUUID().toString(),
        "testuser",
        Set.of("ROLE_USER"),
        0,
        null,
        0L,
        "admin",
        LocalDateTime.now(),
        "admin",
        LocalDateTime.now(),
        "tx-123",
        "batch-1"
    );
    Page<UserResponse> page = new PageImpl<>(List.of(userResp));
    when(userManagementService.listUsers(any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(
            post("/api/v1/admin/users/list")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("page", 0, "size", 10))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].username").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "USER")
  @DisplayName("Should deny user list for regular USER")
  void should_DenyUserList_When_RegularUser() throws Exception {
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
  @DisplayName("Should create user when valid request")
  void should_CreateUser_When_ValidRequest() throws Exception {
    CreateUserRequest req = new CreateUserRequest("newuser", "password123", Set.of("ROLE_USER"));
    UserResponse resp = new UserResponse(
        UUID.randomUUID().toString(),
        "newuser",
        Set.of("ROLE_USER"),
        0,
        null,
        0L,
        null, null, null, null, null, null
    );
    when(userManagementService.createUser(any(CreateUserRequest.class))).thenReturn(resp);

    mockMvc
        .perform(
            post("/api/v1/admin/users/create")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("newuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should return user details")
  void should_ReturnUserDetails_When_ValidRequest() throws Exception {
    UUID uid = UUID.randomUUID();
    UserResponse resp = new UserResponse(
        uid.toString(),
        "detailuser",
        Set.of("ROLE_USER"),
        0,
        null,
        0L,
        null, null, null, null, null, null
    );
    when(userManagementService.getUserDetail(eq(uid))).thenReturn(resp);

    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("uid", uid.toString()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("detailuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should update user")
  void should_UpdateUser_When_ValidRequest() throws Exception {
    UpdateUserRequest req = new UpdateUserRequest(UUID.randomUUID().toString(), 1L, Set.of("ROLE_ADMIN"), "newpass");
    UserResponse resp = new UserResponse(
        req.uid(),
        "updateduser",
        Set.of("ROLE_ADMIN"),
        0,
        null,
        2L,
        null, null, null, null, null, null
    );
    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(resp);

    mockMvc
        .perform(
            post("/api/v1/admin/users/update")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("updateduser"));
  }

  @Test
  @WithMockUser(username = "adminuser", roles = "ORG_ADMIN")
  @DisplayName("Should disable user")
  void should_DisableUser_When_ValidRequest() throws Exception {
    DisableUserRequest req = new DisableUserRequest(UUID.randomUUID().toString(), 1L, "Left");

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isNoContent());

    verify(userManagementService).disableUser(any(DisableUserRequest.class), eq("adminuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should enable user")
  void should_EnableUser_When_ValidRequest() throws Exception {
    EnableUserRequest req = new EnableUserRequest(UUID.randomUUID().toString(), 2L);

    mockMvc
        .perform(
            post("/api/v1/admin/users/enable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isNoContent());

    verify(userManagementService).enableUser(any(EnableUserRequest.class));
  }
}
