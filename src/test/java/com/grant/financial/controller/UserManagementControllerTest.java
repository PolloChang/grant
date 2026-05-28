package com.grant.financial.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserManagementController.class)
public class UserManagementControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private UserManagementService userManagementService;

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  void listUsers_ReturnsOk() throws Exception {
    UserResponse response = new UserResponse(
        UUID.randomUUID().toString(), "testuser", Set.of("ROLE_USER"), 0, null, 1L,
        "admin", LocalDateTime.now(), "admin", LocalDateTime.now(), null, null);
    Page<UserResponse> page = new PageImpl<>(List.of(response));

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
  @WithMockUser(roles = "ORG_ADMIN")
  void createUser_ReturnsOk() throws Exception {
    CreateUserRequest request = new CreateUserRequest("newuser", "password", Set.of("ROLE_USER"));
    UserResponse response = new UserResponse(
        UUID.randomUUID().toString(), "newuser", Set.of("ROLE_USER"), 0, null, 1L,
        "admin", LocalDateTime.now(), "admin", LocalDateTime.now(), null, null);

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
  void getUserDetail_ReturnsOk() throws Exception {
    UUID uid = UUID.randomUUID();
    UserResponse response = new UserResponse(
        uid.toString(), "testuser", Set.of("ROLE_USER"), 0, null, 1L,
        "admin", LocalDateTime.now(), "admin", LocalDateTime.now(), null, null);

    when(userManagementService.getUserDetail(uid)).thenReturn(response);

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
  void updateUser_ReturnsOk() throws Exception {
    UpdateUserRequest request = new UpdateUserRequest(UUID.randomUUID().toString(), 1L, Set.of("ROLE_USER"), "newpass");
    UserResponse response = new UserResponse(
        request.uid(), "testuser", Set.of("ROLE_USER"), 0, null, 2L,
        "admin", LocalDateTime.now(), "admin", LocalDateTime.now(), null, null);

    when(userManagementService.updateUser(any(UpdateUserRequest.class))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/v1/admin/users/update")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.version").value(2L));
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN", username = "admin")
  void disableUser_ReturnsNoContent() throws Exception {
    DisableUserRequest request = new DisableUserRequest(UUID.randomUUID().toString(), 1L, "reason");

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
  void enableUser_ReturnsNoContent() throws Exception {
    EnableUserRequest request = new EnableUserRequest(UUID.randomUUID().toString(), 1L);

    mockMvc
        .perform(
            post("/api/v1/admin/users/enable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNoContent());
  }
}
