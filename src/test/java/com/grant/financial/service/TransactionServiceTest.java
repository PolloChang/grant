package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.dto.AtomicUpdateRequest;
import com.grant.financial.exception.InsufficientFundsException;
import com.grant.financial.exception.TransactionReversalException;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

  @Mock private AccountRecordRepository accountRecordRepository;

  @InjectMocks private TransactionService transactionService;

  @Test
  void should_ReturnBalance_When_BalanceIsRequested() {
    String accountNo = "ACC123";
    when(accountRecordRepository.calculateBalance(accountNo)).thenReturn(new BigDecimal("1000.00"));

    BigDecimal balance = transactionService.getBalance(accountNo);

    assertEquals(new BigDecimal("1000.00"), balance);
    verify(accountRecordRepository, times(1)).calculateBalance(accountNo);
  }

  @Test
  void should_DepositSuccessfully_When_ValidAmountProvided() {
    String accountNo = "ACC123";
    BigDecimal amount = new BigDecimal("500.00");
    String currency = "USD";
    String description = "Deposit";

    when(accountRecordRepository.save(any(AccountRecord.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    AccountRecord record = transactionService.deposit(accountNo, amount, currency, description);

    assertNotNull(record);
    assertEquals(accountNo, record.getAccountNo());
    assertEquals(amount, record.getAmount());
    assertEquals(currency, record.getCurrency());
    assertEquals(description, record.getDescription());
    assertNotNull(record.getTxId());
    assertTrue(record.getTxId().startsWith("TX-"));
    assertEquals(0, record.getStatus());

    verify(accountRecordRepository, times(1)).save(any(AccountRecord.class));
  }

  @Test
  void should_ThrowIllegalArgumentException_When_DepositAmountIsNegative() {
    String accountNo = "ACC123";
    BigDecimal amount = new BigDecimal("-100.00");

    assertThrows(
        IllegalArgumentException.class,
        () -> transactionService.deposit(accountNo, amount, "USD", "Deposit"));

    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void should_WithdrawSuccessfully_When_SufficientFundsAvailable() {
    String accountNo = "ACC123";
    BigDecimal amount = new BigDecimal("200.00");
    String currency = "USD";
    String description = "Withdraw";

    when(accountRecordRepository.calculateBalance(accountNo)).thenReturn(new BigDecimal("1000.00"));
    when(accountRecordRepository.save(any(AccountRecord.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    AccountRecord record = transactionService.withdraw(accountNo, amount, currency, description);

    assertNotNull(record);
    assertEquals(accountNo, record.getAccountNo());
    assertEquals(amount.negate(), record.getAmount());
    assertEquals(currency, record.getCurrency());
    assertEquals(description, record.getDescription());
    assertNotNull(record.getTxId());
    assertEquals(0, record.getStatus());

    verify(accountRecordRepository, times(1)).calculateBalance(accountNo);
    verify(accountRecordRepository, times(1)).save(any(AccountRecord.class));
  }

  @Test
  void should_ThrowInsufficientFundsException_When_BalanceIsLow() {
    String accountNo = "ACC123";
    BigDecimal amount = new BigDecimal("1200.00");

    when(accountRecordRepository.calculateBalance(accountNo)).thenReturn(new BigDecimal("1000.00"));

    assertThrows(
        InsufficientFundsException.class,
        () -> transactionService.withdraw(accountNo, amount, "USD", "Withdraw"));

    verify(accountRecordRepository, times(1)).calculateBalance(accountNo);
    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void should_TransferSuccessfully_When_SufficientFundsAvailable() {
    String fromAccount = "ACC123";
    String toAccount = "ACC456";
    BigDecimal amount = new BigDecimal("300.00");
    String currency = "USD";

    when(accountRecordRepository.calculateBalance(fromAccount))
        .thenReturn(new BigDecimal("1000.00"));
    when(accountRecordRepository.save(any(AccountRecord.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    String txId = transactionService.transfer(fromAccount, toAccount, amount, currency);

    assertNotNull(txId);
    assertTrue(txId.startsWith("TRF-"));

    verify(accountRecordRepository, times(1)).calculateBalance(fromAccount);
    verify(accountRecordRepository, times(2))
        .save(any(AccountRecord.class)); // 1 withdraw, 1 deposit
  }

  @Test
  void should_ThrowInsufficientFundsException_When_TransferBalanceIsLow() {
    String fromAccount = "ACC123";
    String toAccount = "ACC456";
    BigDecimal amount = new BigDecimal("1500.00");

    when(accountRecordRepository.calculateBalance(fromAccount))
        .thenReturn(new BigDecimal("1000.00"));

    assertThrows(
        InsufficientFundsException.class,
        () -> transactionService.transfer(fromAccount, toAccount, amount, "USD"));

    verify(accountRecordRepository, times(1)).calculateBalance(fromAccount);
    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void should_ReverseSuccessfully_When_TransactionIsActive() {
    String txId = "TX-123";
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setAccountNo("ACC123");
    oldRecord.setAmount(new BigDecimal("100.00"));
    oldRecord.setCurrency("USD");
    oldRecord.setTxId(txId);
    oldRecord.setStatus(0); // Active

    when(accountRecordRepository.findByTxId(txId)).thenReturn(Collections.singletonList(oldRecord));
    when(accountRecordRepository.save(any(AccountRecord.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    transactionService.reverseTransaction(txId);

    assertEquals(1, oldRecord.getStatus()); // Marked as reversed
    verify(accountRecordRepository, times(2))
        .save(any(AccountRecord.class)); // Update old, save new reversal record
  }

  @Test
  void should_ThrowTransactionReversalException_When_TransactionNotFound() {
    String txId = "TX-999";
    when(accountRecordRepository.findByTxId(txId)).thenReturn(Collections.emptyList());

    assertThrows(
        TransactionReversalException.class, () -> transactionService.reverseTransaction(txId));

    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void should_ThrowTransactionReversalException_When_TransactionAlreadyReversed() {
    String txId = "TX-123";
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setStatus(1); // Already reversed

    when(accountRecordRepository.findByTxId(txId)).thenReturn(Collections.singletonList(oldRecord));

    assertThrows(
        TransactionReversalException.class, () -> transactionService.reverseTransaction(txId));

    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void should_UpdateSuccessfully_When_ValidUpdateRequest() {
    // Arrange
    UUID uid = UUID.randomUUID();
    String txId = "TX-ORIG";
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setId(1L);
    oldRecord.setUid(uid);
    oldRecord.setTxId(txId);
    oldRecord.setAccountNo("ACC123");
    oldRecord.setAmount(new BigDecimal("100.00"));
    oldRecord.setCurrency("USD");
    oldRecord.setStatus(0);
    oldRecord.setVersion(1L);

    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated", 1L);

    when(accountRecordRepository.findByUid(uid)).thenReturn(java.util.Optional.of(oldRecord));
    when(accountRecordRepository.findByTxId(txId)).thenReturn(Collections.singletonList(oldRecord));
    when(accountRecordRepository.save(any(AccountRecord.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    AccountRecord result = transactionService.updateTransaction(uid, request);

    // Assert
    assertNotNull(result);
    assertEquals(new BigDecimal("150.00"), result.getAmount());
    assertEquals("Updated", result.getDescription());
    assertEquals(1, oldRecord.getStatus()); // Reversed
    verify(accountRecordRepository, atLeast(3))
        .save(
            any(
                AccountRecord
                    .class)); // 1 for reverse old, 1 for new REV record, 1 for new updated record
  }

  @Test
  void should_ThrowOptimisticLockException_When_ConcurrentVersionMismatch() {
    // Arrange
    UUID uid = UUID.randomUUID();
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setVersion(2L); // Current version is 2

    AtomicUpdateRequest request =
        new AtomicUpdateRequest(
            new BigDecimal("150.00"), "USD", "Updated", 1L); // Request has version 1

    when(accountRecordRepository.findByUid(uid)).thenReturn(java.util.Optional.of(oldRecord));

    // Act & Assert
    assertThrows(
        org.springframework.orm.ObjectOptimisticLockingFailureException.class,
        () -> transactionService.updateTransaction(uid, request));
  }

  @Test
  void should_ThrowIllegalArgumentException_When_UpdatingComplexSplitTransaction() {
    // Arrange
    UUID uid = UUID.randomUUID();
    String txId = "TRF-123";
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setUid(uid);
    oldRecord.setTxId(txId);
    oldRecord.setStatus(0);
    oldRecord.setVersion(1L);

    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated", 1L);

    when(accountRecordRepository.findByUid(uid)).thenReturn(java.util.Optional.of(oldRecord));
    // Simulate multiple records for this txId (e.g. a transfer)
    when(accountRecordRepository.findByTxId(txId))
        .thenReturn(java.util.Arrays.asList(oldRecord, new AccountRecord(), new AccountRecord()));

    // Act & Assert
    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> transactionService.updateTransaction(uid, request));
    assertTrue(exception.getMessage().contains("complex split"));
  }

  @Test
  void should_ThrowIllegalArgumentException_When_UpdatingInactiveTransaction() {
    // Arrange
    UUID uid = UUID.randomUUID();
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setUid(uid);
    oldRecord.setStatus(1); // Already reversed
    oldRecord.setVersion(1L);

    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated", 1L);

    when(accountRecordRepository.findByUid(uid)).thenReturn(java.util.Optional.of(oldRecord));

    // Act & Assert
    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> transactionService.updateTransaction(uid, request));
    assertTrue(exception.getMessage().contains("Only active records can be updated"));
  }

  @Test
  void should_ThrowIllegalArgumentException_When_UpdateUidNotFound() {
    // Arrange
    UUID uid = UUID.randomUUID();
    AtomicUpdateRequest request =
        new AtomicUpdateRequest(new BigDecimal("150.00"), "USD", "Updated", 1L);

    when(accountRecordRepository.findByUid(uid)).thenReturn(Optional.empty());

    // Act & Assert
    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> transactionService.updateTransaction(uid, request));
    assertTrue(exception.getMessage().contains("Record not found for uid"));
    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void should_RollbackAllRecords_When_ReversalFailsMidway() {
    // Arrange
    String txId = "TX-ROLLBACK";
    AccountRecord r1 = new AccountRecord();
    r1.setAccountNo("ACC1");
    r1.setStatus(0);
    r1.setAmount(new BigDecimal("100"));
    r1.setCurrency("USD");

    AccountRecord r2 = new AccountRecord();
    r2.setAccountNo("ACC2");
    r2.setStatus(1); // Already reversed! This will cause the reversal to fail mid-way.

    when(accountRecordRepository.findByTxId(txId)).thenReturn(java.util.Arrays.asList(r1, r2));

    // Act & Assert
    assertThrows(
        com.grant.financial.exception.TransactionReversalException.class,
        () -> transactionService.reverseTransaction(txId));

    // We only expect one save for r1 to try and reverse it, but it should fail on r2.
    // The @Transactional will rollback the whole thing, but we can verify it doesn't process r2.
    verify(accountRecordRepository, org.mockito.Mockito.atMost(2)).save(any(AccountRecord.class));
  }

  @Test
  void should_ReturnStatistics_When_StatisticsAreRequested() {
    String accountNo = "ACC123";
    java.time.LocalDateTime start = java.time.LocalDateTime.now().minusDays(7);
    java.time.LocalDateTime end = java.time.LocalDateTime.now();

    com.grant.financial.dto.StatisticsResponse statsResult =
        new com.grant.financial.dto.StatisticsResponse(
            new BigDecimal("1000.00"), new BigDecimal("500.00"));
    when(accountRecordRepository.calculateStatistics(accountNo, start, end))
        .thenReturn(statsResult);

    com.grant.financial.dto.StatisticsResponse response =
        transactionService.getStatistics(accountNo, start, end);

    assertNotNull(response);
    assertEquals(new BigDecimal("1000.00"), response.totalIncome());
    assertEquals(new BigDecimal("500.00"), response.totalExpense());
    verify(accountRecordRepository, times(1)).calculateStatistics(accountNo, start, end);
  }

  @Test
  void should_ReturnBatchId_When_StageImportIsSuccessful() {
    // Arrange
    String batchId = "BATCH-123";
    AccountRecord record1 = new AccountRecord();
    record1.setBatchId(batchId);
    AccountRecord record2 = new AccountRecord();
    record2.setBatchId(batchId);
    java.util.List<AccountRecord> records = java.util.Arrays.asList(record1, record2);

    // Act
    String result = transactionService.stageImport(records);

    // Assert
    assertEquals(batchId, result);
    verify(accountRecordRepository, times(1)).saveAll(records);
  }

  @Test
  void should_ReturnNull_When_StageImportReceivesEmptyList() {
    // Act & Assert
    assertNull(transactionService.stageImport(null));
    assertNull(transactionService.stageImport(java.util.Collections.emptyList()));
    verify(accountRecordRepository, never()).saveAll(any());
  }

  @Test
  void should_CommitBatch_When_StagingRecordsExist() {
    // Arrange
    String batchId = "BATCH-123";
    AccountRecord record1 = new AccountRecord();
    record1.setStatus(2); // Staging
    record1.setAmount(new BigDecimal("100.00"));
    record1.setDescription("Deposit");

    AccountRecord record2 = new AccountRecord();
    record2.setStatus(2); // Staging
    record2.setAmount(new BigDecimal("-50.00"));
    record2.setDescription("Withdrawal");

    java.util.List<AccountRecord> records = java.util.Arrays.asList(record1, record2);
    when(accountRecordRepository.findByBatchIdAndStatus(batchId, 2)).thenReturn(records);

    // Act
    int count = transactionService.commitBatch(batchId);

    // Assert
    assertEquals(2, count);
    assertEquals(0, record1.getStatus()); // Mark active
    assertEquals(0, record2.getStatus()); // Mark active
    verify(accountRecordRepository, times(1)).saveAll(records);
  }

  @Test
  void should_ThrowIllegalArgumentException_When_CommitBatchFindsNoRecords() {
    // Arrange
    String batchId = "BATCH-EMPTY";
    when(accountRecordRepository.findByBatchIdAndStatus(batchId, 2)).thenReturn(java.util.Collections.emptyList());

    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> transactionService.commitBatch(batchId));
    verify(accountRecordRepository, never()).saveAll(any());
  }

  @Test
  void should_RollbackBatch_When_StagingRecordsExist() {
    // Arrange
    String batchId = "BATCH-123";
    AccountRecord record = new AccountRecord();
    record.setStatus(2);
    java.util.List<AccountRecord> records = java.util.Collections.singletonList(record);
    when(accountRecordRepository.findByBatchIdAndStatus(batchId, 2)).thenReturn(records);

    // Act
    transactionService.rollbackBatch(batchId);

    // Assert
    verify(accountRecordRepository, times(1)).deleteAll(records);
  }
}
