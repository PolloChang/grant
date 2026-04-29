package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/**
 * Concurrency Integration Test for TransactionService.
 *
 * Tests the Optimistic Locking mechanism during high-concurrency
 * withdraw scenarios from the same account.
 */
@SpringBootTest
public class TransactionServiceConcurrencyIT {

  @Autowired
  private TransactionService transactionService;

  @Autowired
  private AccountRecordRepository accountRecordRepository;

  private final String accountNo = "CONCURRENCY_TEST_ACC";

  @BeforeEach
  void setUp() {
    // Clean up any old records for this account
    List<AccountRecord> records = accountRecordRepository.findByAccountNoAndStatus(accountNo, 0);
    accountRecordRepository.deleteAll(records);

    // Deposit an initial amount of 1000
    transactionService.deposit(accountNo, new BigDecimal("1000.00"), "USD", "Initial Deposit");
  }

  @AfterEach
  void tearDown() {
    // Clean up
    List<AccountRecord> records = accountRecordRepository.findByAccountNoAndStatus(accountNo, 0);
    accountRecordRepository.deleteAll(records);
  }

  @Test
  void testConcurrentWithdrawals() throws InterruptedException {
    int numberOfThreads = 50;
    ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
    CountDownLatch latch = new CountDownLatch(1);

    List<Callable<Void>> tasks = new ArrayList<>();

    for (int i = 0; i < numberOfThreads; i++) {
      tasks.add(() -> {
        // Wait until latch is released for concurrent start
        latch.await();
        // Each thread tries to withdraw 100
        transactionService.withdraw(accountNo, new BigDecimal("100.00"), "USD", "Concurrent Withdraw");
        return null;
      });
    }

    // Start all tasks
    List<Future<Void>> futures = new ArrayList<>();
    for (Callable<Void> task : tasks) {
      futures.add(executorService.submit(task));
    }

    // Release latch so all threads start at the same time
    latch.countDown();

    int optimisticLockingFailures = 0;
    int successCount = 0;
    int otherExceptions = 0;

    for (Future<Void> future : futures) {
      try {
        future.get();
        successCount++;
      } catch (ExecutionException e) {
        Throwable cause = e.getCause();
        if (cause instanceof ObjectOptimisticLockingFailureException) {
          optimisticLockingFailures++;
        } else {
          otherExceptions++;
          // We expect some InsufficientFundsException if balance is accurately protected
        }
      }
    }

    executorService.shutdown();

    // Verify balance
    BigDecimal finalBalance = transactionService.getBalance(accountNo);

    System.out.println("Success count: " + successCount);
    System.out.println("Optimistic Locking Failures: " + optimisticLockingFailures);
    System.out.println("Other Exceptions: " + otherExceptions);
    System.out.println("Final Balance: " + finalBalance);

    // The core issue: since they all read balance at the same time and just insert a row,
    // they don't lock anything. So 50 threads might all read 1000, verify 1000 >= 100, and insert a -100 record.
    // Result: final balance is -4000.
    // The test should assert that ObjectOptimisticLockingFailureException is thrown, or balance doesn't go below 0.

    assertTrue(finalBalance.compareTo(BigDecimal.ZERO) >= 0, "Balance should never go negative!");
    assertTrue(optimisticLockingFailures > 0, "Expected optimistic locking failures due to concurrent writes!");
  }
}
