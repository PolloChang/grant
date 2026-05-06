package com.grant.financial.repository;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 提供 FinancialAccountRepository 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, Long> {
  /**
   * 執行 findByUser 操作。
   *
   * @param user 相關的 user 參數
   * @return 傳回執行結果 (List<FinancialAccount>)
   */
  List<FinancialAccount> findByUser(User user);

  /**
   * 執行 findByUid 操作。
   *
   * @param uid 相關的 uid 參數
   * @return 傳回執行結果 (Optional<FinancialAccount>)
   */
  Optional<FinancialAccount> findByUid(UUID uid);

  /**
   * 執行 findByAccountNo 操作。
   *
   * @param accountNo 相關的 accountNo 參數
   * @return 傳回執行結果 (Optional<FinancialAccount>)
   */
  Optional<FinancialAccount> findByAccountNo(String accountNo);

  /**
   * 執行 findAllWithUser 操作。
   *
   * @param pageable 相關的 pageable 參數
   * @return 傳回執行結果 (org.springframework.data.domain.Page<FinancialAccount>)
   */
  @org.springframework.data.jpa.repository.Query(
      "SELECT fa FROM FinancialAccount fa JOIN FETCH fa.user")
  org.springframework.data.domain.Page<FinancialAccount> findAllWithUser(
      org.springframework.data.domain.Pageable pageable);
}
