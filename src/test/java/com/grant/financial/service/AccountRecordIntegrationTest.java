package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ActiveProfiles("test")
class AccountRecordIntegrationTest {

  @Autowired private AccountRecordRepository repository;
  @Autowired private TransactionTemplate transactionTemplate;

  @AfterEach
  void tearDown() {
    transactionTemplate.executeWithoutResult(status -> repository.deleteAll());
  }

  @Test
  void should_ThrowOptimisticLockException_When_ConcurrentUpdate() {
    Long savedId =
        transactionTemplate.execute(
            status -> {
              AccountRecord record = new AccountRecord();
              record.setAccountNo("TEST-123");
              record.setAmount(new BigDecimal("100.00"));
              record.setCurrency("USD");
              record.setStatus(0);
              return repository.saveAndFlush(record).getId();
            });

    transactionTemplate.executeWithoutResult(
        status -> {
          AccountRecord tx1 = repository.findById(savedId).orElseThrow();
          tx1.setDescription("Tx1 Update");
          repository.saveAndFlush(tx1);
        });

    AccountRecord staleEntity =
        transactionTemplate.execute(
            status -> {
              AccountRecord e = repository.findById(savedId).orElseThrow();
              e.getDescription();
              status.setRollbackOnly();
              return e;
            });
    staleEntity.setVersion(0L);
    staleEntity.setDescription("Stale Update");

    assertThrows(
        ObjectOptimisticLockingFailureException.class,
        () ->
            transactionTemplate.executeWithoutResult(
                status -> repository.saveAndFlush(staleEntity)));
  }
}
