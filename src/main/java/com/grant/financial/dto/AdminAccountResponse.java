package com.grant.financial.dto;

import java.util.UUID;

/** 紀錄說明。 */
public record AdminAccountResponse(
    UUID uid,
    String accountNo,
    String accountName,
    String currency,
    Integer status,
    String ownerUsername) {}
