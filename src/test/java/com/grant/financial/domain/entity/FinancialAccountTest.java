package com.grant.financial.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * {@link FinancialAccount} 實體的單元測試。
 * <p>確保 getter 與 setter 方法能正確運作，符合系統預期狀態。</p>
 */
class FinancialAccountTest {

  /**
   * 測試 {@link FinancialAccount} 的 getter 與 setter 方法。
   * <p>應能正確設定與取得帳戶號碼、名稱、幣別與關聯的使用者。</p>
   */
  @Test
  void testFinancialAccountGettersAndSetters() {
    User mockUser = new User();
    mockUser.setUsername("testuser");

    UUID testUid = UUID.randomUUID();
    FinancialAccount account = new FinancialAccount();
    account.setUid(testUid);
    account.setAccountNo("ACC-12345");
    account.setAccountName("Test Savings");
    account.setCurrency("TWD");
    account.setUser(mockUser);
    account.setStatus(0);

    assertThat(account.getUid()).isEqualTo(testUid);
    assertThat(account.getAccountNo()).isEqualTo("ACC-12345");
    assertThat(account.getAccountName()).isEqualTo("Test Savings");
    assertThat(account.getCurrency()).isEqualTo("TWD");
    assertThat(account.getUser()).isEqualTo(mockUser);
    assertThat(account.getStatus()).isEqualTo(0);
  }
}
