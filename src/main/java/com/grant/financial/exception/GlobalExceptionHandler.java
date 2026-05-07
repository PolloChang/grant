package com.grant.financial.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/** 全域例外處理器。 負責攔截系統拋出的特定例外並轉換為適當的 HTTP 回應格式。 */
@ControllerAdvice
public class GlobalExceptionHandler {

  /**
   * 處理樂觀鎖定失敗的例外。 當偵測到高併發寫入衝突時觸發，回傳 409 Conflict 狀態碼。
   *
   * @param ex 樂觀鎖定失敗例外
   * @return 包含錯誤代碼與訊息的 ResponseEntity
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
   * 處理資金不足的例外。 當嘗試進行提款或轉帳但餘額不足時觸發，回傳 400 Bad Request 狀態碼。
   *
   * @param ex 資金不足例外
   * @return 包含錯誤代碼與訊息的 ResponseEntity
   */
  @ExceptionHandler(InsufficientFundsException.class)
  public ResponseEntity<Map<String, String>> handleInsufficientFunds(
      InsufficientFundsException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Insufficient Funds", "message", ex.getMessage()));
  }

  /**
   * 處理無效參數的例外。 當輸入的請求參數不符合預期或資料不存在時觸發，回傳 400 Bad Request 狀態碼。
   *
   * @param ex 無效參數例外
   * @return 包含錯誤代碼與訊息的 ResponseEntity
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Invalid Request", "message", ex.getMessage()));
  }

  /**
   * 處理交易沖銷失敗的例外。 當嘗試沖銷已處理過或狀態不允許的交易時觸發，回傳 400 Bad Request 狀態碼。
   *
   * @param ex 交易沖銷例外
   * @return 包含錯誤代碼與訊息的 ResponseEntity
   */
  @ExceptionHandler(TransactionReversalException.class)
  public ResponseEntity<Map<String, String>> handleTransactionReversal(
      TransactionReversalException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", "Reversal Failed", "message", ex.getMessage()));
  }
}
