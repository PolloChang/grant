ALTER TABLE users ADD COLUMN batch_id varchar(100);
ALTER TABLE users ADD COLUMN transaction_date timestamp;
ALTER TABLE users_aud ADD COLUMN batch_id varchar(100);
ALTER TABLE users_aud ADD COLUMN transaction_date timestamp;