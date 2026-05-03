package com.grant.financial.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grant.financial.domain.entity.User;
import com.grant.financial.dto.CreateUserRequest;
import com.grant.financial.dto.DisableUserRequest;
import com.grant.financial.dto.EnableUserRequest;
import com.grant.financial.dto.UserResponse;
import com.grant.financial.repository.UserRepository;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

/** 使用者管理整合測試，驗證多角色邏輯與帳號恢復（Enable/Disable）流程。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserManagementIT {

  @Autowired private MockMvc mockMvc;
  @Autowired private UserRepository userRepository;
  @Autowired private ObjectMapper objectMapper;

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should create a user with multiple roles")
  void should_CreateUserWithMultipleRoles() throws Exception {
    CreateUserRequest request =
        new CreateUserRequest(
            "multiroleuser", "password123", Set.of("ROLE_USER", "ROLE_FINANCE_ADMIN"));

    MvcResult result =
        mockMvc
            .perform(
                post("/api/v1/admin/users/create")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andReturn();
    UserResponse response =
        objectMapper.readValue(result.getResponse().getContentAsString(), UserResponse.class);
    assertThat(response.username()).isEqualTo("multiroleuser");
    assertThat(response.roles()).containsExactlyInAnyOrder("ROLE_USER", "ROLE_FINANCE_ADMIN");

    // 驗證資料庫確實儲存了多個角色
    User user = userRepository.findByUsername("multiroleuser").orElseThrow();
    assertThat(user.getRoles()).containsExactlyInAnyOrder("ROLE_USER", "ROLE_FINANCE_ADMIN");
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should disable user with reason and then enable them")
  void should_DisableAndEnableUser() throws Exception {
    // 1. 建立目標使用者
    User user = new User();
    user.setUsername("targetuser");
    user.setPassword("password");
    user.getRoles().add("ROLE_USER");
    user.setStatus(0);
    user = userRepository.save(user);

    // 2. 呼叫停用 API 並帶入原因
    DisableUserRequest disableRequest =
        new DisableUserRequest(user.getUid().toString(), user.getVersion(), "Leaving company");

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(disableRequest)))
        .andExpect(status().isNoContent());

    // 3. 驗證狀態已變更且原因已紀錄
    MvcResult detailResult =
        mockMvc
            .perform(
                post("/api/v1/admin/users/details")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        objectMapper.writeValueAsString(Map.of("uid", user.getUid().toString()))))
            .andExpect(status().isOk())
            .andReturn();

    UserResponse disabledResponse =
        objectMapper.readValue(detailResult.getResponse().getContentAsString(), UserResponse.class);
    assertThat(disabledResponse.status()).isEqualTo(1);
    assertThat(disabledResponse.disableReason()).isEqualTo("Leaving company");

    // 4. 呼叫恢復 API
    EnableUserRequest enableRequest =
        new EnableUserRequest(user.getUid().toString(), disabledResponse.version());

    mockMvc
        .perform(
            post("/api/v1/admin/users/enable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(enableRequest)))
        .andExpect(status().isNoContent());

    // 5. 驗證狀態已恢復且原因已清除
    detailResult =
        mockMvc
            .perform(
                post("/api/v1/admin/users/details")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        objectMapper.writeValueAsString(Map.of("uid", user.getUid().toString()))))
            .andExpect(status().isOk())
            .andReturn();

    UserResponse enabledResponse =
        objectMapper.readValue(detailResult.getResponse().getContentAsString(), UserResponse.class);
    assertThat(enabledResponse.status()).isEqualTo(0);
    assertThat(enabledResponse.disableReason()).isNull();
  }

  @Test
  @WithMockUser(username = "adminuser", roles = "ORG_ADMIN")
  @DisplayName("Should prevent self-disabling")
  void should_PreventSelfDisable() throws Exception {
    // 建立目前登入的 admin 使用者
    User admin = new User();
    admin.setUsername("adminuser");
    admin.setPassword("password");
    admin.getRoles().add("ROLE_ORG_ADMIN");
    admin.setStatus(0);
    admin = userRepository.save(admin);

    DisableUserRequest selfDisableRequest =
        new DisableUserRequest(admin.getUid().toString(), admin.getVersion(), "I want to quit");

    // 預期失敗，IllegalArgumentException 現在應回傳 400 Bad Request
    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(selfDisableRequest)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(roles = "ORG_ADMIN")
  @DisplayName("Should fail when version mismatch (Optimistic Locking)")
  void should_Fail_When_VersionMismatch() throws Exception {
    User user = new User();
    user.setUsername("versionuser");
    user.setPassword("password");
    user.getRoles().add("ROLE_USER");
    user.setStatus(0);
    user = userRepository.save(user);

    DisableUserRequest wrongVersionRequest =
        new DisableUserRequest(
            user.getUid().toString(),
            user.getVersion() + 1, // 錯誤的版本號
            "Some reason");

    mockMvc
        .perform(
            post("/api/v1/admin/users/disable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(wrongVersionRequest)))
        .andExpect(status().isConflict());
  }

  @Test
  @WithMockUser(
      username = "multiuser",
      roles = {"USER", "FINANCE_ADMIN"})
  @DisplayName("Should allow access to endpoints from both roles")
  void should_VerifyMultiRoleAccess() throws Exception {
    // 驗證擁有 ROLE_USER 可以存取交易匯出
    mockMvc.perform(get("/api/v1/transactions/export")).andExpect(status().isOk());

    // 驗證擁有 ROLE_FINANCE_ADMIN 可以存取帳戶餘額 (即使沒有 ROLE_USER 也能存取該特定路徑)
    mockMvc.perform(get("/api/v1/accounts/test-account/balance")).andExpect(status().isOk());
  }
}
