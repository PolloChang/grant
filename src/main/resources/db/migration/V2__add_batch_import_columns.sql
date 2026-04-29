ALTER TABLE account_record ADD COLUMN batch_id VARCHAR(100);
ALTER TABLE account_record ADD COLUMN transaction_date TIMESTAMP;

ALTER TABLE account_record_aud ADD COLUMN batch_id VARCHAR(100);
ALTER TABLE account_record_aud ADD COLUMN transaction_date TIMESTAMP;
