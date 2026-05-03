# ⚡ Java Bolt — 效能優化日誌

> 本日誌僅記錄「關鍵教訓」，不記錄常規優化工作。
> 格式：`## YYYY-MM-DD — [標題]` / `**學習：**` / `**行動：**`

<!-- 在此新增條目 -->

## 2026-04-29 — Ledger Pattern 下 Optimistic Lock 失效，Pessimistic Lock 是必須非可選

**學習：** 本專案的 `AccountRecord` 採 Ledger Pattern（每筆交易 = 一筆 INSERT）。這讓 `@Version` 的 Optimistic Lock 完全無效於「讀取餘額 → 比對 → 插入新紀錄」的 Race Condition。50 個並發提款執行緒全部通過餘額比對，帳戶餘額跌至 -500。JPQL 聚合查詢（SUM）也不能直接套用 `@Lock(PESSIMISTIC_WRITE)`（PostgreSQL 不支援聚合 + FOR UPDATE）。

**行動：** `withdraw()` 與 `transfer()` 必須在計算餘額前先呼叫 `lockActiveRecordsByAccountNo()`（Native SQL `SELECT ... FOR UPDATE`）。這是「正確性」需求，不是「效能優化」，不能省略。若未來引入 DB Index 優化，要特別注意 `FOR UPDATE` 對 Index Scan 的影響。
