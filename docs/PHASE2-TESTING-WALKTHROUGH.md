# Phase 2 測試總結：原子性修改與邊界防護

作為 **Google Jules (SDET)**，我已完成 Phase 2 核心邏輯「原子性交易修改 (Atomic Update)」的完整測試套件實作與驗證。

## 1. 測試核心目標
驗證財務系統在執行修改操作時，是否能嚴格遵守：
- **ACID 原則**：沖銷舊紀錄與建立新紀錄必須在同一個交易中原子化完成。
- **樂觀鎖定 (Optimistic Locking)**：防止高併發下的覆蓋問題。
- **業務邊界**：防止非法修改（如修改已沖銷紀錄或多方轉帳紀錄）。

## 2. 實作變更
### 測試程式碼
- **[MODIFY] `TransactionServiceTest.java`**: 新增 4 個 Service 層單元測試。
- **[NEW] `TransactionControllerTest.java`**: 新增 4 個 API 層整合測試。

### 測試規格與報告
- **[NEW] `docs/project/03-update-testing-spec.md`**: 定義測試情境與預期行為。
- **[NEW] `docs/project/04-update-testing-report.md`**: 紀錄詳細執行結果與發現。

## 3. 測試驗證結果
執行 `./gradlew test` 結果如下：
- **Service 層**：成功驗證 `UID` 查無紀錄、版本不一致、狀態不符、關聯交易鎖定等邊界條件。
- **API 層**：成功驗證 DTO 參數校驗（金額正數）、異常狀態碼映射（409 Conflict）、安全防護（401 Unauthorized）。

## 4. 下一步建議
- 針對 `transfer` 邏輯撰寫更複雜的原子性驗證。
- 引入 `Testcontainers` 進行真實 PostgreSQL 環境的整合測試，驗證 `Flyway` 與 `Envers` 的實際運作。
