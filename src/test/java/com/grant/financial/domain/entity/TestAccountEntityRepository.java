package com.grant.financial.domain.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestAccountEntityRepository extends JpaRepository<TestAccountEntity, Long> {
}
