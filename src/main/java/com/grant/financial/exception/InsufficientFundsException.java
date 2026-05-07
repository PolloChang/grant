package com.grant.financial.exception;

/** 資金不足例外。 當進行提款或轉帳操作時，若帳戶餘額不足則拋出此例外。 */
public class InsufficientFundsException extends RuntimeException {
  /**
   * 建構資金不足例外。
   *
   * @param message 例外詳細訊息
   */
  public InsufficientFundsException(String message) {
    super(message);
  }
}
