# 01-project

## project member

* PolloChang
  * Position: Project Manager
  * 負責定義需求與規格
  * 負責引導AI
* Gemini(Antigravity)
  * Position: Project Member(AI)
  * 負責實作功能
  * 負責撰寫 API 與 SQL 語法
* Jules
  * Position: Project Member(AI)
  * 負責實做單元測試 與 Java doc

## 合作文件

* 開發計畫與進度 (SSOT): `docs/PLAN.md`
* Phase 1 實作細節: `docs/PHASE1-IMPLEMENTATION-PLAN.md` 
* Phase 1 完工總結: `docs/PHASE1-WALKTHROUGH.md`

## 雙 AI 並行開發與 Git 分支策略 (Parallel Workflow)

為了讓 Gemini (實作) 與 Jules (測試) 能夠**同時平行運作**，團隊必須遵守以下協作機制：

1. **分支實體隔離**：
   - Gemini 負責開發，操作範圍絕大部分在 `src/main/java/`，從 `main` 分支切出例如 `feature/phaseX` 進行後端實作。
   - Jules 負責測試，操作範圍絕大部分在 `src/test/java/`，從 `main` 切出例如 `test/phaseX-coverage` 撰寫測試。
   - 因為實體檔案路徑隔離，雙方平行建立 PR (Pull Request) 時**幾乎不會發生合併衝突 (Merge Conflict)**。
2. **Bug 回報與修復機制**：
   - Jules 在撰寫整合測試時若發現 Phase 1 的邏輯有漏洞 (例如 Optimistic Locking 沒生效)，**不得擅自修改 `src/main/` 的程式碼**。
   - Jules 應撰寫一份 `QA-REPORT.md` (或直接利用 GitHub Issue)，將失敗的測試案例記錄下來。
   - PM 收到報告後，再切換請 Gemini 依據報錯修補 `src/main/` 內的邏輯。

## git message specification

### **Commit Message 規範組成：**

Header: <type>(<scope>): <subject>

- type: 代表 commit 的類別：feat, fix, docs, style, refactor, test, chore，必要欄位。
- scope 代表 commit 影響的範圍，例如資料庫、控制層、模板層等等，視專案不同而不同，為可選欄位。
- subject 代表此 commit 的簡短描述，不要超過 50 個字元，結尾不要加句號，為必要欄位。

Body: 72-character wrapped. This should answer:
* Body 部份是對本次 Commit 的詳細描述，可以分成多行，每一行不要超過 72 個字元。
* 說明程式碼變動的項目與原因，還有與先前行為的對比。

Footer:

- 填寫任務編號（如果有的話）.
- BREAKING CHANGE（可忽略），記錄不兼容的變動，

以 BREAKING CHANGE: 開頭，後面是對變動的描述、以及變動原因和遷移方法。
type: subject 是簡述不要超過 50 個字元

### **type 只允許使用以下類別：**

- feat: 新增/修改功能 (feature)。
- fix: 修補 bug (bug fix)。
- docs: 文件 (documentation)。
- style: 格式 (不影響程式碼運行的變動 white-space, formatting, missing semi colons, etc)。
- refactor: 重構 (既不是新增功能，也不是修補 bug 的程式碼變動)。
- perf: 改善效能 (A code change that improves performance)。
- test: 增加測試 (when adding missing tests)。
- chore: 建構程序或輔助工具的變動 (maintain)。
- revert: 撤銷回覆先前的 commit 例如：revert: type(scope): subject (回覆版本：xxxx)。

Type 是用來告訴進行 Code Review 的人應該以什麼態度來檢視 Commit 內容。
例如：

- 看到 Type 為 fix，進行 Code Review 的人就可以用「觀察 Commit 如何解決錯誤」的角度來閱讀程式碼。
- 若是 refactor，則可以放輕鬆閱讀程式碼如何被重構，因為重構的本質是不會影響既有的功能。

利用不同的 Type 來決定進行 Code Review 檢視的角度，可以提升 Code Review 的速度。因此開發團隊應該要對這些 Type 的使用時機有一致的認同。