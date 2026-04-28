# 系統開發標準作業流程規劃

根據 `docs/WORKFLOW.md` 規範的 Agent 協作開發流程，本計畫將依序推進各階段的標準程序。目前 PM Agent 已經提供了詳細的 `00-RFP.md`，我們將從第二階段開始執行。

## 階段 2：需求與架構確認 (Architect Agent 角色)

我將根據 `00-RFP.md` 的內容，將其轉換為標準的 PRD 與 ADR 文件以符合流程規範。

### docs/prd/20260428-financial-system-core.md
*   **目標**：產出標準的產品需求文件 (PRD)。
*   **內容**：涵蓋背景目標、使用者故事 (一般使用者、帳務管理員、組織管理員)、以及核心記帳操作 (新增、修改、刪除、匯入) 的驗收標準 (AC)。

### docs/adr/20260428-tech-stack-decision.md
*   **目標**：產出架構決策紀錄 (ADR)。
*   **內容**：記錄採用 Java 21 (Virtual Threads)、Spring Boot 3.x (Servlet WAR)、Thymeleaf 以及 PostgreSQL (Optimistic Locking) 等技術選型的背景、決策理由與優缺點。

---

## 階段 3：程式開發前置 (Developer Agent 角色)

在架構文件完成後，我會立刻產出開發計畫，作為我們實際寫 Code 的藍圖。

### docs/PLAN.md
*   **內容**：撰寫首輪的開發計畫 (Phase 1)，主要包含：
    1.  初始化 Gradle Multi-module 或單一模組專案結構。
    2.  配置 Spring Boot Application 啟動類別與設定檔。
    3.  建立基礎 Entity 結構 (包含 `UID`, `TX_ID`, `VERSION`) 與資料庫連線設定。
