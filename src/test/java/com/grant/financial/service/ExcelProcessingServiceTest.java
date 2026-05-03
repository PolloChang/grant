package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grant.financial.domain.entity.AccountRecord;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ExcelProcessingServiceTest {

  private ExcelProcessingService excelProcessingService;

  @BeforeEach
  void setUp() {
    FinancialAccountService mockAccountService = mock(FinancialAccountService.class);
    when(mockAccountService.getAccountsByUser(org.mockito.ArgumentMatchers.anyString()))
        .thenReturn(Collections.emptyList());
    excelProcessingService = new ExcelProcessingService(mockAccountService);
  }

  @Test
  void should_ParseValidExcel_WithCorrectMappings() throws Exception {
    // Arrange
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet();
      // Header row
      Row header = sheet.createRow(0);
      header.createCell(0).setCellValue("帳號");
      header.createCell(1).setCellValue("幣別");
      header.createCell(2).setCellValue("類別");
      header.createCell(5).setCellValue("金額");
      header.createCell(8).setCellValue("名稱");
      header.createCell(10).setCellValue("日期");
      header.createCell(11).setCellValue("時間");

      // Data row
      Row row = sheet.createRow(1);
      row.createCell(0).setCellValue("ACC123"); // Account (index 0)
      row.createCell(1).setCellValue("USD"); // Currency (index 1)
      row.createCell(2).setCellValue("收入"); // Type (index 2)
      row.createCell(5).setCellValue(1500.50); // Amount (index 5)
      row.createCell(8).setCellValue("Freelance"); // Name (index 8)
      row.createCell(10).setCellValue("2024/1/15"); // Date (index 10)
      row.createCell(11).setCellValue("09:45"); // Time (index 11)

      workbook.write(bos);
    }
    ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
    String batchId = "B001";

    // Act
    List<AccountRecord> records = excelProcessingService.parseExcel(bis, batchId, "testuser");

    // Assert
    assertEquals(1, records.size());
    AccountRecord record = records.get(0);
    assertEquals("ACC123", record.getAccountNo());
    assertEquals("USD", record.getCurrency());
    assertEquals(0, new BigDecimal("1500.50").compareTo(record.getAmount()));
    assertEquals("Freelance [收入]", record.getDescription());
    assertEquals(2, record.getStatus()); // Staging
    assertEquals(batchId, record.getBatchId());
    assertNotNull(record.getTransactionDate());
    assertEquals(2024, record.getTransactionDate().getYear());
    assertEquals(1, record.getTransactionDate().getMonthValue());
    assertEquals(15, record.getTransactionDate().getDayOfMonth());
    assertEquals(9, record.getTransactionDate().getHour());
    assertEquals(45, record.getTransactionDate().getMinute());
  }

  @Test
  void should_HandleMalformedDate_ByFallingBackToNow() throws Exception {
    // Arrange
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet();
      sheet.createRow(0); // Header
      Row row = sheet.createRow(1);
      row.createCell(0).setCellValue("ACC123");
      row.createCell(5).setCellValue(500.0);
      row.createCell(10).setCellValue("INVALID-DATE");

      workbook.write(bos);
    }
    ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());

    // Act
    List<AccountRecord> records = excelProcessingService.parseExcel(bis, "B002", "testuser");

    // Assert
    assertEquals(1, records.size());
    assertNotNull(records.get(0).getTransactionDate());
    // Should have parsed without throwing exception
  }

  @Test
  void should_ThrowException_OnInvalidFile() {
    // Arrange
    ByteArrayInputStream bis = new ByteArrayInputStream("Not an excel file".getBytes());

    // Act & Assert
    assertThrows(
        RuntimeException.class, () -> excelProcessingService.parseExcel(bis, "B-ERR", "testuser"));
  }
}
