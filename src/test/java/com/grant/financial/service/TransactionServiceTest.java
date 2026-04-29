package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.exception.InsufficientFundsException;
import com.grant.financial.exception.TransactionReversalException;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

  @Mock private AccountRecordRepository accountRecordRepository;

  @InjectMocks private TransactionService transactionService;

  @BeforeEach
  void setUp() {
    // Reset mocks before each test
    reset(accountRecordRepository);
  }

  @Test
  void testGetBalance_Success() {
    String accountNo = "ACC123";
    when(accountRecordRepository.calculateBalance(accountNo)).thenReturn(new BigDecimal("1000.00"));

    BigDecimal balance = transactionService.getBalance(accountNo);

    assertEquals(new BigDecimal("1000.00"), balance);
    verify(accountRecordRepository, times(1)).calculateBalance(accountNo);
  }

  @Test
  void testDeposit_Success() {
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
  void testDeposit_NegativeAmount_ThrowsIllegalArgumentException() {
    String accountNo = "ACC123";
    BigDecimal amount = new BigDecimal("-100.00");

    assertThrows(
        IllegalArgumentException.class,
        () -> transactionService.deposit(accountNo, amount, "USD", "Deposit"));

    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void testWithdraw_Success() {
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
  void testWithdraw_InsufficientFunds_ThrowsInsufficientFundsException() {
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
  void testTransfer_Success() {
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
  void testTransfer_InsufficientFunds_ThrowsException() {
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
  void testReverseTransaction_Success() {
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
  void testReverseTransaction_NotFound_ThrowsException() {
    String txId = "TX-999";
    when(accountRecordRepository.findByTxId(txId)).thenReturn(Collections.emptyList());

    assertThrows(
        TransactionReversalException.class, () -> transactionService.reverseTransaction(txId));

    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }

  @Test
  void testReverseTransaction_AlreadyReversed_ThrowsException() {
    String txId = "TX-123";
    AccountRecord oldRecord = new AccountRecord();
    oldRecord.setStatus(1); // Already reversed

    when(accountRecordRepository.findByTxId(txId)).thenReturn(Collections.singletonList(oldRecord));

    assertThrows(
        TransactionReversalException.class, () -> transactionService.reverseTransaction(txId));

    verify(accountRecordRepository, never()).save(any(AccountRecord.class));
  }
}
