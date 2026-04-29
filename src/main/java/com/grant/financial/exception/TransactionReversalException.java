package com.grant.financial.exception;

public class TransactionReversalException extends RuntimeException {
  public TransactionReversalException(String message) {
    super(message);
  }
}
