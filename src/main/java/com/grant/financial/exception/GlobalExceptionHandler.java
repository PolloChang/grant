package com.grant.financial.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 提供 GlobalExceptionHandler 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

  /**
   * 執行 handleOptimisticLockingFailure 操作。
   *
   * @param ex 相關的 ex 參數
   * @return 傳回執行結果 (ResponseEntity<Map<String, String>>)
   */
  @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
  public ResponseEntity<Map<String, String>> handleOptimisticLockingFailure(
      ObjectOptimisticLockingFailureException ex) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(
            Map.of(
                "error", "Concurrent Update Detected",
                "message", "系統偵測到高併發寫入衝突，為確保財務正確性，此交易已被拒絕，請重新操作。"));
  }

  /**
   * 執行 handleInsufficientFunds 操作。
   *
   * @param ex 相關的 ex 參數
   * @return 傳回執行結果 (ResponseEntity<Map<String, String>>)
   */
  @ExceptionHandler(InsufficientFundsException.class)
  public ResponseEntity<Map<String, String>> handleInsufficientFunds(
      InsufficientFundsException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Insufficient Funds", "message", ex.getMessage()));
  }

  /**
   * 執行 handleIllegalArgument 操作。
   *
   * @param ex 相關的 ex 參數
   * @return 傳回執行結果 (ResponseEntity<Map<String, String>>)
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Invalid Request", "message", ex.getMessage()));
  }

  /**
   * 執行 handleTransactionReversal 操作。
   *
   * @param ex 相關的 ex 參數
   * @return 傳回執行結果 (ResponseEntity<Map<String, String>>)
   */
  @ExceptionHandler(TransactionReversalException.class)
  public ResponseEntity<Map<String, String>> handleTransactionReversal(
      TransactionReversalException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Reversal Failed", "message", ex.getMessage()));
  }
}
