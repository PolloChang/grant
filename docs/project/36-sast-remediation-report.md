# SAST 安全掃描修復報告 (CodeQL)

## 1. 概述
本文件紀錄了針對 CodeQL SAST 掃描發現的安全漏洞與代碼品質議題所進行的修復工作。本次修復聚焦於「日誌安全」、「封裝性優化」與「代碼品質」三大面向。

## 2. 修復內容摘要

### A. 日誌偽造/注入 (Log Injection)
*   **議題類型**：CWE-117 (Improper Output Neutralization for Logs)
*   **風險等級**：高 (High)
*   **受影響檔案**：`TransactionService.java`
*   **修復策略 (雙重防禦)**：
    1.  **全域防禦 (Infrastructure Level)**：
        *   新增 `com.grant.financial.infrastructure.logging.CRLFConverter`。
        *   修改 `logback-spring.xml`，將日誌輸出模式改為 `%crlf(%m)`，自動將所有日誌內容中的 `\n` 與 `\r` 替換為底線 `_`。
    2.  **局部過濾 (Code Level)**：
        *   在 `TransactionService.java` 中引入 `sanitize()` 助手方法。
        *   對所有來自 `TransactionRequest` 或外部輸入的欄位（AccountNo, Currency, TxId）在記錄 Log 前進行顯式過濾，以滿足 CodeQL 的靜態資料流追蹤要求。

### B. 內部表示外洩 (Exposing Internal Representation)
*   **議題類型**：CWE-485 (Insufficient Encapsulation)
*   **風險等級**：中 (Medium)
*   **受影響檔案**：`User.java`
*   **修復策略**：
    *   覆寫 `getRoles()` 方法，回傳 `java.util.Collections.unmodifiableSet(roles)`。
    *   確保外部呼叫者無法繞過 Setter 或業務邏輯直接操作實體內部的集合引用，強化權限模型的完整性。

### C. 未使用參數 (Unused Parameter)
*   **議題類型**：Code Quality / Maintainability
*   **風險等級**：低 (Low)
*   **受影響檔案**：`GlobalExceptionHandler.java`
*   **修復策略**：
    *   在 `handleOptimisticLockingFailure` 方法中加入 `log.warn("Optimistic locking failure: {}", ex.getMessage())`。
    *   利用原本未使用的 `ex` 參數紀錄併發衝突的技術細節，提升系統維運的觀測能力。

## 3. 驗證與測試
*   **編譯驗證**：已執行 `./gradlew classes` 通過。
*   **代碼審查**：確認所有修復均符合 Spring Boot 與金融系統的安全規範。
*   **後續建議**：建議在 CI 流程中整合 CodeQL 掃描，確保持續交付的安全性。

---
**報告日期**：2026-05-04
**執行人**：Gemini CLI Agent
