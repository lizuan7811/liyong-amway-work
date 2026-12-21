# Lucky Draw API

電商轉盤抽獎後端：3 種獎品各有庫存與中獎機率，與「銘謝惠顧」合計 100%；
支援單次／多次抽獎、防重複抽獎、防獎品超抽、每人次數上限與獎品動態配置。

## 技術

- Java 27、Spring Boot、Spring Security + JWT
- PostgreSQL（一致性來源）
- 本地測試環境：Kubernetes（RKE2），應用 stateless，可水平擴展
- API 文件：OpenAPI / Swagger UI

> Redis 目前未納入實作，一致性完全由 PostgreSQL 交易保證，因此不在此宣稱使用 Redis。

## 本機快速啟動

前置：JDK 27、PostgreSQL、Maven（或使用專案的 mvnw）。

1. 建立資料庫，依序執行 [Schema.sql](ddl/Schema.sql)、[Insert.sql](ddl/Insert.sql)。
2. 複製環境變數範例並填入自己的值：

   ```bash
   cp .env.example .env
   ```

   Spring Boot 預設不會自動讀取 `.env`。請擇一：
   - 在 IDE Run Configuration / shell 中匯入這些環境變數；或
   - 在 `application.yml` 加入 `spring.config.import: optional:file:.env[.properties]`。
3. 啟動：

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```
4. 開啟 `http://localhost:9099/swagger-ui.html` 

測試帳號（僅供本機驗證）：`user / user123`（USER）、`admin / admin123`（ADMIN）。

## API
| 方法 | 路徑 | 權限 | 說明 |
|---|---|---|---|
| POST | `/api/auth/login` | 公開 | 登入取得 JWT |
| GET | `/api/events/{eventId}/prizes` | 登入 | 查詢獎品、機率與剩餘庫存（含銘謝惠顧） |
| POST | `/api/events/{eventId}/draw` | 登入 | 單次抽獎，body 帶 `idempotencyKey` |
| POST | `/api/events/{eventId}/draw/batch` | 登入 | 多次抽獎，body 帶 `count` 與 `idempotencyKey` |
| PUT | `/api/manager/events/{eventId}/prizes/{prizeId}` | ADMIN | 動態修改獎品庫存與機率 |

範例：
```bash
curl -X POST http://localhost:9099/api/events/1/draw \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{"idempotencyKey":"demo-001"}'
```

## 設計取捨
- 機率以萬分比整數 `probability_bp` 表示；銘謝惠顧為 `10000 - 三種獎品機率總和`。
  獎品抽完後，該機率落入銘謝惠顧，不重新分配。
- 一致性靠 PostgreSQL 交易：扣使用者次數、扣獎品庫存、寫入抽獎紀錄在同一交易完成。
  扣減採條件更新（例如 `WHERE stock_remaining > 0`），影響 0 列即拒絕或落入銘謝惠顧，避免超抽與超限。
- 防重複抽獎：`idempotencyKey` 搭配 `draw_index` 的 unique 約束；同一 key 重送回傳原結果，不重複扣次數。
- 使用者第一次抽獎時，依 `events.max_draws_per_user` 自動建立 quota 列。
- 動態配置：ADMIN 可修改庫存與機率，修改後三種獎品機率總和須 `<= 10000`，
  新庫存不得小於已抽出數量（`stock_total - stock_remaining`）。
- 水平擴展：應用不保存 session 狀態，狀態全在 PostgreSQL；RKE2 Deployment 可增減 replicas。
- DataSource、連線池與 JWT secret 等設定走環境變數，範例見根目錄 `.env.example`，真值不進版控。

## 部署（RKE2 / Kubernetes）
設定以 ConfigMap / Secret 注入同名環境變數（`SERVER_PORT`、`DB_URL`、`DB_USERNAME`、
`DB_PASSWORD`、`JWT_SECRET`）。

## 測試
```bash
./mvnw test
```
涵蓋：機率區間落點與邊界、獎品抽完落入銘謝惠顧、次數上限、冪等重送。