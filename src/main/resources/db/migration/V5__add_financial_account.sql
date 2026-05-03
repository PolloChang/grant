-- Table: financial_account
CREATE TABLE financial_account (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    uid UUID NOT NULL UNIQUE,
    tx_id VARCHAR(100),
    status INT NOT NULL DEFAULT 0,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    
    account_no VARCHAR(50) NOT NULL UNIQUE,
    account_name VARCHAR(100) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    user_id BIGINT NOT NULL,
    
    CONSTRAINT fk_financial_account_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Audit Table: financial_account_aud
CREATE TABLE financial_account_aud (
    id BIGINT NOT NULL,
    rev INTEGER NOT NULL,
    revtype SMALLINT,
    
    version BIGINT,
    uid UUID,
    tx_id VARCHAR(100),
    status INT,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    
    account_no VARCHAR(50),
    account_name VARCHAR(100),
    currency VARCHAR(3),
    user_id BIGINT,
    
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_financial_account_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo(rev)
);
