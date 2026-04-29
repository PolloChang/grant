package com.grant.financial.service;

import com.grant.financial.domain.entity.AccountRecord;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ExcelProcessingService {

  public List<AccountRecord> parseExcel(InputStream is, String batchId) {
    List<AccountRecord> records = new ArrayList<>();
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy/M/d");
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:m");

    try (Workbook workbook = new XSSFWorkbook(is)) {
      Sheet sheet = workbook.getSheetAt(0);
      boolean isFirstRow = true;

      for (Row row : sheet) {
        if (isFirstRow) {
          isFirstRow = false;
          continue; // Skip header
        }

        if (row.getCell(0) == null) continue;

        String account = row.getCell(0).getStringCellValue();
        String currency = row.getCell(1) != null ? row.getCell(1).getStringCellValue() : "TWD";
        String type = row.getCell(2) != null ? row.getCell(2).getStringCellValue() : "";
        double amountDouble = row.getCell(5).getNumericCellValue();

        String name = row.getCell(8) != null ? row.getCell(8).getStringCellValue() : "";
        String dateStr = row.getCell(10) != null ? row.getCell(10).getStringCellValue() : "";
        String timeStr = row.getCell(11) != null ? row.getCell(11).getStringCellValue() : "00:00";

        AccountRecord record = new AccountRecord();
        record.setAccountNo(account);
        record.setCurrency(currency);
        record.setAmount(BigDecimal.valueOf(amountDouble));
        record.setDescription(name + " [" + type + "]");
        record.setStatus(2); // Staging
        record.setBatchId(batchId);

        // Handle dates
        try {
          LocalDate date = LocalDate.parse(dateStr, dateFormatter);
          LocalTime time = LocalTime.parse(timeStr, timeFormatter);
          record.setTransactionDate(LocalDateTime.of(date, time));
        } catch (Exception e) {
          record.setTransactionDate(LocalDateTime.now());
        }

        // For simplicity in Phase 3, we auto generate txId per row
        // In full MOZE implementation, we would pair "轉出" and "轉入" with the same txId
        record.setTxId("IMP-" + UUID.randomUUID().toString());

        records.add(record);
      }
    } catch (Exception e) {
      log.error("Error parsing excel file", e);
      throw new RuntimeException("Failed to parse Excel file", e);
    }
    return records;
  }

  public byte[] exportExcel(List<AccountRecord> records) {
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Transactions");
      Row header = sheet.createRow(0);
      header.createCell(0).setCellValue("Account");
      header.createCell(1).setCellValue("Currency");
      header.createCell(2).setCellValue("Amount");
      header.createCell(3).setCellValue("Description");
      header.createCell(4).setCellValue("Date");

      int rowNum = 1;
      for (AccountRecord record : records) {
        Row row = sheet.createRow(rowNum++);
        row.createCell(0).setCellValue(record.getAccountNo());
        row.createCell(1).setCellValue(record.getCurrency());
        row.createCell(2).setCellValue(record.getAmount().doubleValue());
        row.createCell(3).setCellValue(record.getDescription());
        row.createCell(4)
            .setCellValue(
                record.getTransactionDate() != null ? record.getTransactionDate().toString() : "");
      }

      java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
      workbook.write(bos);
      return bos.toByteArray();
    } catch (Exception e) {
      log.error("Error exporting excel file", e);
      throw new RuntimeException("Failed to export Excel file", e);
    }
  }
}
