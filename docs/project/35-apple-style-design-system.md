# Grant Financial Design System: Apple Style (HIG)

本專案採用基於 Apple Human Interface Guidelines (HIG) 的設計系統，強調「專業、極簡、易讀」的金融操作體驗。

## 1. 核心理念 (Core Principles)

*   **Bento Box 佈局**：資訊以高度組織化的卡片形式呈現，強調層次感。
*   **柔和的層次 (Soft Hierarchy)**：捨棄刺眼的純黑或高對比，改用柔和的灰與純白，降低視覺疲勞。
*   **物理質感 (Physical Material)**：利用毛玻璃 (Glassmorphism) 與層疊陰影營造出深度的空間感。

## 2. 視覺規範 (Visual Specs)

### 🎨 配色方案 (Color Palette)

| 角色 | Light Mode (Hex) | Dark Mode (OLED) | 用途 |
| :--- | :--- | :--- | :--- |
| **Page Background** | `#F5F5F7` | `#000000` | 頁面背景色。 |
| **Card Background** | `#FFFFFF` | `#1C1C1E` | 內容容器與卡片。 |
| **System Blue** | `#007AFF` | `#0A84FF` | 主要行動色 (Primary Action)。 |
| **System Green** | `#34C759` | `#30D158` | 財務正向指標、成功訊息。 |
| **System Red** | `#FF3B30` | `#FF453A` | 錯誤訊息、危險操作。 |
| **Text Main** | `#1D1D1F` | `#FFFFFF` | 主標題與內文。 |
| **Text Muted** | `#86868B` | `#8E8E93` | 次要資訊。 |

### 🔡 字體排版 (Typography)

*   **字體系列**：`'Inter'`, `-apple-system`, `BlinkMacSystemFont`, `sans-serif`。
*   **標題規範**：
    *   主標題使用極粗體 (`800`) 或 粗體 (`700`)。
    *   字距微調：`-0.04em` 至 `-0.05em` 以增加精緻度。

### 📐 形狀與細節 (Shape & Details)

*   **圓角 (Corner Radius)**：大卡片 `1.5rem` (24px)；按鈕 `0.75rem` (12px)。
*   **轉場 (Transitions)**：模式切換時具備 `0.4s` 的平滑過渡。

## 3. 切換機制 (Theme Switcher)

系統支援手動切換深淺模式，並具備以下特性：
*   **持久化**：使用 `localStorage` 記憶使用者的偏好。
*   **即時反映**：切換時圖標會自動從太陽（深色模式下）轉為月亮（淺色模式下）。

## 4. 組件標準 (Component Standards)

### 按鈕 (Buttons)
*   **Primary**：背景 `System Blue`，文字純白。
*   **Secondary**：使用 `var(--bg-input)` 作為背景，文字 `System Blue`。

### 卡片 (Cards)
*   必須具備 `background: var(--bg-card)` 與 `box-shadow: var(--shadow-soft)`。
*   Hover 時應有 `translateY(-5px)` 的上浮動畫。

## 5. 實作檢查清單 (Redesign Checklist)

- [ ] 禁止使用 Emoji 作為 UI 圖標，必須使用 `Lucide` SVG。
- [ ] 所有可點擊元素必須具備 `cursor: pointer`。
- [ ] 確保在兩種模式下文字對比度均符合視覺規範。
