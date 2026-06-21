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
import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.EnableUserRequest;
import com.grant.financial.dto.UpdateUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.service.UserManagementService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserManagementController.class)
public class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;

  private UserResponse createUserResponse(String uid, String username, Set<String> roles) {
    return new UserResponse(
        uid,
        username,
        roles,
        0,
        null,
        1L,
        "admin",
        LocalDateTime.now(),
        "admin",
        LocalDateTime.now(),
        "TX-1",
        "BATCH-1");
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN", username = "admin")
  void should_ListUsers_ReturnsOk() throws Exception {
    UserResponse response =
        createUserResponse(UUID.randomUUID().toString(), "testuser", Set.of("ROLE_USER"));
    Page<UserResponse> page = new PageImpl<>(List.of(response));

    when(userManagementService.listUsers(any(PageRequest.class))).thenReturn(page);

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
  @WithMockUser(roles = "ORG_ADMIN")
  void should_CreateUser_ReturnsOk() throws Exception {
    CreateUserRequest request = new CreateUserRequest("newuser", "password", Set.of("ROLE_USER"));
    UserResponse response =
        createUserResponse(UUID.randomUUID().toString(), "newuser", Set.of("ROLE_USER"));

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
  void should_GetUserDetails_ReturnsOk() throws Exception {
    UUID uid = UUID.randomUUID();
    UserResponse response = createUserResponse(uid.toString(), "testuser", Set.of("ROLE_USER"));

    when(userManagementService.getUserDetail(eq(uid))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/v1/admin/users/details")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("uid", uid.toString()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("testuser"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_UpdateUser_ReturnsOk() throws Exception {
    UUID uid = UUID.randomUUID();
    UpdateUserRequest request =
        new UpdateUserRequest(uid.toString(), 1L, Set.of("ROLE_FINANCE_ADMIN"), "newpassword");
    UserResponse response =
        createUserResponse(uid.toString(), "testuser", Set.of("ROLE_FINANCE_ADMIN"));

    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(response);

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
  @WithMockUser(roles = "ORG_ADMIN", username = "admin")
  void should_DisableUser_ReturnsNoContent() throws Exception {
    UUID uid = UUID.randomUUID();
    DisableUserRequest request = new DisableUserRequest(uid.toString(), 1L, "Violation");

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());

    verify(userManagementService).disableUser(any(DisableUserRequest.class), eq("admin"));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void should_EnableUser_ReturnsNoContent() throws Exception {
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
