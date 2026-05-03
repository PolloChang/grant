package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;

import com.grant.financial.exception.InsufficientFundsException;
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

/**
 * Concurrency Integration Test for TransactionService.
 *
 * <p>Tests the Optimistic Locking mechanism during high-concurrency withdraw scenarios from the
 * same account.
 */
@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
public class TransactionServiceConcurrencyIT {

  @Autowired private TransactionService transactionService;

  @Autowired private AccountRecordRepository accountRecordRepository;

  private final String accountNo = "CONCURRENCY_TEST_ACC";

  @BeforeEach
  void setUp() {
    // 清除該帳號的所有狀態紀錄（包含 status=1 的沖銷紀錄）
    accountRecordRepository.deleteAll(accountRecordRepository.findByAccountNo(accountNo));

    // 存入初始金額 1000
    transactionService.deposit(accountNo, new BigDecimal("1000.00"), "USD", "Initial Deposit");
  }

  @AfterEach
  void tearDown() {
    // 清除該帳號的所有狀態紀錄（包含 status=1 的沖銷紀錄）
    accountRecordRepository.deleteAll(accountRecordRepository.findByAccountNo(accountNo));
  }

  @Test
  void testConcurrentWithdrawals() throws InterruptedException {
    int numberOfThreads = 50;
    ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
    CountDownLatch latch = new CountDownLatch(1);

    List<Callable<Void>> tasks = new ArrayList<>();

    for (int i = 0; i < numberOfThreads; i++) {
      tasks.add(
          () -> {
            // Wait until latch is released for concurrent start
            latch.await();
            // Each thread tries to withdraw 100
            transactionService.withdraw(
                accountNo, new BigDecimal("100.00"), "USD", "Concurrent Withdraw");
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
        if (cause instanceof InsufficientFundsException) {
          otherExceptions++; // InsufficientFundsException: 餘額不足，正確攔截
        } else {
          optimisticLockingFailures++; // 其他非預期例外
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

    // Pessimistic Lock 修復後：預期平衡不會為負値。
    // 超額的提款會被 InsufficientFundsException 正確欄截。
    assertTrue(finalBalance.compareTo(BigDecimal.ZERO) >= 0, "Balance should never go negative!");
    // 待得鎖的線程會被封鎖，成功提款筆數不會超過 10 筆 (1000/100)
    assertTrue(
        successCount <= 10,
        "With pessimistic locking, at most 10 withdrawals should succeed (1000/100)!");
  }
}
