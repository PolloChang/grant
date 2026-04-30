package com.grant.financial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ExcelProcessingServiceTest {

  @Mock
  private FinancialAccountService accountService;

  @InjectMocks
  private ExcelProcessingService excelProcessingService;

  @Test
  void should_ParseValidExcel_WithCorrectMappings() throws Exception {
    // Arrange
    FinancialAccount account = new FinancialAccount();
    account.setAccountName("我的存款帳戶");
    account.setAccountNo("ACC123");

    when(accountService.getAccountsByUser("testUser")).thenReturn(Collections.singletonList(account));

    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet();
      // Header row
      Row header = sheet.createRow(0);
      header.createCell(0).setCellValue("Account");
      header.createCell(1).setCellValue("Currency");
      header.createCell(2).setCellValue("Amount");
      header.createCell(3).setCellValue("Description");
      header.createCell(4).setCellValue("Date");

      // Data row
      Row row = sheet.createRow(1);
      row.createCell(0).setCellValue("我的存款帳戶"); // Should map to ACC123
      row.createCell(1).setCellValue("USD");
      row.createCell(2).setCellValue(1500.50);
      row.createCell(3).setCellValue("Freelance");
      row.createCell(4).setCellValue("2024/1/15");

      workbook.write(bos);
    }
    ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
    String batchId = "B001";

    // Act
    List<AccountRecord> records = excelProcessingService.parseExcel(bis, batchId, "testUser");

    // Assert
    assertEquals(1, records.size());
    AccountRecord record = records.get(0);
    assertEquals("ACC123", record.getAccountNo());
    assertEquals("USD", record.getCurrency());
    assertEquals(0, new BigDecimal("1500.50").compareTo(record.getAmount()));
    assertEquals("Freelance", record.getDescription());
    assertEquals(2, record.getStatus()); // Staging
    assertEquals(batchId, record.getBatchId());
    assertNotNull(record.getTransactionDate());
    assertEquals(2024, record.getTransactionDate().getYear());
    assertEquals(1, record.getTransactionDate().getMonthValue());
    assertEquals(15, record.getTransactionDate().getDayOfMonth());
    assertEquals(0, record.getTransactionDate().getHour());
    assertEquals(0, record.getTransactionDate().getMinute());

    verify(accountService, times(1)).getAccountsByUser("testUser");
  }

  @Test
  void should_HandleMalformedDate_ByFallingBackToNow() throws Exception {
    // Arrange
    when(accountService.getAccountsByUser("testUser")).thenReturn(Collections.emptyList());

    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet();
      sheet.createRow(0); // Header
      Row row = sheet.createRow(1);
      row.createCell(0).setCellValue("ACC123");
      row.createCell(1).setCellValue("TWD");
      row.createCell(2).setCellValue(500.0);
      row.createCell(3).setCellValue("Desc");
      row.createCell(4).setCellValue("INVALID-DATE");

      workbook.write(bos);
    }
    ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());

    // Act
    List<AccountRecord> records = excelProcessingService.parseExcel(bis, "B002", "testUser");

    // Assert
    assertEquals(1, records.size());
    assertNotNull(records.get(0).getTransactionDate());
    // Should have parsed without throwing exception
  }

  @Test
  void should_ThrowException_OnInvalidFile() {
    // Arrange
    when(accountService.getAccountsByUser("testUser")).thenReturn(Collections.emptyList());
    ByteArrayInputStream bis = new ByteArrayInputStream("Not an excel file".getBytes());

    // Act & Assert
    assertThrows(RuntimeException.class, () -> excelProcessingService.parseExcel(bis, "B-ERR", "testUser"));
  }

  @Test
  void should_ExportExcel_Successfully() throws Exception {
    // Arrange
    AccountRecord record = new AccountRecord();
    record.setAccountNo("ACC789");
    record.setCurrency("EUR");
    record.setAmount(new BigDecimal("99.99"));
    record.setDescription("Export Test");

    // Act
    byte[] excelBytes = excelProcessingService.exportExcel(List.of(record));

    // Assert
    assertNotNull(excelBytes);
    assertTrue(excelBytes.length > 0);

    try (ByteArrayInputStream bis = new ByteArrayInputStream(excelBytes);
         Workbook workbook = new XSSFWorkbook(bis)) {

      Sheet sheet = workbook.getSheetAt(0);
      assertEquals("Transactions", sheet.getSheetName());

      // Check Header
      Row header = sheet.getRow(0);
      assertEquals("Account", header.getCell(0).getStringCellValue());
      assertEquals("Currency", header.getCell(1).getStringCellValue());
      assertEquals("Amount", header.getCell(2).getStringCellValue());
      assertEquals("Description", header.getCell(3).getStringCellValue());
      assertEquals("Date", header.getCell(4).getStringCellValue());

      // Check Data
      Row dataRow = sheet.getRow(1);
      assertEquals("ACC789", dataRow.getCell(0).getStringCellValue());
      assertEquals("EUR", dataRow.getCell(1).getStringCellValue());
      assertEquals(99.99, dataRow.getCell(2).getNumericCellValue(), 0.001);
      assertEquals("Export Test", dataRow.getCell(3).getStringCellValue());
    }
  }
}
