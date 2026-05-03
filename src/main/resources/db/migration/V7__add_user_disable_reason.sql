-- V7: 新增使用者停用原因欄位
-- 遵循原子性變更原則，僅新增必要欄位

ALTER TABLE users ADD COLUMN disable_reason TEXT;
ALTER TABLE users_aud ADD COLUMN disable_reason TEXT;
