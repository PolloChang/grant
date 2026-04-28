# Phase 1: 專案基礎建設與資料庫骨架

根據 `docs/PLAN.md` 的規劃，我們即將展開第一階段的實作。這個階段的目標是將您的環境從一個舊的 CLI 專案骨架，徹底翻新並配置為符合企業級標準的 WAR 檔佈署架構，為後續的 ACID 業務邏輯鋪好路。

## 架構決策重點
1. **Package 命名**：使用 `com.grant.financial`。
2. **資料表設計 (GORM 概念)**：全面導入 GORM 的核心概念 (`id`, `version`)。
3. **終極審計防護 (Hibernate Envers + JPA Auditing)**：完美對應 Grails 的 Stampable + Auditable。不但標記當前修改者，更自動把每一筆資料的所有「歷史版本」與「舊值」備份到 `_AUD` 歷史表中。

---

## 預計執行變更 (Proposed Changes)

### 1. 專案建置與依賴 (Build Tools)

#### [MODIFY] build.gradle
- 移除不需要的舊依賴（例如 Picocli）。
- 加入 `id 'war'` plugin，並配置 `providedRuntime` 的 Tomcat 依賴。
- 補齊核心套件：Spring Boot Web, Security, Data JPA, Querydsl 5.x, PostgreSQL Driver, Flyway, Lombok, Thymeleaf, Apache POI。
- **[新增]** 加入 `org.hibernate.orm:hibernate-envers` 啟用自動歷史審計軌跡。
- 內建 `com.diffplug.spotless` plugin 的 Google Java Style 排版設定。

#### [NEW] settings.gradle
- 初始化專案名稱設定 `rootProject.name = 'grant-financial-system'`。

### 2. 環境與日誌配置 (Profiles & Logging)

#### [NEW] src/main/resources/application.yml
- 定義共通設定，包含強制啟用 Java 21 Virtual Threads (`spring.threads.virtual.enabled=true`)。

#### [NEW] src/main/resources/application-dev.yml
#### [NEW] src/main/resources/application-test.yml
#### [NEW] src/main/resources/application-prod.yml
- 分別設定 Database 連線與 JPA 屬性（Prod 中嚴格關閉 ddl-auto）。

#### [NEW] src/main/resources/logback-spring.xml
- 設置 SLF4J + Logback，將 Log 切分為 Console 輸出與滾動式 File 輸出。

### 3. Java 進入點與領域模型 (Core Architecture)

#### [NEW] src/main/java/com/grant/financial/GrantApplication.java
- Spring Boot 的啟動點，實作 `SpringBootServletInitializer`。

#### [NEW] src/main/java/com/grant/financial/config/JpaAuditingConfig.java
- 配置 `@EnableJpaAuditing` 啟動實體戳記 (Stampable) 機制。
- 實作 `AuditorAware<String>` 結合 Spring Security 抓取當前登入者帳號。

#### [NEW] src/main/java/com/grant/financial/domain/entity/BaseEntity.java
- 建立 `@MappedSuperclass`，並標記 **`@Audited`** (讓所有繼承它的 Entity 自動開啟歷史版本追蹤)。
- 啟用 JPA 實體監聽器：`@EntityListeners(AuditingEntityListener.class)`。
- 欄位包含：
  - `id`, `version`, `uid`, `txId`, `status`
  - `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate` (Stampable 欄位)

#### [NEW] src/main/resources/db/migration/V1__init_schema.sql
- 第一版的 Flyway SQL 腳本，除了建立 `users` 與 `account_record`，還會自動為其建立對應的**歷史表**：
  - **`revinfo`** (Envers 共用的歷史版本控制總表)
  - **`users_aud`** (使用者修改歷史)
  - **`account_record_aud`** (帳務修改歷史)

## 驗證計畫 (Verification Plan)

實作完成後，我將執行以下驗證：
1. `./gradlew clean build`：確認依賴無衝突，WAR 檔成功產出。
2. `./gradlew spotlessApply`：確保程式碼排版符合 Google 規範。
3. 確認 Flyway 遷移檔能正確建立業務表與 `_AUD` 歷史表。
