package com.grant.financial.exception;

import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/** 類別說明。 */
=======
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

  /**
   * 方法說明。
   *
   * @param ex 參數 ex
   * @return 傳回 ResponseEntity<Map<String, String>>
   */
  @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
  public ResponseEntity<Map<String, String>> handleOptimisticLockingFailure(
      ObjectOptimisticLockingFailureException ex) {
    log.warn("Optimistic locking failure: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(
            Map.of(
                "error", "Concurrent Update Detected",
                "message", "系統偵測到高併發寫入衝突，為確保財務正確性，此交易已被拒絕，請重新操作。"));
  }

  /**
   * 方法說明。
   *
   * @param ex 參數 ex
   * @return 傳回 ResponseEntity<Map<String, String>>
   */
  @ExceptionHandler(InsufficientFundsException.class)
  public ResponseEntity<Map<String, String>> handleInsufficientFunds(
      InsufficientFundsException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Insufficient Funds", "message", ex.getMessage()));
  }

  /**
   * 方法說明。
   *
   * @param ex 參數 ex
   * @return 傳回 ResponseEntity<Map<String, String>>
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Invalid Request", "message", ex.getMessage()));
  }

  /**
   * 方法說明。
   *
   * @param ex 參數 ex
   * @return 傳回 ResponseEntity<Map<String, String>>
   */
  @ExceptionHandler(TransactionReversalException.class)
  public ResponseEntity<Map<String, String>> handleTransactionReversal(
      TransactionReversalException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Reversal Failed", "message", ex.getMessage()));
  }
}
