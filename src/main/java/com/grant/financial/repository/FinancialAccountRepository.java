package com.grant.financial.repository;

import com.grant.financial.domain.entity.FinancialAccount;
import com.grant.financial.domain.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, Long> {
  List<FinancialAccount> findByUser(User user);

  Optional<FinancialAccount> findByUid(UUID uid);

  Optional<FinancialAccount> findByAccountNo(String accountNo);

  @org.springframework.data.jpa.repository.Query(
      "SELECT fa FROM FinancialAccount fa JOIN FETCH fa.user")
  org.springframework.data.domain.Page<FinancialAccount> findAllWithUser(
      org.springframework.data.domain.Pageable pageable);
}
