package com.grant.financial.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
    UUID uid,
    String txId,
    String accountNo,
    BigDecimal amount,
    String currency,
    String description,
    Integer status,
    LocalDateTime createdDate) {}
