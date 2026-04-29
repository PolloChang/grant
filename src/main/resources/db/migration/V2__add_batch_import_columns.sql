ALTER TABLE account_record ADD COLUMN IF NOT EXISTS batch_id VARCHAR(100);
ALTER TABLE account_record ADD COLUMN IF NOT EXISTS transaction_date TIMESTAMP;

ALTER TABLE account_record_aud ADD COLUMN IF NOT EXISTS batch_id VARCHAR(100);
ALTER TABLE account_record_aud ADD COLUMN IF NOT EXISTS transaction_date TIMESTAMP;
