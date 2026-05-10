package com.grant.financial.exception;

/** 類別說明。 */
public class InsufficientFundsException extends RuntimeException {
  /**
   * 建構子說明。
   *
   * @param message 參數 message
   */
  public InsufficientFundsException(String message) {
    super(message);
  }
}
