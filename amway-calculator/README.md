# Calculator

採用 Command Pattern 實作、支援 Undo / Redo 的計算機模組，屬於 `liyong-amway-work` Java 作業的一部分。

## 概述
- 將運算封裝為 Command 物件，讓狀態轉移明確且可還原。
- 維護 Undo 與 Redo 歷史紀錄，支援前後步進操作。

## 使用與測試
- 依專案的建置工具執行編譯與單元測試（填入實際模組或測試指令）。
- 涵蓋基本運算、邊界條件（例如除以零）與 Undo / Redo 堆疊行為。

## 設計重點
- 維持運算可預期，避免在目標計算機狀態之外產生副作用。
- 在執行 Undo 後若進行新運算，清空 Redo 紀錄。