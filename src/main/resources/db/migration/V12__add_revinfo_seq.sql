-- 建立 Hibernate Envers 預設需要的 Sequence，Hibernate 6 預設的 allocationSize 通常是 50
CREATE SEQUENCE IF NOT EXISTS revinfo_seq INCREMENT BY 50;