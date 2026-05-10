package com.grant.financial.repository;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** 介面說明。 */
public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, Long> {
  /**
   * 方法說明。
   *
   * @param user 參數 user
   * @return 傳回 List<FinancialAccount>
   */
  List<FinancialAccount> findByUser(User user);

  /**
   * 方法說明。
   *
   * @param uid 參數 uid
   * @return 傳回 Optional<FinancialAccount>
   */
  Optional<FinancialAccount> findByUid(UUID uid);

  /**
   * 方法說明。
   *
   * @param accountNo 參數 accountNo
   * @return 傳回 Optional<FinancialAccount>
   */
  Optional<FinancialAccount> findByAccountNo(String accountNo);

  /**
   * 方法說明。
   *
   * @param pageable 參數 pageable
   * @return 傳回 org.springframework.data.domain.Page<FinancialAccount>
   */
  @org.springframework.data.jpa.repository.Query(
      "SELECT fa FROM FinancialAccount fa JOIN FETCH fa.user")
  org.springframework.data.domain.Page<FinancialAccount> findAllWithUser(
      org.springframework.data.domain.Pageable pageable);
}
