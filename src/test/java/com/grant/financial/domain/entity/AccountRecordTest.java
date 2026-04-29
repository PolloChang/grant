package com.grant.financial.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AccountRecordTest {

  @Test
  void testAccountRecordGettersAndSetters() {
    AccountRecord record = new AccountRecord();
    record.setAccountNo("ACC-12345");
    record.setAmount(new BigDecimal("1500.50"));
    record.setCurrency("USD");
    record.setDescription("Salary Deposit");

    assertThat(record.getAccountNo()).isEqualTo("ACC-12345");
    assertThat(record.getAmount()).isEqualTo(new BigDecimal("1500.50"));
    assertThat(record.getCurrency()).isEqualTo("USD");
    assertThat(record.getDescription()).isEqualTo("Salary Deposit");
  }
}
