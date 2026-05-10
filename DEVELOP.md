# 開發者指南 (Developer Guide)

本文件說明如何參與 Grant 專案的開發、環境建置以及應遵循的規範。

---

## 🚀 開發者快速啟動 (Quick Start)

### 1. 環境需求
- **JDK 21**
- **PostgreSQL 14+** (開發用)
- 建議使用 IntelliJ IDEA 或 VS Code (搭配相關 Java 套件)。

### 2. 執行專案
```bash
./gradlew bootRun
```
預設入口：`http://localhost:8080`

### 3. 開發規範 (Spotless)
本專案強制執行 **Google Java Style**。在提交程式碼前，請務必執行以下指令以通過編譯檢查：
```bash
./gradlew spotlessApply
```

---

## 🛠 技術細節 (Technical Details)

- **框架**: Spring Boot 3.x, Spring Security, Spring Data JPA.
- **併發**: Java 21 Virtual Threads.
- **工具**: Querydsl, Lombok, MapStruct (if applicable).

---

## 📂 專案結構說明
- `src/main/java`: 後端核心邏輯。
- `src/main/resources/templates`: Thymeleaf 頁面模板。
- `src/main/resources/db/migration`: Flyway 資料庫遷移腳本。
- `docs/`: 存放 PRD, ADR 與各階段實作計畫。
- `tools/`: 臨時開發腳本與輔助工具。
- `.antigravity/rules/`: AI Agent 工作區規則。
