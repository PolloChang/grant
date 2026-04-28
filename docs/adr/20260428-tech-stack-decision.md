# ADR: 核心技術框架決策

## 1. 背景 (Context)
- 新開發的財務管理系統需支援高併發的批次匯入，且必須確保帳務資料的極致一致性與原子性 (ACID 追蹤)。
- 專案佈署環境限制為簡單佈署模式，需打包為單一 WAR 檔運行於傳統 Servlet Container (如 Tomcat)。

## 2. 決策 (Decision)
我們決定採用以下技術堆疊：
- **程式語言**: Java 21 (LTS)。
- **後端框架**: Spring Boot 3.x (Servlet Mode / WAR Packaging)。
- **安全防護**: Spring Security (處理 RBAC 角色與權限管理)。
- **資料庫與 ORM**: PostgreSQL 14+ (支援 Oracle DB 切換) 搭配 Spring Data JPA + Querydsl。
- **資料庫遷移**: Flyway (負責版本化管理資料表結構變更)。
- **系統日誌**: SLF4J + Logback (搭配 Lombok `@Slf4j` 處理全域系統操作與 ACID 軌跡追蹤)。
- **視圖層**: Thymeleaf。
- **併發處理**: Java 21 Virtual Threads。
- **Excel 處理**: Apache POI (負責 Excel 檔案的匯出與匯入解析)。

## 3. 考量與後果 (Consequences)
- **優點**: 
  - **效能**: Virtual Threads 能大幅提升處理 xlsx 解析與大批量資料庫寫入時的 I/O 併發效能，且不會耗盡與阻塞 Servlet Container (Tomcat) 的執行緒。
  - **佈署便利性**: Thymeleaf 搭配 WAR 打包，實現真正的單一檔案佈署，且無需處理跨網域 (CORS) 問題，對簡單佈署環境非常友善。
  - **原子性保證**: Spring Data JPA 結合 `@Version` 能輕易實作 Optimistic Locking，配合 `@Transactional` 確保了系統要求的核心原子性與版本衝突防護。
- **缺點/妥協**:
  - **耦合度**: 前後端未完全分離 (SSR)。未來若要提供獨立的 SPA 前端 (如 React/Vue) 或 Mobile App 時，需額外抽取並開發純 RESTful API 介面。
