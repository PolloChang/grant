package com.grant.financial.service;

import com.grant.financial.domain.entity.AccountRecord;
import com.grant.financial.domain.entity.FinancialAccount;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelProcessingService {

  private final FinancialAccountService accountService;

  public List<AccountRecord> parseExcel(InputStream is, String batchId, String username) {
    List<FinancialAccount> userAccounts = accountService.getAccountsByUser(username);
    Map<String, String> accountNameToNoMap =
        userAccounts.stream()
            .collect(
                Collectors.toMap(FinancialAccount::getAccountName, FinancialAccount::getAccountNo));

    List<AccountRecord> records = new ArrayList<>();

    try (Workbook workbook = new XSSFWorkbook(is)) {
      Sheet sheet = workbook.getSheetAt(0);
      boolean isFirstRow = true;

      for (Row row : sheet) {
        if (isFirstRow) {
          isFirstRow = false;
          continue; // Skip header
        }

        if (row.getCell(0) == null || getCellAsString(row.getCell(0)).trim().isEmpty()) {
          continue;
        }

        String accountInput = getCellAsString(row.getCell(0));
        String account = accountNameToNoMap.getOrDefault(accountInput, accountInput);
        String currency = getCellAsString(row.getCell(1));
        if (currency.isEmpty()) currency = "TWD";
        String type = getCellAsString(row.getCell(2));
        double amountDouble = getCellAsDouble(row.getCell(5));
        String name = getCellAsString(row.getCell(8));
        String dateStr = getCellAsString(row.getCell(10));
        String timeStr = getCellAsString(row.getCell(11));

        AccountRecord record = new AccountRecord();
        record.setAccountNo(account);
        record.setCurrency(currency);
        record.setAmount(BigDecimal.valueOf(amountDouble));
        record.setDescription(name + (type.isEmpty() ? "" : " [" + type + "]"));
        record.setStatus(2); // Staging
        record.setBatchId(batchId);

        // Handle dates and times
        try {
          LocalDate date;
          if (dateStr.contains("/")) {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy/M/d"));
          } else if (dateStr.contains("-")) {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-M-d"));
          } else {
            date = LocalDate.now();
          }

          java.time.LocalTime time = java.time.LocalTime.MIN;
          if (!timeStr.isEmpty()) {
            try {
              time = java.time.LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception te) {
              log.warn("Failed to parse time string '{}'", timeStr);
            }
          }
          record.setTransactionDate(LocalDateTime.of(date, time));
        } catch (Exception e) {
          log.warn("Failed to parse date string '{}', defaulting to now.", dateStr);
          record.setTransactionDate(LocalDateTime.now());
        }

        record.setTxId("IMP-" + UUID.randomUUID().toString());
        records.add(record);
      }
    } catch (Exception e) {
      log.error("Error parsing excel file", e);
      throw new RuntimeException("Failed to parse Excel file: " + e.getMessage(), e);
    }
    return records;
  }

  private String getCellAsString(org.apache.poi.ss.usermodel.Cell cell) {
    if (cell == null) return "";
    switch (cell.getCellType()) {
      case STRING:
        return cell.getStringCellValue();
      case NUMERIC:
        if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
          return cell.getLocalDateTimeCellValue().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        }
        // Use BigDecimal to avoid scientific notation for large numbers
        return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
      case BOOLEAN:
        return String.valueOf(cell.getBooleanCellValue());
      default:
        return "";
    }
  }

  private double getCellAsDouble(org.apache.poi.ss.usermodel.Cell cell) {
    if (cell == null) return 0.0;
    switch (cell.getCellType()) {
      case NUMERIC:
        return cell.getNumericCellValue();
      case STRING:
        try {
          return Double.parseDouble(cell.getStringCellValue().replace(",", ""));
        } catch (NumberFormatException e) {
          return 0.0;
        }
      default:
        return 0.0;
    }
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
