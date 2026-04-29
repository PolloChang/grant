package com.grant.financial.dto;

import java.util.UUID;

public record AccountResponse(
    UUID uid,
    String accountNo,
    String accountName,
    String currency,
    Integer status
) {}
