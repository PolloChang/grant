# Phase 1 開發總結

我們已經成功將原本的 CLI 專案徹底重構，轉型為完整的 **Spring Boot 3.4.0 WAR** 財務系統企業級骨架！

以下是本階段的核心完成事項：

## 1. 專案建置與工具升級
- [x] 覆寫 `build.gradle`，完整引入 Spring Web, Spring Security, Data JPA, Querydsl, Flyway, PostgreSQL, Apache POI 等依賴。
- [x] 引入 `hibernate-envers` 啟動資料庫歷史版本的終極防護標準。
- [x] 配置 `com.diffplug.spotless` 插件，確保後續的程式碼都會自動排版為 Google Java Style。
- [x] 建立 `settings.gradle` 設定專案名稱為 `grant-financial-system`。

## 2. 環境與日誌配置
- [x] 新增 `application.yml` 強制啟用 Java 21 **Virtual Threads** 處理後續的高併發。
- [x] 新增 `dev`, `test`, `prod` 三大環境的設定隔離檔。
- [x] 配置 `logback-spring.xml` 讓系統自動將交易與稽核軌跡以滾動式 (Rolling) 切分為不同的 Log 檔案。

## 3. 領域模型與資料庫雙重防護
- [x] 新增 **`BaseEntity`**，完美結合 GORM 概念 (`id`, `version`) 與 RFP 的業務原子性需求 (`uid`, `txId`, `status`)。
- [x] 開啟 JPA Auditing 機制，實現 **Stampable** (`@CreatedBy`, `@LastModifiedDate`)。
- [x] 標記 `@Audited` 啟動 Envers 歷史追蹤。
- [x] 手寫完成第一版 Flyway 遷移檔 (`V1__init_schema.sql`)，建立好 `users`、`account_record` 以及它們專屬的審計表 (`revinfo`, `users_aud`, `account_record_aud`)。

> [!TIP]
> 專案已經成功通過 `./gradlew spotlessApply` 與 `./gradlew build -x test` 的編譯測試，並且將 Java 21 與 Gradle 的執行環境也成功串接起來。
