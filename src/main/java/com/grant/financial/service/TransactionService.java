package com.grant.financial.service;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.exception.InsufficientFundsException;
import com.grant.financial.exception.TransactionReversalException;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

  private final AccountRecordRepository accountRecordRepository;

  /** 計算帳戶當前餘額 */
  @Transactional(readOnly = true)
  public BigDecimal getBalance(String accountNo) {
    return accountRecordRepository.calculateBalance(accountNo);
  }

  /** 存款 (新增正向紀錄) */
  @Transactional(rollbackFor = Exception.class)
  public AccountRecord deposit(
      String accountNo, BigDecimal amount, String currency, String description) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Deposit amount must be positive");
    }

    AccountRecord record = new AccountRecord();
    record.setAccountNo(accountNo);
    record.setAmount(amount);
    record.setCurrency(currency);
    record.setDescription(description);
    record.setTxId("TX-" + UUID.randomUUID().toString());
    record.setStatus(0); // 0: Active

    log.info("Deposit {} {} to account {}", amount, currency, accountNo);
    return accountRecordRepository.save(record);
  }

  /** 提款 (新增負向紀錄) */
  @Transactional(rollbackFor = Exception.class)
  public AccountRecord withdraw(
      String accountNo, BigDecimal amount, String currency, String description) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Withdraw amount must be positive");
    }

    // 先取得行鎖（SELECT ... FOR UPDATE），再計算餘額，確保讀取至插入的原子性
    accountRecordRepository.lockActiveRecordsByAccountNo(accountNo);
    BigDecimal currentBalance = accountRecordRepository.calculateBalance(accountNo);
    if (currentBalance.compareTo(amount) < 0) {
      throw new InsufficientFundsException(
          "Account " + accountNo + " has insufficient funds for withdrawal");
    }

    AccountRecord record = new AccountRecord();
    record.setAccountNo(accountNo);
    record.setAmount(amount.negate()); // 負值
    record.setCurrency(currency);
    record.setDescription(description);
    record.setTxId("TX-" + UUID.randomUUID().toString());
    record.setStatus(0);

    log.info("Withdraw {} {} from account {}", amount, currency, accountNo);
    return accountRecordRepository.save(record);
  }

  /** 原子性轉帳 */
  @Transactional(rollbackFor = Exception.class)
  public String transfer(String fromAccount, String toAccount, BigDecimal amount, String currency) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Transfer amount must be positive");
    }

    // 先取得行鎖（SELECT ... FOR UPDATE），再計算餘額，確保讀取至插入的原子性
    accountRecordRepository.lockActiveRecordsByAccountNo(fromAccount);
    BigDecimal currentBalance = accountRecordRepository.calculateBalance(fromAccount);
    if (currentBalance.compareTo(amount) < 0) {
      throw new InsufficientFundsException(
          "Account " + fromAccount + " has insufficient funds for transfer");
    }

    String txId = "TRF-" + UUID.randomUUID().toString();

    // 1. 扣款紀錄
    AccountRecord withdrawRecord = new AccountRecord();
    withdrawRecord.setAccountNo(fromAccount);
    withdrawRecord.setAmount(amount.negate());
    withdrawRecord.setCurrency(currency);
    withdrawRecord.setDescription("Transfer to " + toAccount);
    withdrawRecord.setTxId(txId);
    withdrawRecord.setStatus(0);
    accountRecordRepository.save(withdrawRecord);

    // 2. 入帳紀錄
    AccountRecord depositRecord = new AccountRecord();
    depositRecord.setAccountNo(toAccount);
    depositRecord.setAmount(amount);
    depositRecord.setCurrency(currency);
    depositRecord.setDescription("Transfer from " + fromAccount);
    depositRecord.setTxId(txId);
    depositRecord.setStatus(0);
    accountRecordRepository.save(depositRecord);

    log.info(
        "Transferred {} {} from {} to {}. TxId: {}",
        amount,
        currency,
        fromAccount,
        toAccount,
        txId);
    return txId;
  }

  /** 沖銷 (Reversal) - 傳入原始的 txId 進行整筆交易的沖銷 */
  @Transactional(rollbackFor = Exception.class)
  public void reverseTransaction(String txId) {
    List<AccountRecord> records = accountRecordRepository.findByTxId(txId);
    if (records.isEmpty()) {
      throw new TransactionReversalException("No records found for txId: " + txId);
    }

    for (AccountRecord oldRecord : records) {
      if (oldRecord.getStatus() != 0) {
        throw new TransactionReversalException(
            "Transaction " + txId + " is already reversed or not active");
      }

      // 標記舊紀錄為沖銷狀態
      oldRecord.setStatus(1); // 1: Reversed
      accountRecordRepository.save(oldRecord);

      // 建立反向的新紀錄進行對沖
      AccountRecord reversalRecord = new AccountRecord();
      reversalRecord.setAccountNo(oldRecord.getAccountNo());
      reversalRecord.setAmount(oldRecord.getAmount().negate()); // 反向金額
      reversalRecord.setCurrency(oldRecord.getCurrency());
      reversalRecord.setDescription("Reversal of " + txId);
      reversalRecord.setTxId("REV-" + txId);
      reversalRecord.setStatus(0); // 新紀錄生效
      accountRecordRepository.save(reversalRecord);

      log.info("Reversed record id {} for account {}", oldRecord.getId(), oldRecord.getAccountNo());
    }
  }
}
