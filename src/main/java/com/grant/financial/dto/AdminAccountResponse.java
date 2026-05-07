package com.grant.financial.dto;

import java.util.UUID;

/**
 * 管理員視角的帳戶回應 DTO。 用於管理員查詢所有帳戶時，回傳帳戶資訊及擁有者的使用者名稱。
 *
 * @param uid 帳戶的外部 UUID 識別碼
 * @param accountNo 帳戶號碼
 * @param accountName 帳戶名稱
 * @param currency 帳戶幣別
 * @param status 帳戶狀態
 * @param ownerUsername 帳戶擁有者的登入名稱
 */
public record AdminAccountResponse(
    UUID uid,
    String accountNo,
    String accountName,
    String currency,
    Integer status,
    String ownerUsername) {}
