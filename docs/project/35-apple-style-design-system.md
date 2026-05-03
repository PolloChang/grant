# Grant Financial Design System: Apple Style (HIG)

本專案採用基於 Apple Human Interface Guidelines (HIG) 的設計系統，強調「專業、極簡、易讀」的金融操作體驗。

## 1. 核心理念 (Core Principles)

*   **Bento Box 佈局**：資訊以高度組織化的卡片形式呈現，強調層次感。
*   **柔和的層次 (Soft Hierarchy)**：捨棄刺眼的純黑或高對比，改用柔和的灰與純白，降低視覺疲勞。
*   **物理質感 (Physical Material)**：利用毛玻璃 (Glassmorphism) 與層疊陰影營造出深度的空間感。

## 2. 視覺規範 (Visual Specs)

### 🎨 配色方案 (Color Palette)

| 角色 | 色碼 (Hex) | 用途 |
| :--- | :--- | :--- |
| **Page Background** | `#F5F5F7` | Apple 標誌性灰白色，用於頁面背景。 |
| **Card Background** | `#FFFFFF` | 純白色，用於內容容器與卡片。 |
| **System Blue** | `#007AFF` | 主要行動色 (Primary Action)。 |
| **System Green** | `#34C759` | 財務正向指標、成功訊息。 |
| **System Red** | `#FF3B30` | 錯誤訊息、危險操作。 |
| **Text Main** | `#1D1D1F` | 接近純黑的深灰，用於主標題與內文。 |
| **Text Muted** | `#86868B` | 中灰色，用於次要資訊。 |

### 🔡 字體排版 (Typography)

*   **字體系列**：`'Inter'`, `-apple-system`, `BlinkMacSystemFont`, `sans-serif`。
*   **標題規範**：
    *   主標題使用極粗體 (`800`) 或 粗體 (`700`)。
    *   字距微調：`-0.04em` 至 `-0.05em` 以增加精緻度。
*   **數字顯示**：財務數字強調清晰度，主要餘額使用 `2.5rem` / `700` 重量。

### 📐 形狀與細節 (Shape & Details)

*   **圓角 (Corner Radius)**：
    *   大卡片：`1.5rem` (24px)。
    *   按鈕與輸入框：`0.75rem` (12px) 至 `1rem` (16px)。
*   **陰影 (Shadow)**：
    *   `--shadow-soft`: `0 4px 24px rgba(0, 0, 0, 0.04)`。
*   **模糊效果 (Blur)**：
    *   標準：`20px` 模糊。
    *   深層：`30px` 模糊（用於登入卡片）。

## 3. 組件標準 (Component Standards)

### 按鈕 (Buttons)
*   **Primary**：背景 `System Blue`，文字純白。Hover 時微幅放大 (`scale(1.02)`)。
*   **Secondary**：淺藍背景 (`rgba(0, 122, 255, 0.1)`)，文字 `System Blue`。

### 輸入框 (Form Controls)
*   預設背景：`rgba(0, 0, 0, 0.04)` (淺灰感)。
*   焦點狀態：純白背景，`System Blue` 邊框，並帶有 4px 的淡藍色擴散陰影。

### 卡片 (Cards)
*   必須具備 `background: #FFFFFF` 與 `box-shadow: --shadow-soft`。
*   Hover 時應有 `translateY(-5px)` 的上浮動畫與陰影加深效果。

## 4. 實作檢查清單 (Redesign Checklist)

- [ ] 禁止使用 Emoji 作為 UI 圖標，必須使用 `Lucide` SVG。
- [ ] 所有可點擊元素必須具備 `cursor: pointer`。
- [ ] 動畫曲線必須使用 Apple 風格的 `cubic-bezier(0.4, 0, 0.2, 1)` 或 `cubic-bezier(0.16, 1, 0.3, 1)`。
- [ ] 確保在 Light Mode 下文字對比度符合 WCAG AA 以上標準。
