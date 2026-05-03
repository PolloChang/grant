-- ============================================================
-- V6: 多角色架構遷移
-- 將 users.role (單欄位) 升級為 user_roles (JOIN TABLE)
-- 並新增對應的 Envers 審計表 user_roles_aud
-- ============================================================

-- 1. 建立多角色關聯表
CREATE TABLE user_roles (
    user_id BIGINT      NOT NULL,
    role    VARCHAR(50) NOT NULL,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 2. 將現有 users.role 欄位資料遷移至 user_roles
INSERT INTO user_roles (user_id, role)
SELECT id, role
FROM users
WHERE role IS NOT NULL AND TRIM(role) <> '';

-- 3. 建立 Envers 審計表 (方案 B: 完整審計)
CREATE TABLE user_roles_aud (
    rev     INTEGER     NOT NULL,
    revtype SMALLINT,
    user_id BIGINT      NOT NULL,
    role    VARCHAR(50) NOT NULL,
    CONSTRAINT pk_user_roles_aud PRIMARY KEY (rev, user_id, role),
    CONSTRAINT fk_user_roles_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo(rev)
);

-- 4. 移除舊的單角色欄位
ALTER TABLE users DROP COLUMN role;
