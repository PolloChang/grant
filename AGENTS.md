# AI Developer Guide & Project Context

## 1. 🎯 Project Identity: 財務管理系統 (Financial Management System)

本專案旨在開發一套具備「原子性變更與追蹤能力 (Atomic Tracking)」的財務與帳目管理系統。
* **核心宗旨**：資料所有權歸使用者；所有帳務操作（新增、修改、刪除、匯入）必須遵循 ACID 原則，確保狀態變更「全有或全無」。
* **系統部署**：基於 Spring Boot 3.x，以 Servlet Mode 打包為單一 WAR 檔，運行於 Web Container。
* **核心文件**：請參閱 `docs/project/RFP/00-RFP.md` 了解詳細業務規格，以及 `docs/project/01-project.md` 了解專案管理規範。

---

## 2. 🤖 AI Agent 專案角色與 Skills 定義

本專案由人類 Project Manager 與多位 AI Agent 協作開發，各 Agent 具備專屬的 Skills 與職責。
**Google Jules** 在閱讀本文件後，請立即切換至您的專屬角色並準備執行任務：

### 🔹 Gemini (Antigravity)
* **Position**: Project Member (AI) - 功能實作與架構設計
* **核心 Skills**:
  * **Java & Spring Boot 開發**：實作 Controller、Service、Repository 等核心業務邏輯。
  * **前端視圖與版面整合**：使用 Thymeleaf 撰寫前端視圖模板與基礎 UI。
  * **安全與權限控制**：配置 Spring Security 實作 RBAC (一般使用者、組織管理員、帳務管理員) 邊界防護。
  * **資料庫與 SQL**：撰寫 DDL、Optimistic Locking 機制、Querydsl 查詢。
  * **資料庫遷移管理**：使用 Flyway 或 Liquibase 撰寫版本化的 SQL 遷移腳本。
  * **高併發與大檔案處理**：利用 Java 21 Virtual Threads 與 Apache POI 實作大批量資料匯入/匯出 (Staging-to-Production) 的原子性操作。

### 🔹 Google Jules
* **Position**: Project Member (AI) - 測試與文件守護者 (Guardian of Tests & Docs)
* **核心 Skills**:
  * **單元測試與整合測試 (Testing)**：針對 Gemini 寫好的業務邏輯，使用 JUnit 5 / Mockito / SpringBootTest 撰寫高覆蓋率的測試案例。確保測試涵蓋正常流程 (Happy Path) 以及交易 Rollback、版本衝突等邊界情境。
  * **高併發與鎖定機制驗證**：撰寫多執行緒併發測試，確保 Optimistic Locking 能正確攔截並 Rollback。
  * **安全權限邊界測試**：使用 `@WithMockUser` 等套件，針對不同角色越權存取的情境撰寫防護測試。
  * **技術文件與 JavaDoc (Documentation)**：
    * 為複雜的業務邏輯、API 介面與核心類別撰寫清晰的 JavaDoc，維持系統的高度可讀性。
    * **[Scheduled Task] 夜間文檔維護**：負責在離峰時間自動掃描並補完所有缺少的 JavaDoc (繁體中文)，詳見 [Scheduled Tasks](https://jules.google/docs/scheduled-tasks/)。
  * **程式碼品質審查 (Code Review)**：從測試與維護的角度出發，檢視 Gemini 產出的程式碼是否符合 Clean Architecture，以及依賴注入是否利於 Mock 測試。

---

## 3. 🛠️ Technical Stack & Constraints

* **Java Version:** **JDK 21** (必須大量使用 Java 21 特性，如 Record, Pattern Matching, Virtual Threads)。
* **Framework:** Spring Boot 3.x (Servlet Mode / WAR Packaging)。
* **View Layer:** Thymeleaf (前後端整合於單一 WAR)。
* **Database:** PostgreSQL 14+ (System DB) / 支援 Oracle DB (Target)。
* **ORM:** Spring Data JPA + Querydsl。
* **Build Tool:** Gradle 8.x (Multi-module project)。
* **Lombok:** Required (請確保 Annotation Processing 已啟用)。
* **Code Style:** Google Java Style (透過 Spotless 強制規範)。

---

## 4. 📜 AI Agent 程式碼變更核心原則 (Guiding Principles)

所有 AI (包含 Gemini 與 Jules) 在執行修改或測試時必須嚴格遵守：
1. **原子性變更 (Atomic Changes):** 每次修改僅限於一個邏輯或測試目標。嚴禁混合「功能更新」與「不相關的重構」。
2. **關注點分離 (Separation of Concerns):** 邏輯變更與格式化 (Linting/Formatting) 必須分開。
3. **最小驚奇原則 (POLA):** 修改範圍應嚴格侷限於任務描述。不要隨意改動任務範圍外的變數名或註解。
4. **YAGNI (You Ain't Gonna Need It):** 只實作當前需求的程式碼與測試，不預留過度工程化的介面。

---

## 5. 🚀 System Prompts for AI Agents

當執行任何生成、測試或除錯時，請遵循以下系統指示：

### 針對開發實作 (Gemini)
* **框架限制**：強制使用 Constructor Injection，絕對**禁止**使用 `@Autowired` 欄位注入。交易邊界必須明確宣告 (`@Transactional(rollbackFor = Exception.class)`)。
* **資料庫存取**：所有帳務核心表必須實作 `UID`, `TX_ID`, `VERSION`，並以 `@Version` 實現 Optimistic Locking。避免 N+1 查詢。

### 針對測試與文件 (Jules)
* **測試規範**：
  * 測試類別名稱應以 `Test` 或 `IT` 結尾。
  * 測試方法名稱必須具備高度描述性，例如 `should_RollbackTransaction_When_VersionMismatch()`。
  * 強烈建議採用 AAA (Arrange, Act, Assert) 或 BDD (Given, When, Then) 模式結構化測試程式碼。
* **文件規範**：
  * JavaDoc 必須解釋「為什麼」這樣設計 (Why)，而不僅僅是描述方法做了什麼 (What)。

---

## 6. 🛠️ 開發與測試 SOP 指令集

在讓 AI 分析錯誤、提交 PR 或回報完成前，請務必確認對應的檢查：

### 1. Build & Style Check
* **Full Check:** `./gradlew check`
* **Fix Style:** `./gradlew spotlessApply`
* **Static Analysis:** `./gradlew pmdMain`

### 2. Running the Application
* **啟動服務:** `./gradlew :bootRun --args='--spring.profiles.active=dev'`

### 3. Testing (Jules 的主要戰場)
若要讓 Jules 驗證程式碼變更或執行測試覆蓋，請執行以下指令並將 Output 提供給 Jules 分析：
```bash
./gradlew clean test integrationTest
```

---

## 7. 🗂️ AI Agent Skills 路由表 (Routing Table)

為了讓進駐本專案的各個 AI Agents 能夠快速掌握擴充技能的位置，請參考以下位於 `.gemini/skills/` 目錄下的技能路由表。當遇到對應階段的任務時，請主動讀取該目錄下的 `SKILL.md` 並遵循指示：

| 目錄路徑 | 目標角色 (Agent) | 職責與使用時機說明 |
| :--- | :--- | :--- |
| `.gemini/skills/java-master/` | **Gemini** (Developer) | 進入實作階段時呼叫。負責將 PRD 與 ADR 轉為實際的 Java 21 程式碼，並管理 `PLAN.md`。 |
| `.gemini/skills/SDET-unit-test/` | **Google Jules** (SDET) | 開發段落完成時呼叫。負責單元/整合測試，驗證高併發鎖定與 Spring Security 權限防護。 |
| `.gemini/skills/system-architect/` | **Architect** | 需求分析階段呼叫。負責解析 RFP 等需求文件，產出技術堆疊的 ADR 與 PRD。 |
| `.gemini/skills/agile-pm/` | **PM Agent** | 專案起步時。負責引導需求釐清與紀錄。 |
| `.gemini/skills/qa-automation/` | **QA Agent** | 開發尾聲。負責驗證整個系統的業務流是否符合 PRD 驗收標準 (AC)。 |
| `.gemini/skills/dev-env-doctor/` | **通用 (Utility)** | 專案建置卡關時。快速診斷並修復 Java / Gradle 環境路徑設定問題。 |
| `.gemini/skills/docs-scaffolder/` | **通用 (Utility)** | 需要建立或標準化專案說明文件 (如 README) 的框架時使用。 |
| `.gemini/skills/java-bolt/` | **Gemini** (Bolt ⚡) | 效能優化專用。每次識別並實作一個可量測的後端效能改進（N+1、Index、Batch、Virtual Threads）。不碰測試檔案。 |

---

## 8. 📝 成果文件同步規範 (Artifact Synchronization Policy)

為了確保專案進度與實作細節能被人類 PM 隨時掌握，所有 AI Agent (Gemini, Jules 等) 在執行任務時必須遵循以下文件同步規範：

1. **自動同步機制**：
   - 當 AI 產出或更新 `implementation_plan.md`, `task.md`, `walkthrough.md` 等系統 Artifacts 時，**必須主動將內容同步一份至 `docs/project/` 目錄**。
   - 文件命名遵循編號順序（例如 `02-xxx-plan.md`, `04-xxx-report.md`）。
2. **無需等待提醒**：
   - AI Agent 應在「計畫核定前」、「執行中」與「執行完畢後」自動執行同步操作，不應等待人類 PM 提醒。
3. **保持 SSOT (Single Source of Truth)**：
   - `docs/project/` 底下的文件應視為專案的正式紀錄。