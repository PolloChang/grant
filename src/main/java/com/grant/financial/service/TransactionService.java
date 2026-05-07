package com.grant.financial.service;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.dto.AtomicUpdateRequest;
import com.grant.financial.exception.InsufficientFundsException;
import com.grant.financial.exception.TransactionReversalException;
import com.grant.financial.repository.AccountRecordRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 交易紀錄業務邏輯服務。 負責處理資金的存入、提領、轉帳及相關查詢操作。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

  private final AccountRecordRepository accountRecordRepository;

  /**
   * 計算指定帳戶的可用餘額。
   *
   * @param accountNo 帳戶號碼
   * @return 帳戶可用餘額
   */
  @Transactional(readOnly = true)
  public BigDecimal getBalance(String accountNo) {
    return accountRecordRepository.calculateBalance(accountNo);
  }

  /**
   * 根據帳戶號碼取得交易紀錄的分頁資料。
   *
   * @param accountNo 帳戶號碼
   * @param pageable 分頁參數
   * @return 交易紀錄的分頁結果
   */
  @Transactional(readOnly = true)
  public Page<AccountRecord> getTransactionsByAccount(String accountNo, Pageable pageable) {
    return accountRecordRepository.findByAccountNo(accountNo, pageable);
  }

  /**
   * 根據外部 UID 取得單筆交易紀錄。
   *
   * @param uid 交易的外部 UUID 識別碼
   * @return 交易紀錄
   * @throws IllegalArgumentException 若找不到指定的交易紀錄
   */
  @Transactional(readOnly = true)
  public AccountRecord getTransaction(UUID uid) {
    return accountRecordRepository
        .findByUid(uid)
        .orElseThrow(() -> new IllegalArgumentException("Record not found for uid: " + uid));
  }

  /**
   * 存款操作 (新增正向紀錄)。
   *
   * @param accountNo 帳戶號碼
   * @param amount 存款金額，必須為正數
   * @param currency 存款幣別
   * @param description 存款備註
   * @return 存款成功後建立的交易紀錄
   * @throws IllegalArgumentException 若存款金額不為正數
   */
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

  /**
   * 提款操作 (新增負向紀錄)。
   *
   * @param accountNo 帳戶號碼
   * @param amount 提款金額，必須為正數
   * @param currency 提款幣別
   * @param description 提款備註
   * @return 提款成功後建立的交易紀錄
   * @throws IllegalArgumentException 若提款金額不為正數
   * @throws InsufficientFundsException 若帳戶餘額不足
   */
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

  /**
   * 原子性轉帳操作。
   *
   * @param fromAccount 轉出帳戶號碼
   * @param toAccount 轉入帳戶號碼
   * @param amount 轉帳金額，必須為正數
   * @param currency 轉帳幣別
   * @return 系統產生的交易編號 (txId)
   * @throws IllegalArgumentException 若轉帳金額不為正數
   * @throws InsufficientFundsException 若轉出帳戶餘額不足
   */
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

  /**
   * 沖銷 (Reversal) 操作。 傳入原始的 txId 進行整筆交易的沖銷。
   *
   * @param txId 欲沖銷的交易編號
   * @throws TransactionReversalException 若找不到對應的交易，或是交易已處於非活躍狀態
   */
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

  /**
   * 原子性修改交易紀錄。 採用沖銷原紀錄並建立新紀錄的方式來修改交易。
   *
   * @param uid 欲修改紀錄的外部 UUID
   * @param request 包含新金額、幣別、描述及樂觀鎖版本號的修改請求
   * @return 修改後建立的新交易紀錄
   * @throws IllegalArgumentException 若找不到紀錄、紀錄非活躍狀態或屬於複雜拆分交易
   * @throws ObjectOptimisticLockingFailureException 若版本號不符發生併發修改衝突
   */
  @Transactional(rollbackFor = Exception.class)
  public AccountRecord updateTransaction(UUID uid, AtomicUpdateRequest request) {
    AccountRecord oldRecord =
        accountRecordRepository
            .findByUid(uid)
            .orElseThrow(() -> new IllegalArgumentException("Record not found for uid: " + uid));

    if (!oldRecord.getVersion().equals(request.version())) {
      throw new ObjectOptimisticLockingFailureException(AccountRecord.class, oldRecord.getId());
    }

    if (oldRecord.getStatus() != 0) {
      throw new IllegalArgumentException("Only active records can be updated.");
    }

    List<AccountRecord> relatedRecords = accountRecordRepository.findByTxId(oldRecord.getTxId());
    if (relatedRecords.size() > 2) {
      throw new IllegalArgumentException("Cannot update complex split transactions directly.");
    }

    // 先沖銷原本的交易 (這會同時沖銷所有相關聯的紀錄)
    reverseTransaction(oldRecord.getTxId());

    String newTxId = (relatedRecords.size() > 1 ? "TRF-" : "TX-") + UUID.randomUUID().toString();
    BigDecimal newAmount = request.amount();
    if (oldRecord.getAmount().compareTo(BigDecimal.ZERO) < 0) {
      newAmount = newAmount.negate();
    }

    // 建立新的主紀錄
    AccountRecord newRecord = new AccountRecord();
    newRecord.setAccountNo(oldRecord.getAccountNo());
    newRecord.setAmount(newAmount);
    newRecord.setCurrency(request.currency());
    newRecord.setDescription(request.description());
    newRecord.setTxId(newTxId);
    newRecord.setStatus(0);
    AccountRecord saved = accountRecordRepository.save(newRecord);

    // 如果是轉帳，也要建立另一側的新紀錄
    if (relatedRecords.size() == 2) {
      AccountRecord otherOld =
          relatedRecords.stream().filter(r -> !r.getUid().equals(uid)).findFirst().orElseThrow();

      AccountRecord otherNew = new AccountRecord();
      otherNew.setAccountNo(otherOld.getAccountNo());
      otherNew.setAmount(newAmount.negate()); // 另一側金額相反
      otherNew.setCurrency(request.currency());
      // 保持原始描述或根據規則更新
      otherNew.setDescription(otherOld.getDescription());
      otherNew.setTxId(newTxId);
      otherNew.setStatus(0);
      accountRecordRepository.save(otherNew);
    }

    log.info("Updated transaction group {} with new txId {}", oldRecord.getTxId(), newTxId);
    return saved;
  }

  /**
   * 取得所有交易紀錄的分頁資料，支援多條件查詢。
   *
   * @param accountNo 帳戶號碼 (模糊查詢)
   * @param minAmount 最小交易金額限制
   * @param pageable 分頁參數
   * @return 符合條件的交易紀錄分頁結果
   */
  @Transactional(readOnly = true)
  public org.springframework.data.domain.Page<AccountRecord> getAllTransactions(
      String accountNo, BigDecimal minAmount, org.springframework.data.domain.Pageable pageable) {
    org.springframework.data.jpa.domain.Specification<AccountRecord> spec =
        org.springframework.data.jpa.domain.Specification.where(null);

    if (accountNo != null && !accountNo.isBlank()) {
      spec =
          spec.and(
              (root, query, cb) ->
                  cb.like(cb.lower(root.get("accountNo")), "%" + accountNo.toLowerCase() + "%"));
    }

    if (minAmount != null) {
      spec = spec.and((root, query, cb) -> cb.ge(cb.abs(root.get("amount")), minAmount));
    }

    return accountRecordRepository.findAll(spec, pageable);
  }

  /**
   * 將批次匯入的交易紀錄暫存至資料庫。
   *
   * @param records 匯入的交易紀錄列表
   * @return 批次匯入代碼 (batchId)
   */
  @Transactional(rollbackFor = Exception.class)
  public String stageImport(List<AccountRecord> records) {
    if (records == null || records.isEmpty()) return null;
    String batchId = records.get(0).getBatchId();
    accountRecordRepository.saveAll(records);
    log.info("Staged {} records for batch {}", records.size(), batchId);
    return batchId;
  }

  /**
   * 提交暫存的批次匯入紀錄，使其正式生效。
   *
   * @param batchId 批次匯入代碼
   * @return 成功啟用的紀錄筆數
   * @throws IllegalArgumentException 若找不到對應的暫存紀錄
   */
  @Transactional(rollbackFor = Exception.class)
  public int commitBatch(String batchId) {
    List<AccountRecord> stagingRecords = accountRecordRepository.findByBatchIdAndStatus(batchId, 2);
    if (stagingRecords.isEmpty()) {
      throw new IllegalArgumentException("No staging records found for batch: " + batchId);
    }

    // Verify balance of transfers if needed here
    BigDecimal totalTransferBalance =
        stagingRecords.stream()
            .filter(r -> r.getDescription() != null && r.getDescription().contains("轉"))
            .map(AccountRecord::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    if (totalTransferBalance.compareTo(BigDecimal.ZERO) != 0) {
      log.warn("Transfers in batch {} do not sum to 0. Diff: {}", batchId, totalTransferBalance);
      // We don't throw exception here to allow partial commits or correction later as per Phase 3
      // IT
    }

    int count = 0;
    for (AccountRecord record : stagingRecords) {
      record.setStatus(0); // Mark Active
      count++;
    }
    accountRecordRepository.saveAll(stagingRecords);
    log.info("Committed batch {}: {} records activated", batchId, count);
    return count;
  }

  /**
   * 回滾 (刪除) 暫存的批次匯入紀錄。
   *
   * @param batchId 批次匯入代碼
   */
  @Transactional(rollbackFor = Exception.class)
  public void rollbackBatch(String batchId) {
    List<AccountRecord> stagingRecords = accountRecordRepository.findByBatchIdAndStatus(batchId, 2);
    accountRecordRepository.deleteAll(stagingRecords);
    log.info("Rolled back batch {}: deleted {} staging records", batchId, stagingRecords.size());
  }

  /**
   * 取得符合條件的所有交易紀錄列表（不分頁）。
   *
   * @param accountNo 帳戶號碼 (模糊查詢)
   * @param minAmount 最小交易金額限制
   * @return 符合條件的交易紀錄列表
   */
  @Transactional(readOnly = true)
  public List<AccountRecord> getAllTransactionsList(String accountNo, BigDecimal minAmount) {
    org.springframework.data.jpa.domain.Specification<AccountRecord> spec =
        org.springframework.data.jpa.domain.Specification.where(null);

    if (accountNo != null && !accountNo.isBlank()) {
      spec =
          spec.and(
              (root, query, cb) ->
                  cb.like(cb.lower(root.get("accountNo")), "%" + accountNo.toLowerCase() + "%"));
    }

    if (minAmount != null) {
      spec = spec.and((root, query, cb) -> cb.ge(cb.abs(root.get("amount")), minAmount));
    }

    return accountRecordRepository.findAll(spec);
  }

  /**
   * 計算特定帳戶與時間範圍內的統計數據。
   *
   * @param accountNo 帳戶號碼
   * @param startDate 開始時間
   * @param endDate 結束時間
   * @return 包含總收入與總支出的統計數據回應
   */
  @Transactional(readOnly = true)
  public com.grant.financial.dto.StatisticsResponse getStatistics(
      String accountNo, java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) {
    return accountRecordRepository.calculateStatistics(accountNo, startDate, endDate);
  }
}
