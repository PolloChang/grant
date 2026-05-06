package com.grant.financial.repository;

import com.grant.financial.domain.entity.AccountRecord;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

/**
 * 提供 AccountRecordRepository 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
public interface AccountRecordRepository
    extends JpaRepository<AccountRecord, Long>,
        QuerydslPredicateExecutor<AccountRecord>,
        org.springframework.data.jpa.repository.JpaSpecificationExecutor<AccountRecord> {

  /**
   * 執行 findByUid 操作。
   *
   * @param uid 相關的 uid 參數
   * @return 傳回執行結果 (Optional<AccountRecord>)
   */
  Optional<AccountRecord> findByUid(UUID uid);

  /**
   * 執行 findByAccountNo 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @param pageable 相關的 pageable 參數
   * @return 傳回執行結果 (Page<AccountRecord>)
   */
  Page<AccountRecord> findByAccountNo(String accountNo, Pageable pageable);

  /**
   * 執行 findByAccountNoAndStatus 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @param status 相關的 status 參數
   * @return 傳回執行結果 (List<AccountRecord>)
   */
  List<AccountRecord> findByAccountNoAndStatus(String accountNo, Integer status);

  /**
   * 執行 findByAccountNo 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @return 傳回執行結果 (List<AccountRecord>)
   */
  List<AccountRecord> findByAccountNo(String accountNo);

  /**
   * 執行 findByTxId 操作。
   *
   * @param txId 相關的 txId 參數
   * @return 傳回執行結果 (List<AccountRecord>)
   */
  List<AccountRecord> findByTxId(String txId);

  /**
   * 執行 findByBatchIdAndStatus 操作。
   *
   * @param batchId 相關的 batchId 參數
   * @param status 相關的 status 參數
   * @return 傳回執行結果 (List<AccountRecord>)
   */
  List<AccountRecord> findByBatchIdAndStatus(String batchId, Integer status);

  /**
   * 執行 calculateBalance 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @return 傳回執行結果 (BigDecimal)
   */
  @Query(
      "SELECT COALESCE(SUM(ar.amount), 0) FROM AccountRecord ar WHERE ar.accountNo = :accountNo AND ar.status = 0")
  BigDecimal calculateBalance(@Param("accountNo") String accountNo);

  /**
   * 在計算餘額前，先對指定帳號的所有 active 紀錄取得資料庫行鎖（Pessimistic Write）。
   *
   * <p>為什麼使用 Native SQL：JPQL 聚合查詢（SUM）不支援直接套用 {@code FOR UPDATE}， 因此採用兩步驟策略：先以此方法鎖定所有相關資料列，再呼叫
   * calculateBalance() 計算總和。 兩個呼叫必須在同一個 {@code @Transactional} 交易邊界內執行，鎖才會在整個操作期間持續有效。
   */
  @Query(
      value =
          "SELECT * FROM account_record WHERE account_no = :accountNo AND status = 0 FOR UPDATE",
      nativeQuery = true)
  List<AccountRecord> lockActiveRecordsByAccountNo(@Param("accountNo") String accountNo);

  /**
   * 執行 calculateStatistics 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @param startDate 相關的 startDate 參數
   * @param endDate 相關的 endDate 參數
   * @return 傳回 com.grant.financial.dto.StatisticsResponse 結果
   */
  @Query(
      "SELECT new com.grant.financial.dto.StatisticsResponse("
          + "COALESCE(SUM(CASE WHEN ar.amount > 0 THEN ar.amount ELSE 0 END), 0), "
          + "COALESCE(SUM(CASE WHEN ar.amount < 0 THEN ABS(ar.amount) ELSE 0 END), 0)) "
          + "FROM AccountRecord ar "
          + "WHERE ar.status = 0 "
          + "AND (:accountNo IS NULL OR ar.accountNo = :accountNo) "
          + "AND (cast(:startDate as java.time.LocalDateTime) IS NULL OR ar.transactionDate >= :startDate) "
          + "AND (cast(:endDate as java.time.LocalDateTime) IS NULL OR ar.transactionDate <= :endDate)")
  com.grant.financial.dto.StatisticsResponse calculateStatistics(
      @Param("accountNo") String accountNo,
      @Param("startDate") java.time.LocalDateTime startDate,
      @Param("endDate") java.time.LocalDateTime endDate);
}
