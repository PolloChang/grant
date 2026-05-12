package com.grant.financial.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler exceptionHandler;

  @BeforeEach
  void setUp() {
    exceptionHandler = new GlobalExceptionHandler();
  }

  @Test
  void should_ReturnConflict_When_OptimisticLockingFailureExceptionThrown() {
    // Arrange
    ObjectOptimisticLockingFailureException ex =
        mock(ObjectOptimisticLockingFailureException.class);
    when(ex.getMessage()).thenReturn("Test optimistic locking failure");

    // Act
    ResponseEntity<Map<String, String>> response =
        exceptionHandler.handleOptimisticLockingFailure(ex);

    // Assert
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("error")).isEqualTo("Concurrent Update Detected");
    assertThat(response.getBody().get("message")).isEqualTo("系統偵測到高併發寫入衝突，為確保財務正確性，此交易已被拒絕，請重新操作。");
  }

  @Test
  void should_ReturnBadRequest_When_InsufficientFundsExceptionThrown() {
    // Arrange
    InsufficientFundsException ex = new InsufficientFundsException("Account balance is too low");

    // Act
    ResponseEntity<Map<String, String>> response = exceptionHandler.handleInsufficientFunds(ex);

    // Assert
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("error")).isEqualTo("Insufficient Funds");
    assertThat(response.getBody().get("message")).isEqualTo("Account balance is too low");
  }

  @Test
  void should_ReturnBadRequest_When_IllegalArgumentExceptionThrown() {
    // Arrange
    IllegalArgumentException ex = new IllegalArgumentException("Invalid input argument");

    // Act
    ResponseEntity<Map<String, String>> response = exceptionHandler.handleIllegalArgument(ex);

    // Assert
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("error")).isEqualTo("Invalid Request");
    assertThat(response.getBody().get("message")).isEqualTo("Invalid input argument");
  }

  @Test
  void should_ReturnBadRequest_When_TransactionReversalExceptionThrown() {
    // Arrange
    TransactionReversalException ex =
        new TransactionReversalException("Failed to reverse transaction");

    // Act
    ResponseEntity<Map<String, String>> response = exceptionHandler.handleTransactionReversal(ex);

    // Assert
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("error")).isEqualTo("Reversal Failed");
    assertThat(response.getBody().get("message")).isEqualTo("Failed to reverse transaction");
  }
}
