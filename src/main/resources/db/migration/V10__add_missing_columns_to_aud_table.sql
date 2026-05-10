-- 補齊稽核表的 batch_id 欄位
ALTER TABLE financial_account_aud ADD COLUMN batch_id VARCHAR(255);

-- 如果您剛剛也有把 transaction_date 加到主表，這裡也要一併補上
ALTER TABLE financial_account_aud ADD COLUMN transaction_date TIMESTAMP;