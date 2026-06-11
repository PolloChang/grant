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
import com.grant.financial.config.SecurityConfig;
import com.grant.financial.config.CustomUserDetailsService;
import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.EnableUserRequest;
import com.grant.financial.dto.UpdateUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.service.UserManagementService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserManagementController.class)
@Import({SecurityConfig.class})
public class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;
  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  private UserResponse userResponse;
  private UUID testUid;

  @BeforeEach
  void setUp() {
    testUid = UUID.randomUUID();
    userResponse = new UserResponse(
        testUid.toString(),
        "testuser",
        Set.of("ROLE_USER"),
        0,
        null,
        1L,
        "admin",
        LocalDateTime.now(),
        "admin",
        LocalDateTime.now(),
        null,
        null);
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_ListUsers_When_UserIsOrgAdmin() throws Exception {
    when(userManagementService.listUsers(any(Pageable.class)))
        .thenReturn(new PageImpl<>(Collections.singletonList(userResponse)));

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
  void should_DenyListUsers_When_UserIsNotOrgAdmin() throws Exception {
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
  void should_CreateUser_When_ValidRequest() throws Exception {
    CreateUserRequest request = new CreateUserRequest("newuser", "password123", Set.of("ROLE_USER"));
    when(userManagementService.createUser(any(CreateUserRequest.class))).thenReturn(userResponse);

    mockMvc
        .perform(
            post("/api/v1/admin/users/create")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_GetUserDetails_When_ValidRequest() throws Exception {
    when(userManagementService.getUserDetail(eq(testUid))).thenReturn(userResponse);

    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("uid", testUid.toString()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_UpdateUser_When_ValidRequest() throws Exception {
    UpdateUserRequest request = new UpdateUserRequest(testUid.toString(), 1L, Set.of("ROLE_ADMIN"), "newpassword");
    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(userResponse);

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
  void should_DisableUser_When_ValidRequest() throws Exception {
    DisableUserRequest request = new DisableUserRequest(testUid.toString(), 1L, "Leaving");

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
  void should_EnableUser_When_ValidRequest() throws Exception {
    EnableUserRequest request = new EnableUserRequest(testUid.toString(), 1L);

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
