package com.grant.financial.dto;

import java.util.UUID;

/**
 * 代表 AdminAccountResponse 的資料傳輸物件。
 *
 * @param uid uid 參數
 * @param accountNo accountNo 參數
 * @param accountName accountName 參數
 * @param currency currency 參數
 * @param status status 參數
 * @param ownerUsername ownerUsername 參數
 */
public record AdminAccountResponse(
    UUID uid,
    String accountNo,
    String accountName,
    String currency,
    Integer status,
    String ownerUsername) {}
