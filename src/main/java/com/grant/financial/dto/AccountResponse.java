package com.grant.financial.dto;

import java.util.UUID;

/**
 * 帳戶回應 DTO。 用於回傳使用者的帳戶基本資訊。
 *
 * @param uid 帳戶的外部 UUID 識別碼
 * @param accountNo 帳戶號碼
 * @param accountName 帳戶名稱
 * @param currency 帳戶幣別
 * @param status 帳戶狀態
 */
public record AccountResponse(
    UUID uid, String accountNo, String accountName, String currency, Integer status) {}
