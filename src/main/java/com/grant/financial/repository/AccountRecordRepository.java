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

/** 帳戶交易紀錄資料存取介面。 提供帳戶交易紀錄的查詢、統計與鎖定功能。 */
public interface AccountRecordRepository
    extends JpaRepository<AccountRecord, Long>,
        QuerydslPredicateExecutor<AccountRecord>,
        org.springframework.data.jpa.repository.JpaSpecificationExecutor<AccountRecord> {

  /**
   * 根據外部 UID 查詢交易紀錄。
   *
   * @param uid 交易的外部 UUID
   * @return 包含交易紀錄的 Optional
   */
  Optional<AccountRecord> findByUid(UUID uid);

  /**
   * 根據帳戶號碼分頁查詢交易紀錄。
   *
   * @param accountNo 帳戶號碼
   * @param pageable 分頁參數
   * @return 交易紀錄的分頁結果
   */
  Page<AccountRecord> findByAccountNo(String accountNo, Pageable pageable);

  /**
   * 根據帳戶號碼與狀態查詢交易紀錄。
   *
   * @param accountNo 帳戶號碼
   * @param status 狀態
   * @return 交易紀錄列表
   */
  List<AccountRecord> findByAccountNoAndStatus(String accountNo, Integer status);

  /**
   * 根據帳戶號碼查詢所有交易紀錄。
   *
   * @param accountNo 帳戶號碼
   * @return 交易紀錄列表
   */
  List<AccountRecord> findByAccountNo(String accountNo);

  /**
   * 根據交易 ID 查詢交易紀錄（可能包含同一筆交易的多筆紀錄，如轉帳的轉出與轉入）。
   *
   * @param txId 交易 ID
   * @return 交易紀錄列表
   */
  List<AccountRecord> findByTxId(String txId);

  /**
   * 根據批次 ID 與狀態查詢交易紀錄。
   *
   * @param batchId 批次 ID
   * @param status 狀態
   * @return 交易紀錄列表
   */
  List<AccountRecord> findByBatchIdAndStatus(String batchId, Integer status);

  /**
   * 計算指定帳戶的可用餘額（狀態為 0 的紀錄總和）。
   *
   * @param accountNo 帳戶號碼
   * @return 總餘額，若無紀錄則回傳 0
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
   * 計算指定帳戶與時間範圍內的統計數據（總收入與總支出）。
   *
   * @param accountNo 帳戶號碼，若為 null 則計算所有帳戶
   * @param startDate 開始時間，若為 null 則不限制
   * @param endDate 結束時間，若為 null 則不限制
   * @return 統計數據回應 DTO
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
