package com.grant.financial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
    @NotBlank @Size(max = 100) String accountName,
    @NotBlank @Size(min = 3, max = 3) String currency
) {}
