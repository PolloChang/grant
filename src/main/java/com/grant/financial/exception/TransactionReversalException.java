package com.grant.financial.exception;

/** 交易沖銷例外。 當嘗試沖銷不允許或已沖銷的交易時拋出此例外。 */
public class TransactionReversalException extends RuntimeException {
  /**
   * 建構交易沖銷例外。
   *
   * @param message 例外詳細訊息
   */
  public TransactionReversalException(String message) {
    super(message);
  }
}
