package com.grant.financial.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BaseEntityAuditTest {

    @Autowired
    private TestAccountEntityRepository testAccountEntityRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        testAccountEntityRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "testUser")
    void should_GenerateUidAndSetAuditFields_When_EntitySaved() {
        // Arrange
        TestAccountEntity entity = new TestAccountEntity();
        entity.setAccountName("Initial Account");

        // Act
        TestAccountEntity savedEntity = testAccountEntityRepository.saveAndFlush(entity);
        entityManager.clear();

        // Assert
        TestAccountEntity foundEntity = testAccountEntityRepository.findById(savedEntity.getId()).orElseThrow();
        assertThat(foundEntity.getUid()).isNotNull();
        assertThat(foundEntity.getCreatedBy()).isEqualTo("testUser");
        assertThat(foundEntity.getCreatedDate()).isNotNull();
        assertThat(foundEntity.getVersion()).isEqualTo(0L);
    }

    @Test
    @WithMockUser(username = "testUser")
    void should_IncrementVersion_When_EntityUpdated() {
        // Arrange
        TestAccountEntity entity = new TestAccountEntity();
        entity.setAccountName("Initial Account");
        TestAccountEntity savedEntity = testAccountEntityRepository.saveAndFlush(entity);
        entityManager.clear();

        // Act
        TestAccountEntity foundEntity = testAccountEntityRepository.findById(savedEntity.getId()).orElseThrow();
        foundEntity.setAccountName("Updated Account");
        testAccountEntityRepository.saveAndFlush(foundEntity);
        entityManager.clear();

        // Assert
        TestAccountEntity updatedEntity = testAccountEntityRepository.findById(savedEntity.getId()).orElseThrow();
        assertThat(updatedEntity.getVersion()).isEqualTo(1L);
        assertThat(updatedEntity.getLastModifiedBy()).isEqualTo("testUser");
        assertThat(updatedEntity.getLastModifiedDate()).isNotNull();
    }

    @Test
    @WithMockUser(username = "testUser")
    void should_ThrowOptimisticLockException_When_ConcurrentUpdate() {
        // Arrange
        TestAccountEntity entity = new TestAccountEntity();
        entity.setAccountName("Initial Account");
        TestAccountEntity savedEntity = testAccountEntityRepository.saveAndFlush(entity);
        entityManager.clear();

        TestAccountEntity tx1Entity = testAccountEntityRepository.findById(savedEntity.getId()).orElseThrow();
        TestAccountEntity tx2Entity = testAccountEntityRepository.findById(savedEntity.getId()).orElseThrow();

        // Act & Assert
        tx1Entity.setAccountName("Tx1 Update");
        testAccountEntityRepository.saveAndFlush(tx1Entity);

        tx2Entity.setAccountName("Tx2 Update");
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> testAccountEntityRepository.saveAndFlush(tx2Entity));
    }

    @Test
    @WithMockUser(username = "testUser")
    void should_TrackHistory_When_EntityUpdated() {
        // Arrange
        TestAccountEntity entity = new TestAccountEntity();
        entity.setAccountName("Initial Account");
        TestAccountEntity savedEntity = testAccountEntityRepository.saveAndFlush(entity);
        entityManager.clear();

        // Act
        TestAccountEntity foundEntity = testAccountEntityRepository.findById(savedEntity.getId()).orElseThrow();
        foundEntity.setAccountName("Updated Account");
        testAccountEntityRepository.saveAndFlush(foundEntity);
        entityManager.clear();

        // Assert
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        List<Number> revisions = auditReader.getRevisions(TestAccountEntity.class, savedEntity.getId());

        // We expect at least 2 revisions: insertion and update
        assertThat(revisions).hasSizeGreaterThanOrEqualTo(2);

        TestAccountEntity rev1 = auditReader.find(TestAccountEntity.class, savedEntity.getId(), revisions.get(0));
        assertThat(rev1.getAccountName()).isEqualTo("Initial Account");

        TestAccountEntity rev2 = auditReader.find(TestAccountEntity.class, savedEntity.getId(), revisions.get(1));
        assertThat(rev2.getAccountName()).isEqualTo("Updated Account");
    }
}
