-- ==========================================
-- 1. 修正欄位資料型態不一致
-- ==========================================
-- 原因：User.java 中的 disableReason 是 String (預設 varchar(255))，但 Prod 誤建為 text
ALTER TABLE users ALTER COLUMN disable_reason TYPE varchar(255);
ALTER TABLE users_aud ALTER COLUMN disable_reason TYPE varchar(255);

-- ==========================================
-- 2. 修正 Nullable 約束不一致
-- ==========================================
-- 原因：BaseEntity.java 中的 version 宣告為 Long 物件型態 (允許 Null)，
-- 但 Prod 中被設定為 DEFAULT 0 NOT NULL，Hibernate 驗證時會報錯。
ALTER TABLE account_record ALTER COLUMN "version" DROP DEFAULT, ALTER COLUMN "version" DROP NOT NULL;
ALTER TABLE financial_account ALTER COLUMN "version" DROP DEFAULT, ALTER COLUMN "version" DROP NOT NULL;
ALTER TABLE users ALTER COLUMN "version" DROP DEFAULT, ALTER COLUMN "version" DROP NOT NULL;

-- ==========================================
-- 3. 修正 Envers 稽核表 (_aud) 的複合主鍵順序
-- ==========================================
-- 原因：Hibernate 6 Envers 預設的複合主鍵順序是 (rev, id)，但 Prod 目前建成了 (id, rev)
ALTER TABLE account_record_aud DROP CONSTRAINT IF EXISTS account_record_aud_pkey;
ALTER TABLE account_record_aud ADD CONSTRAINT account_record_aud_pkey PRIMARY KEY (rev, id);

ALTER TABLE financial_account_aud DROP CONSTRAINT IF EXISTS financial_account_aud_pkey;
ALTER TABLE financial_account_aud ADD CONSTRAINT financial_account_aud_pkey PRIMARY KEY (rev, id);

ALTER TABLE users_aud DROP CONSTRAINT IF EXISTS users_aud_pkey;
ALTER TABLE users_aud ADD CONSTRAINT users_aud_pkey PRIMARY KEY (rev, id);

-- ==========================================
-- 4. 清理歷史遺留與多餘的欄位
-- ==========================================
-- 角色已經正規化拆分到 user_roles 表，users_aud 不應再保留 role 欄位
ALTER TABLE users_aud DROP COLUMN IF EXISTS "role";

-- Hibernate 6 Envers 預設不對 @Version 欄位進行稽核追蹤，清理以保持與 Dev 完全一致
ALTER TABLE account_record_aud DROP COLUMN IF EXISTS "version";
ALTER TABLE financial_account_aud DROP COLUMN IF EXISTS "version";
ALTER TABLE users_aud DROP COLUMN IF EXISTS "version";