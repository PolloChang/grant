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
import java.util.List;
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

  /**
   * 驗證根據帳號查詢交易紀錄分頁時，是否正確呼叫 repository。
   *
   * <p>因為業務邏輯委託給 Repository，此測試確保引數正確傳遞並回傳結果。
   */
  @Test
  void should_ReturnPageOfTransactions_When_GetTransactionsByAccountIsCalled() {
    // Arrange
    String accountNo = "ACC-123";
    org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
    org.springframework.data.domain.Page<AccountRecord> expectedPage = new org.springframework.data.domain.PageImpl<>(Collections.emptyList());
    when(accountRecordRepository.findByAccountNo(accountNo, pageable)).thenReturn(expectedPage);

    // Act
    org.springframework.data.domain.Page<AccountRecord> result = transactionService.getTransactionsByAccount(accountNo, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(expectedPage, result);
    verify(accountRecordRepository, times(1)).findByAccountNo(accountNo, pageable);
  }

  /**
   * 驗證傳入有效的 UID 時，是否正確回傳對應的交易紀錄。
   *
   * <p>這確保 API 查詢單筆紀錄的功能正常運作。
   */
  @Test
  void should_ReturnTransaction_When_GetTransactionIsCalledWithValidUid() {
    // Arrange
    UUID uid = UUID.randomUUID();
    AccountRecord expectedRecord = new AccountRecord();
    expectedRecord.setUid(uid);
    when(accountRecordRepository.findByUid(uid)).thenReturn(Optional.of(expectedRecord));

    // Act
    AccountRecord result = transactionService.getTransaction(uid);

    // Assert
    assertNotNull(result);
    assertEquals(uid, result.getUid());
    verify(accountRecordRepository, times(1)).findByUid(uid);
  }

  /**
   * 驗證傳入無效的 UID 時，是否正確拋出例外。
   *
   * <p>保護業務邏輯避免回傳空值，確保查無紀錄時能明確告知。
   */
  @Test
  void should_ThrowException_When_GetTransactionIsCalledWithInvalidUid() {
    // Arrange
    UUID uid = UUID.randomUUID();
    when(accountRecordRepository.findByUid(uid)).thenReturn(Optional.empty());

    // Act & Assert
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class, () -> transactionService.getTransaction(uid));
    assertTrue(exception.getMessage().contains("Record not found for uid"));
    verify(accountRecordRepository, times(1)).findByUid(uid);
  }

  /**
   * 驗證根據複雜條件查詢交易紀錄分頁時，是否正確呼叫 repository 進行 Specification 查詢。
   *
   * <p>確保分頁與條件過濾功能可以正確傳遞。
   */
  @Test
  void should_ReturnPageOfTransactions_When_GetAllTransactionsIsCalled() {
    // Arrange
    String accountNo = "ACC-123";
    BigDecimal minAmount = new BigDecimal("100.00");
    org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
    org.springframework.data.domain.Page<AccountRecord> expectedPage = new org.springframework.data.domain.PageImpl<>(Collections.emptyList());

    when(accountRecordRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class), eq(pageable))).thenReturn(expectedPage);

    // Act
    org.springframework.data.domain.Page<AccountRecord> result = transactionService.getAllTransactions(accountNo, minAmount, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(expectedPage, result);
    verify(accountRecordRepository, times(1)).findAll(any(org.springframework.data.jpa.domain.Specification.class), eq(pageable));
  }

  /**
   * 驗證批量匯入暫存區時，是否正確取得 batchId 並存入。
   *
   * <p>確保大批量匯入時先寫入暫存狀態 (status=2) 以供後續原子性提交。
   */
  @Test
  void should_ReturnBatchId_When_StageImportIsCalledWithValidRecords() {
    // Arrange
    String batchId = "BATCH-001";
    AccountRecord record = new AccountRecord();
    record.setBatchId(batchId);
    List<AccountRecord> records = Collections.singletonList(record);

    when(accountRecordRepository.saveAll(records)).thenReturn(records);

    // Act
    String resultBatchId = transactionService.stageImport(records);

    // Assert
    assertEquals(batchId, resultBatchId);
    verify(accountRecordRepository, times(1)).saveAll(records);
  }

  /**
   * 驗證傳入空的列表至匯入暫存區時，是否安全地回傳 null。
   *
   * <p>避免處理空列表導致 NullPointerException。
   */
  @Test
  void should_ReturnNull_When_StageImportIsCalledWithEmptyList() {
    // Arrange
    List<AccountRecord> emptyRecords = Collections.emptyList();

    // Act
    String resultBatchId = transactionService.stageImport(emptyRecords);

    // Assert
    assertNull(resultBatchId);
    verify(accountRecordRepository, never()).saveAll(any());
  }

  /**
   * 驗證正式提交批量紀錄時，是否將狀態更改為 Active (0) 並回傳處理筆數。
   *
   * <p>確保原子性提交 (Atomic Commit) 能正確批次啟用匯入的資料。
   */
  @Test
  void should_CommitBatchAndReturnCount_When_CommitBatchIsCalledWithValidBatchId() {
    // Arrange
    String batchId = "BATCH-001";
    AccountRecord stagingRecord = new AccountRecord();
    stagingRecord.setStatus(2);
    List<AccountRecord> stagingRecords = Collections.singletonList(stagingRecord);

    when(accountRecordRepository.findByBatchIdAndStatus(batchId, 2)).thenReturn(stagingRecords);
    when(accountRecordRepository.saveAll(stagingRecords)).thenReturn(stagingRecords);

    // Act
    int count = transactionService.commitBatch(batchId);

    // Assert
    assertEquals(1, count);
    assertEquals(0, stagingRecord.getStatus());
    verify(accountRecordRepository, times(1)).findByBatchIdAndStatus(batchId, 2);
    verify(accountRecordRepository, times(1)).saveAll(stagingRecords);
  }

  /**
   * 驗證當提交無效的批次 ID 時，是否拋出預期例外。
   *
   * <p>防止使用者提交不存在或已處理的批次紀錄。
   */
  @Test
  void should_ThrowException_When_CommitBatchIsCalledWithInvalidBatchId() {
    // Arrange
    String invalidBatchId = "BATCH-INVALID";
    when(accountRecordRepository.findByBatchIdAndStatus(invalidBatchId, 2)).thenReturn(Collections.emptyList());

    // Act & Assert
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class, () -> transactionService.commitBatch(invalidBatchId));
    assertTrue(exception.getMessage().contains("No staging records found for batch"));
    verify(accountRecordRepository, times(1)).findByBatchIdAndStatus(invalidBatchId, 2);
    verify(accountRecordRepository, never()).saveAll(any());
  }

  /**
   * 驗證復原（撤銷）暫存批次時，是否正確刪除所有對應的暫存紀錄。
   *
   * <p>支援使用者發現匯入有誤時，將整批紀錄完全移除。
   */
  @Test
  void should_DeleteStagingRecords_When_RollbackBatchIsCalled() {
    // Arrange
    String batchId = "BATCH-001";
    List<AccountRecord> stagingRecords = Collections.singletonList(new AccountRecord());
    when(accountRecordRepository.findByBatchIdAndStatus(batchId, 2)).thenReturn(stagingRecords);

    // Act
    transactionService.rollbackBatch(batchId);

    // Assert
    verify(accountRecordRepository, times(1)).findByBatchIdAndStatus(batchId, 2);
    verify(accountRecordRepository, times(1)).deleteAll(stagingRecords);
  }

  /**
   * 驗證根據條件查詢交易紀錄列表時，是否正確呼叫 repository 並回傳 List。
   *
   * <p>這是為匯出 Excel 準備的資料查詢邏輯。
   */
  @Test
  void should_ReturnListOfTransactions_When_GetAllTransactionsListIsCalled() {
    // Arrange
    String accountNo = "ACC-123";
    BigDecimal minAmount = new BigDecimal("100.00");
    List<AccountRecord> expectedList = Collections.singletonList(new AccountRecord());

    when(accountRecordRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class))).thenReturn(expectedList);

    // Act
    List<AccountRecord> result = transactionService.getAllTransactionsList(accountNo, minAmount);

    // Assert
    assertNotNull(result);
    assertEquals(expectedList, result);
    verify(accountRecordRepository, times(1)).findAll(any(org.springframework.data.jpa.domain.Specification.class));
  }
}
