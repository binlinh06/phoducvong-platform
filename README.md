# Phở Bò Đức Vọng Platform (`phoducvong-platform`)

Hệ thống Quản lý và Bán Phở Bò cho **Phở Bò Đức Vọng (105 Phố Vọng, Hà Nội)** xây dựng theo kiến trúc **Pragmatic Microservices (SRS v1.3)** trên nền **Java 21 + Spring Boot 3.4 + Gradle (Groovy DSL)**.

## 1. Kiến trúc Mono-repo & Bảng Port / Database

| Module | Port | Database (Database-per-Service) | Docker Profile | Vai trò chính (SRS v1.3) |
|---|---:|---|---|---|
| `common-lib` | — | — | Library | `ApiResponse`, `ErrorCode`, `GlobalExceptionHandler`, Enum SRS v1.3, `JwtTokenProvider`, `SecurityHeaders`, RabbitMQ Event DTO |
| `api-gateway` | `8080` | — | `mvp`, `full` | Routing tập trung, CORS, xác thực JWT, luồng Guest QR (`DINE_IN_QR`), Trace ID |
| `services:auth-user-service` | `8081` | `auth_db` | `mvp`, `full` | UC-01..04, UC-21 (`STORES`, `USERS`, `ROLES`, `ADDRESS_BOOK`, `AUDIT_LOGS`) |
| `services:catalog-menu-service` | `8082` | `catalog_db` | `mvp`, `full` | UC-05..06, UC-22..23 (`CATEGORIES`, `PRODUCTS`, `OPTIONS`, `PRICE_HISTORY`, Redis cache & `SOLD_OUT`) |
| `services:order-pos-service` | `8083` | `order_db` | `mvp`, `full` | UC-07, UC-09, UC-11..12, UC-14..17, UC-19 (`CARTS`, `TABLES`, `ORDERS`, `INVOICES`, Saga) |
| `services:payment-voucher-service` | `8084` | `payment_db` | `mvp`, `full` | UC-08, UC-10, UC-18, UC-24 (`PAYMENTS`, `PAYMENT_LOGS`, `VOUCHERS`, `VOUCHER_USAGES`) |
| `services:kitchen-ops-service` | `8085` | `kitchen_db` | `full` | UC-20, UC-28..29 (`KITCHEN_QUEUE`, `SHIFTS`, `ATTENDANCES`, `INGREDIENTS`, `INVENTORY_TRANSACTIONS`) |
| `services:analytics-review-service` | `8086` | `analytics_db` | `full` | UC-13, UC-25..27 (`REVIEWS`, `SYSTEM_CONFIGS`, CQRS Read Models) |

**Hạ tầng dùng chung:**
- **PostgreSQL 16** (`5432`): 1 container tự động khởi tạo 6 database độc lập qua `infra/postgres/init-databases.sql` (không FK chéo giữa các service).
- **Redis 7** (`6379`): cache thực đơn, JWT blacklist/refresh, Idempotency key, Rate Limiting.
- **RabbitMQ 3.13** (`5672` AMQP, UI quản trị `http://localhost:15672`): Event Bus cho Saga Pattern (Order ↔ Voucher ↔ Payment), KDS và CQRS Analytics.

---

## 2. Mở và làm việc trên IntelliJ IDEA

1. Mở trực tiếp thư mục gốc `phoducvong-platform` trong **IntelliJ IDEA** (chọn *Trust Project* nếu được hỏi).
2. IntelliJ tự nhận diện toàn bộ 8 Gradle module qua `settings.gradle`.
3. Kiểm tra **Settings → Build, Execution, Deployment → Build Tools → Gradle**:
   - **Use Gradle from:** `'gradle-wrapper.properties' file`
   - **Gradle JVM:** `JDK 21`
4. Nếu chạy/debug từng service trực tiếp trong IntelliJ, chỉ cần bật 3 container hạ tầng:
   ```powershell
   docker compose --profile infra up -d
   ```

---

## 3. Lệnh Build & Test (Gradle Wrapper)

```powershell
# Build & chạy toàn bộ unit test song song
.\gradlew.bat clean build --parallel

# Build nhanh bỏ qua test
.\gradlew.bat build -x test --parallel

# Build riêng 1 module
.\gradlew.bat :services:auth-user-service:bootJar
```

---

## 4. Chạy Docker Compose theo 2 Profile (`mvp` / `full`)

Chuẩn bị file môi trường trước khi chạy lần đầu:
```powershell
Copy-Item .env.example .env
```

### Profile `mvp` (Giai đoạn 1 — Go-live Tuần 7: Infra + Gateway + 4 service lõi)
```powershell
docker compose --profile mvp up -d --build
docker compose --profile mvp ps
```

### Profile `full` (Giai đoạn 2 — Đủ 6 Microservices)
```powershell
docker compose --profile full up -d --build
docker compose --profile full ps
```

### Dừng toàn bộ container
```powershell
docker compose --profile full down
```

---

## 5. Smoke Test qua API Gateway (`http://localhost:8080`)

```powershell
# Kiểm tra định tuyến 4 service lõi (profile mvp)
Invoke-RestMethod http://localhost:8080/api/v1/auth/ping
Invoke-RestMethod http://localhost:8080/api/v1/catalog/ping
Invoke-RestMethod http://localhost:8080/api/v1/orders/ping
Invoke-RestMethod http://localhost:8080/api/v1/payments/ping

# Kiểm tra thêm 2 service mở rộng (khi chạy profile full)
Invoke-RestMethod http://localhost:8080/api/v1/kitchen/ping
Invoke-RestMethod http://localhost:8080/api/v1/analytics/ping

# Kiểm tra route bảo vệ trả 401 khi không có JWT
curl.exe -i http://localhost:8080/api/v1/orders/mine
```
