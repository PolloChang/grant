package com.grant.financial.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Integration tests for {@link BaseEntity} covering JPA Auditing, Optimistic Locking, and Hibernate
 * Envers history tracking.
 *
 * <p>Why no class-level {@code @Transactional}:
 *
 * <ul>
 *   <li>Optimistic Locking requires two <em>separate</em> committed transactions to produce a
 *       version conflict. A single shared transaction would share the same first-level cache and
 *       never trigger the lock.
 *   <li>Hibernate Envers writes audit rows only <em>after</em> a transaction commits. A
 *       {@code @Transactional} test always rolls back, so Envers would never see any revisions.
 * </ul>
 *
 * <p>Data isolation is achieved via {@code @AfterEach} cleanup instead.
 */
@SpringBootTest
@ActiveProfiles("test")
class BaseEntityAuditTest {

  @Autowired private TestAccountEntityRepository testAccountEntityRepository;

  @PersistenceContext private EntityManager entityManager;

  @Autowired private TransactionTemplate transactionTemplate;

  @AfterEach
  void tearDown() {
    transactionTemplate.executeWithoutResult(status -> testAccountEntityRepository.deleteAll());
  }

  @Test
  @WithMockUser(username = "testUser")
  void should_GenerateUidAndSetAuditFields_When_EntitySaved() {
    // Arrange & Act: save inside a committed transaction
    Long savedId =
        transactionTemplate.execute(
            status -> {
              TestAccountEntity entity = new TestAccountEntity();
              entity.setAccountName("Initial Account");
              return testAccountEntityRepository.saveAndFlush(entity).getId();
            });

    // Assert: re-read in a new transaction
    transactionTemplate.executeWithoutResult(
        status -> {
          TestAccountEntity found = testAccountEntityRepository.findById(savedId).orElseThrow();
          assertThat(found.getUid()).isNotNull();
          assertThat(found.getCreatedBy()).isEqualTo("testUser");
          assertThat(found.getCreatedDate()).isNotNull();
          assertThat(found.getVersion()).isEqualTo(0L);
        });
  }

  @Test
  @WithMockUser(username = "testUser")
  void should_IncrementVersion_When_EntityUpdated() {
    // Arrange: save
    Long savedId =
        transactionTemplate.execute(
            status -> {
              TestAccountEntity entity = new TestAccountEntity();
              entity.setAccountName("Initial Account");
              return testAccountEntityRepository.saveAndFlush(entity).getId();
            });

    // Act: update in a second committed transaction
    transactionTemplate.executeWithoutResult(
        status -> {
          TestAccountEntity found = testAccountEntityRepository.findById(savedId).orElseThrow();
          found.setAccountName("Updated Account");
          testAccountEntityRepository.saveAndFlush(found);
        });

    // Assert: version must be 1 after one update
    transactionTemplate.executeWithoutResult(
        status -> {
          TestAccountEntity updated = testAccountEntityRepository.findById(savedId).orElseThrow();
          assertThat(updated.getVersion()).isEqualTo(1L);
          assertThat(updated.getLastModifiedBy()).isEqualTo("testUser");
          assertThat(updated.getLastModifiedDate()).isNotNull();
        });
  }

  /**
   * Verifies that a stale-state update (simulating a concurrent write) throws {@link
   * ObjectOptimisticLockingFailureException}.
   *
   * <p>Why two transactions: Both "sessions" read the entity at version 0. Tx-1 commits its update
   * (version becomes 1). When Tx-2 attempts to update against version 0, the WHERE clause {@code
   * id=? AND version=0} matches 0 rows and Hibernate raises the locking exception.
   */
  @Test
  @WithMockUser(username = "testUser")
  void should_ThrowOptimisticLockException_When_ConcurrentUpdate() {
    // Arrange: persist entity, capture its id and initial version
    Long savedId =
        transactionTemplate.execute(
            status -> {
              TestAccountEntity entity = new TestAccountEntity();
              entity.setAccountName("Initial Account");
              return testAccountEntityRepository.saveAndFlush(entity).getId();
            });

    // Simulate Tx-1: read + update → commits, bumps version to 1
    transactionTemplate.executeWithoutResult(
        status -> {
          TestAccountEntity tx1 = testAccountEntityRepository.findById(savedId).orElseThrow();
          tx1.setAccountName("Tx1 Update");
          testAccountEntityRepository.saveAndFlush(tx1);
        });

    // Simulate Tx-2: read the stale version-0 entity, then attempt an update in a new tx
    // We must detach the stale snapshot from any current persistence context first.
    final TestAccountEntity staleEntity =
        transactionTemplate.execute(
            status -> {
              // Fetch inside a tx so JPA populates the proxy, but we'll use it outside.
              TestAccountEntity e = testAccountEntityRepository.findById(savedId).orElseThrow();
              // Force load all fields while still in session
              e.getAccountName();
              status.setRollbackOnly(); // don't commit a second "update" here
              return e;
            });

    // Manually set the stale version (version=0) to simulate a concurrent session
    assert staleEntity != null;
    staleEntity.setVersion(0L);
    staleEntity.setAccountName("Tx2 Update");

    // Act & Assert: persisting a stale version must fail
    assertThrows(
        ObjectOptimisticLockingFailureException.class,
        () ->
            transactionTemplate.executeWithoutResult(
                status -> testAccountEntityRepository.saveAndFlush(staleEntity)));
  }

  /**
   * Verifies that Hibernate Envers records at least two revisions (INSERT + UPDATE) for the audited
   * entity.
   *
   * <p>Why no {@code @Transactional} on the test method: Envers flushes audit rows to {@code *_AUD}
   * tables only upon transaction commit. If the test itself is transactional and rolls back, the
   * audit tables are never written and {@code AuditReader} will return an empty list.
   */
  @Test
  @WithMockUser(username = "testUser")
  void should_TrackHistory_When_EntityUpdated() {
    // Arrange: first committed transaction → revision 1
    Long savedId =
        transactionTemplate.execute(
            status -> {
              TestAccountEntity entity = new TestAccountEntity();
              entity.setAccountName("Initial Account");
              return testAccountEntityRepository.saveAndFlush(entity).getId();
            });

    // Act: second committed transaction → revision 2
    transactionTemplate.executeWithoutResult(
        status -> {
          TestAccountEntity found = testAccountEntityRepository.findById(savedId).orElseThrow();
          found.setAccountName("Updated Account");
          testAccountEntityRepository.saveAndFlush(found);
        });

    // Assert: Envers must have at least 2 revisions
    transactionTemplate.executeWithoutResult(
        status -> {
          AuditReader auditReader = AuditReaderFactory.get(entityManager);
          List<Number> revisions = auditReader.getRevisions(TestAccountEntity.class, savedId);

          assertThat(revisions).hasSizeGreaterThanOrEqualTo(2);

          TestAccountEntity rev1 =
              auditReader.find(TestAccountEntity.class, savedId, revisions.get(0));
          assertThat(rev1.getAccountName()).isEqualTo("Initial Account");

          TestAccountEntity rev2 =
              auditReader.find(TestAccountEntity.class, savedId, revisions.get(1));
          assertThat(rev2.getAccountName()).isEqualTo("Updated Account");
        });
  }
}
