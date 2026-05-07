package com.grant.financial.repository;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** 財務帳戶資料存取介面。 提供財務帳戶的基礎查詢與操作。 */
public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, Long> {
  /**
   * 根據所屬使用者查詢所有財務帳戶。
   *
   * @param user 所屬使用者實體
   * @return 財務帳戶列表
   */
  List<FinancialAccount> findByUser(User user);

  /**
   * 根據外部 UID 查詢財務帳戶。
   *
   * @param uid 外部 UUID
   * @return 包含財務帳戶的 Optional
   */
  Optional<FinancialAccount> findByUid(UUID uid);

  /**
   * 根據帳戶號碼查詢財務帳戶。
   *
   * @param accountNo 帳戶號碼
   * @return 包含財務帳戶的 Optional
   */
  Optional<FinancialAccount> findByAccountNo(String accountNo);

  /**
   * 分頁查詢所有財務帳戶，並一併載入關聯的使用者資料（解決 N+1 問題）。
   *
   * @param pageable 分頁參數
   * @return 包含財務帳戶的分頁結果
   */
  @org.springframework.data.jpa.repository.Query(
      "SELECT fa FROM FinancialAccount fa JOIN FETCH fa.user")
  org.springframework.data.domain.Page<FinancialAccount> findAllWithUser(
      org.springframework.data.domain.Pageable pageable);
}
