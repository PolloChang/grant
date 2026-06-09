package com.grant.financial.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

  private MockMvc mockMvc;

  @RestController
  @RequestMapping("/test")
  static class TestController {

    @GetMapping("/optimistic-locking")
    public void throwOptimisticLocking() {
      throw new ObjectOptimisticLockingFailureException("Entity", "Identifier");
    }

    @GetMapping("/insufficient-funds")
    public void throwInsufficientFunds() {
      throw new InsufficientFundsException("Account has insufficient funds");
    }

    @GetMapping("/illegal-argument")
    public void throwIllegalArgument() {
      throw new IllegalArgumentException("Invalid input argument");
    }

    @GetMapping("/transaction-reversal")
    public void throwTransactionReversal() {
      throw new TransactionReversalException("Failed to reverse transaction");
    }
  }

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  @Test
  void should_ReturnConflictStatus_When_ObjectOptimisticLockingFailureExceptionThrown()
      throws Exception {
    mockMvc
        .perform(get("/test/optimistic-locking"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error").value("Concurrent Update Detected"))
        .andExpect(jsonPath("$.message").value("系統偵測到高併發寫入衝突，為確保財務正確性，此交易已被拒絕，請重新操作。"));
  }

  @Test
  void should_ReturnBadRequestStatus_When_InsufficientFundsExceptionThrown() throws Exception {
    mockMvc
        .perform(get("/test/insufficient-funds"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Insufficient Funds"))
        .andExpect(jsonPath("$.message").value("Account has insufficient funds"));
  }

  @Test
  void should_ReturnBadRequestStatus_When_IllegalArgumentExceptionThrown() throws Exception {
    mockMvc
        .perform(get("/test/illegal-argument"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Invalid Request"))
        .andExpect(jsonPath("$.message").value("Invalid input argument"));
  }

  @Test
  void should_ReturnBadRequestStatus_When_TransactionReversalExceptionThrown() throws Exception {
    mockMvc
        .perform(get("/test/transaction-reversal"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Reversal Failed"))
        .andExpect(jsonPath("$.message").value("Failed to reverse transaction"));
  }
}
