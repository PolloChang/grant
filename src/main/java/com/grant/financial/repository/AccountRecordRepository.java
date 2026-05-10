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

/** 介面說明。 */
public interface AccountRecordRepository
    extends JpaRepository<AccountRecord, Long>,
        QuerydslPredicateExecutor<AccountRecord>,
        org.springframework.data.jpa.repository.JpaSpecificationExecutor<AccountRecord> {

  /**
   * 方法說明。
   *
   * @param uid 參數 uid
   * @return 傳回 Optional<AccountRecord>
   */
  Optional<AccountRecord> findByUid(UUID uid);

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param pageable 參數 pageable
   * @return 傳回 Page<AccountRecord>
   */
  Page<AccountRecord> findByAccountNo(String accountNo, Pageable pageable);

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param status 參數 status
   * @return 傳回 List<AccountRecord>
   */
  List<AccountRecord> findByAccountNoAndStatus(String accountNo, Integer status);

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @return 傳回 List<AccountRecord>
   */
  List<AccountRecord> findByAccountNo(String accountNo);

  /**
   * 方法說明。
   *
   * @param txId 參數 txId
   * @return 傳回 List<AccountRecord>
   */
  List<AccountRecord> findByTxId(String txId);

  /**
   * 方法說明。
   *
   * @param batchId 參數 batchId
   * @param status 參數 status
   * @return 傳回 List<AccountRecord>
   */
  List<AccountRecord> findByBatchIdAndStatus(String batchId, Integer status);

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @return 傳回 BigDecimal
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
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @param startDate 參數 startDate
   * @param endDate 參數 endDate
   * @return 傳回 com.grant.financial.dto.StatisticsResponse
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
