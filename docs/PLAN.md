# 財務管理系統 - 開發計畫 (Developer Plan)

## Phase 1: 專案基礎建設與資料庫骨架
1. **專案初始化**：
   - 初始化 Gradle 8.x 專案。
   - 配置 `build.gradle` 依賴：Spring Boot 3.x Web, Spring Security, Spring Data JPA, Querydsl, PostgreSQL Driver, Flyway, Lombok, Thymeleaf。
   - 配置 Spotless 插件，強制執行 Google Java Style。
2. **核心架構配置**：
   - 設定 Spring Profiles 環境隔離配置：
     - `application.yml`: 共通設定 (如啟動 Virtual Threads)。
     - `application-dev.yml`: 開發環境 (開發用 DB 連線、Log 級別)。
     - `application-test.yml`: 測試環境 (隔離測試資料庫配置)。
     - `application-prod.yml`: 正式環境 (正式 DB 與連線池優化配置)。
   - 配置系統日誌框架 (SLF4J + `logback-spring.xml`)，記錄核心交易與原子性軌跡。
   - 建立 `SpringBootServletInitializer` 以支援 WAR 打包機制。
3. **基礎領域模型 (Entity) 與遷移檔**：
   - 建立抽象的 `BaseEntity` 或實作具有 `UID` (UUID), `TX_ID`, `VERSION` (@Version) 以及 `STATUS` 等核心欄位的資料庫結構。
   - 配置 Optimistic Locking 的例外攔截與重試機制準備。
   - 建立 Flyway 首版 SQL 遷移檔 (`V1__init_schema.sql`)。

## Phase 2: 業務邏輯實作 (核心 CRUD)
1. 實作「不可變」的帳務寫入邏輯 (Repository & Service)。
2. 實作修改與刪除的「沖銷 (Reversal) / 反向操作」邏輯，確保舊記錄的完整保留。
3. 實作轉帳服務 (`link_id` 強制綁定，保證雙邊事務的一致性與回滾機制)。

## Phase 3: 原子性資料匯入與 Excel 匯出 (Staging & Export)
1. 實作 Excel 檔案解析與生成功能 (強制使用 Apache POI 處理匯入與匯出)。
2. 實作暫存表 (Staging) 批次寫入與業務校驗邏輯 (`batch_id` 綁定)。
3. 實作正式表的「原子提交 (Atomic Commit)」與「撤銷 (Rollback by batch_id)」機制。
4. 實作財務資料匯出為 xlsx 格式之 API 服務。

## Phase 4: 安全與代碼品質優化 (SAST Remediation)
1. **日誌注入防禦**：
   - 實作全域 `CRLFConverter` 過濾換行符號。
   - 在 `TransactionService` 中加入 `sanitize()` 顯式過濾用戶輸入。
2. **封裝性強化**：
   - 修改 `User` 實體，回傳 `unmodifiableSet` 防止內部狀態外洩。
3. **代碼品質提升**：
   - 修正 `GlobalExceptionHandler` 中未使用的參數。

---
*附註：後續所有的單元測試 (Unit Tests)、整合測試與 JavaDoc，將委派給測試與文件守護者 **Google Jules** 負責執行與驗證。*
