package com.grant.financial.exception;

/**
 * 提供 TransactionReversalException 的核心功能。
 *
 * <p>此類別負責處理相關的業務邏輯或資料定義。
 */
public class TransactionReversalException extends RuntimeException {
  /**
   * 建構一個新的 TransactionReversalException 實例。
   *
   * @param message 相關的 message 參數
   */
  public TransactionReversalException(String message) {
    super(message);
  }
}
