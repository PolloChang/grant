package com.grant.financial.repository;

import com.grant.financial.domain.entity.AccountRecord;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

public interface AccountRecordRepository
    extends JpaRepository<AccountRecord, Long>, QuerydslPredicateExecutor<AccountRecord> {

  List<AccountRecord> findByAccountNoAndStatus(String accountNo, Integer status);

  List<AccountRecord> findByTxId(String txId);

  @Query(
      "SELECT COALESCE(SUM(ar.amount), 0) FROM AccountRecord ar WHERE ar.accountNo = :accountNo AND ar.status = 0")
  BigDecimal calculateBalance(@Param("accountNo") String accountNo);
}
