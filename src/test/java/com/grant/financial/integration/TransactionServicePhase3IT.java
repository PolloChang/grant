package com.grant.financial.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.repository.AccountRecordRepository;
import com.grant.financial.service.TransactionService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
public class TransactionServicePhase3IT {

  @Autowired private TransactionService transactionService;
  @Autowired private AccountRecordRepository accountRecordRepository;

  @Test
  @Transactional
  void should_CommitBatchAtomically() {
    // Arrange
    String batchId = "BATCH-" + UUID.randomUUID();
    List<AccountRecord> records = new ArrayList<>();
    
    AccountRecord r1 = new AccountRecord();
    r1.setAccountNo("ACC-IT-1");
    r1.setAmount(new BigDecimal("1000.00"));
    r1.setCurrency("TWD");
    r1.setStatus(2); // Staging
    r1.setBatchId(batchId);
    r1.setTxId("IMP-1");
    records.add(r1);

    AccountRecord r2 = new AccountRecord();
    r2.setAccountNo("ACC-IT-1");
    r2.setAmount(new BigDecimal("-200.00"));
    r2.setCurrency("TWD");
    r2.setStatus(2); // Staging
    r2.setBatchId(batchId);
    r2.setTxId("IMP-2");
    records.add(r2);

    transactionService.stageImport(records);
    
    // Act
    int committedCount = transactionService.commitBatch(batchId);
    
    // Assert
    assertEquals(2, committedCount);
    List<AccountRecord> activeRecords = accountRecordRepository.findByBatchIdAndStatus(batchId, 0);
    assertEquals(2, activeRecords.size());
    
    // Verify balance calculation works with these committed records
    BigDecimal balance = transactionService.getBalance("ACC-IT-1");
    assertEquals(0, new BigDecimal("800.00").compareTo(balance));
  }

  @Test
  @Transactional
  void should_RollbackBatch_WhenRequested() {
    // Arrange
    String batchId = "BATCH-RB-" + UUID.randomUUID();
    AccountRecord r1 = new AccountRecord();
    r1.setAccountNo("ACC-RB");
    r1.setAmount(new BigDecimal("500.00"));
    r1.setCurrency("TWD");
    r1.setStatus(2);
    r1.setBatchId(batchId);
    r1.setTxId("IMP-RB");
    
    transactionService.stageImport(List.of(r1));
    
    // Act
    transactionService.rollbackBatch(batchId);
    
    // Assert
    List<AccountRecord> staged = accountRecordRepository.findByBatchIdAndStatus(batchId, 2);
    assertTrue(staged.isEmpty());
  }

  @Test
  @Transactional
  void should_ThrowException_OnUnbalancedTransfers() {
    // Arrange
    String batchId = "BATCH-UNBALANCED-" + UUID.randomUUID();
    AccountRecord r1 = new AccountRecord();
    r1.setAccountNo("ACC-1");
    r1.setAmount(new BigDecimal("1000.00"));
    r1.setDescription("轉入 Salary");
    r1.setCurrency("TWD");
    r1.setStatus(2);
    r1.setBatchId(batchId);
    r1.setTxId("IMP-UB-1");
    
    transactionService.stageImport(List.of(r1));
    
    // Act & Assert (Should throw exception to enforce atomicity)
    assertThrows(IllegalStateException.class, () -> transactionService.commitBatch(batchId));
  }

  @Test
  @Transactional
  void should_ThrowException_WhenNoStagingRecordsFound() {
    assertThrows(IllegalArgumentException.class, () -> transactionService.commitBatch("NON-EXISTENT-BATCH"));
  }
}
