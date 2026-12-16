# Aegis Consolidated Industries — Academic OOP Corporate Portal

> **Academic Disclaimer:** Independent academic Object-Oriented Programming (OOP) lab project inspired by ACI PLC Bangladesh. **Not affiliated with ACI PLC Bangladesh** — all corporate divisions, brands, products, staff, news, and events are synthetic placeholder data.

A full-stack Java 17 + Spring Boot 3.5.7 enterprise portal demonstrating real OOP design, JPA persistence, server-side role-enforced REST APIs, a Bootstrap 5 public portal + `/admin` dashboard, and a live TCP socket notification bus (`ServerSocket` / `Socket`) that broadcasts published news to connected standalone clients.

---

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.5.7 (Web, Data JPA, Validation), Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Databases:** H2 in-memory database (default); optional `mysql` Spring profile (`mysql-connector-j`)
- **Frontend:** Static HTML5, CSS3, Bootstrap 5.3.3, Vanilla JavaScript (`src/main/resources/static`)
- **Networking:** Plain Java TCP `ServerSocket` on port `9090` with per-client worker threads (`ClientHandler`) and standalone CLI listener (`NotificationClient`)

---

## Prerequisites & Setup

- **Java 17+** (verified building and running with JDK 27 targeting Java `--release 17`)
- **Maven:** Included via `./mvnw` (Linux/macOS) or `.\mvnw.cmd` (Windows)

### Default H2 Mode (Zero Setup)
By default (`src/main/resources/application.properties`), the application starts with an in-memory H2 database (`jdbc:h2:mem:corporate_oop_db`) and `DataSeeder` automatically seeds staff accounts, 4 divisions, 6 brands, 12 products, 3 departments (5 employees), 5 news items (4 published, 1 draft), and 5 events (4 published, 1 draft).

### Optional `"mysql"` Profile Setup
Configuration files provided:
- `src/main/resources/application-mysql.properties`
- `src/main/resources/application.properties.example` (template without hardcoded passwords)

To run against MySQL 8+:
1. Create the schema in MySQL:
   ```sql
   CREATE DATABASE corporate_oop_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Export database credentials as environment variables (PowerShell example):
   ```powershell
   $env:MYSQL_URL = "jdbc:mysql://localhost:3306/corporate_oop_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:MYSQL_USERNAME = "your_mysql_user"
   $env:MYSQL_PASSWORD = "your_mysql_password"
   ```
3. Launch with the `mysql` profile active so Hibernate (`spring.jpa.hibernate.ddl-auto=update`) creates/updates tables (`users`, `business_divisions`, `brands`, `products`, `departments`, `employees`, `news_items`, `events`, `inquiries`):
   ```powershell
   java -jar target\corporate-portal-0.1.0-SNAPSHOT.jar --spring.profiles.active=mysql
   ```
   *(Or `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql`)*

> **MySQL Profile Verification Status:** Launching with `--spring.profiles.active=mysql` in this environment confirmed Spring Boot activates the `mysql` profile, loads `com.mysql.cj.jdbc.Driver`, and attempts to connect to `localhost:3306/corporate_oop_db` (failing with `Communications link failure`, `SQLState: 08S01` because no MySQL server is installed or listening on port `3306` on this machine). **Live schema creation (`ddl-auto=update`) against a running MySQL server has not been executed here** and must be tested in an environment with MySQL running.

---

## Build & Run Commands

1. **Build JAR & Run Automated Tests:**
   ```powershell
   .\mvnw.cmd clean package
   ```
2. **Start Spring Boot Server (HTTP `:8080` + TCP `SocketServer :9090`):**
   ```powershell
   java -jar target\corporate-portal-0.1.0-SNAPSHOT.jar
   ```
   *(Or `.\mvnw.cmd spring-boot:run`)*
3. **Start Standalone TCP Notification Client(s) (in separate terminal windows):**
   ```powershell
   java -cp target\classes com.corporate.network.NotificationClient localhost 9090
   ```
   Supported interactive commands inside `NotificationClient`: `PING` (returns `PONG`), `QUIT` or `EXIT` (clean disconnect). When an admin/editor publishes news, all connected clients receive:
   `NEW_NEWS_PUBLISHED: <title>`

---

## Application URLs & TCP Port

| Surface | Address | Notes |
|---|---|---|
| Public Corporate Portal | `http://localhost:8080/` | Hash views: `#home`, `#about`, `#businesses`, `#brands`, `#news`, `#careers`, `#contact` |
| Admin & Editorial Console | `http://localhost:8080/admin` | Forwards to `/admin.html` via `WebConfig` |
| Health & Socket Telemetry JSON | `http://localhost:8080/api/health` | Reports server, TCP client count, broadcasts, and async audit count |
| H2 Web Console (H2 mode only) | `http://localhost:8080/h2-console` | JDBC URL: `jdbc:h2:mem:corporate_oop_db`, User: `sa`, Password: *(blank)* |
| TCP Notification Socket Server | `localhost:9090` | Configured via `corporate.socket.port=9090` |

---

## Seeded Staff Credentials (`DataSeeder`)

| Role | Email | Password | Capabilities |
|---|---|---|---|
| `ADMIN` | `admin@aegisgroup.com` | `Admin@123` | Full access: create/edit/delete products, brands, divisions, news, events; publish; inquiry triage; manage users (`/api/admin/users`) |
| `EDITOR` | `editor@aegisgroup.com` | `Editor@123` | Create/edit/publish news & events; create/edit products, brands, divisions; update inquiry status; blocked (`403`) from `DELETE` and `/api/admin/users` |

*(Public customers can also register via `POST /api/auth/register`.)*

---

## REST API Reference

### Health & Authentication
| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| `GET` | `/api/health` | Public | Application, TCP socket server, client count, broadcast & audit telemetry |
| `POST` | `/api/auth/login` | Public | Login with email/password; returns Bearer token & user summary |
| `POST` | `/api/auth/register` | Public | Register a new `CUSTOMER` account |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate token and HTTP session |
| `GET` | `/api/auth/me` | Authenticated | Inspect currently authenticated user |

### Public Portal Endpoints
| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| `GET` | `/api/divisions` | Public | List all business divisions with composed brand summaries |
| `GET` | `/api/divisions/{id}` | Public | Get single business division detail |
| `GET` | `/api/brands` | Public | List brands (optional `?divisionId=`) with composed products |
| `GET` | `/api/brands/{id}` | Public | Get single brand detail |
| `GET` | `/api/products` | Public | List/filter products (optional `?brandId=&search=`) |
| `GET` | `/api/products/{id}` | Public | Get single product detail |
| `GET` | `/api/news` | Public | List published news articles |
| `GET` | `/api/news/{id}` | Public | Get published news detail |
| `GET` | `/api/news/search` | Public | Overloaded news search (`?keyword=` or `?keyword=&category=`) |
| `GET` | `/api/events` | Public | List published corporate events |
| `GET` | `/api/events/{id}` | Public | Get published event detail |
| `GET` | `/api/publications` | Public | Polymorphic `Publishable` stream of published `News` and `Event` items |
| `GET` | `/api/departments` | Public | List departments with composed employees |
| `GET` | `/api/departments/{id}` | Public | Get single department detail |
| `POST` | `/api/inquiries` | Public | Submit public inquiry (returns `201 Created` or `400 VALIDATION_FAILED`) |

### Protected Admin & Editor Endpoints
Pass `Authorization: Bearer <token>` (or `X-Auth-Token: <token>` or active session cookie).

| Method | Endpoint | Allowed Roles | Purpose |
|---|---|---|---|
| `GET`, `GET /{id}`, `POST`, `PUT /{id}` | `/api/admin/products` | `ADMIN`, `EDITOR` | Manage catalog products |
| `DELETE` | `/api/admin/products/{id}` | `ADMIN` only | Delete product (`EDITOR` gets `403`) |
| `GET`, `GET /{id}`, `POST`, `PUT /{id}` | `/api/admin/brands` | `ADMIN`, `EDITOR` | Manage corporate brands |
| `DELETE` | `/api/admin/brands/{id}` | `ADMIN` only | Delete brand (`EDITOR` gets `403`) |
| `GET`, `GET /{id}`, `POST`, `PUT /{id}` | `/api/admin/divisions` | `ADMIN`, `EDITOR` | Manage business divisions |
| `DELETE` | `/api/admin/divisions/{id}` | `ADMIN` only | Delete division (`EDITOR` gets `403`) |
| `GET` | `/api/admin/news` | `ADMIN`, `EDITOR` | List all news including drafts |
| `POST`, `PUT /{id}` | `/api/admin/news` | `ADMIN`, `EDITOR` | Create or update news (broadcasts via TCP if `publishImmediately=true`) |
| `POST` | `/api/admin/news/{id}/publish` | `ADMIN`, `EDITOR` | Publish draft news & broadcast `"NEW_NEWS_PUBLISHED: <title>"` |
| `DELETE` | `/api/admin/news/{id}` | `ADMIN` only | Delete news (`EDITOR` gets `403`) |
| `GET`, `POST`, `PUT /{id}`, `POST /{id}/publish` | `/api/admin/events` | `ADMIN`, `EDITOR` | List (with drafts), create, update, and publish events |
| `DELETE` | `/api/admin/events/{id}` | `ADMIN` only | Delete event (`EDITOR` gets `403`) |
| `GET` | `/api/admin/inquiries` | `ADMIN`, `EDITOR` | List submitted inquiries |
| `PATCH`, `PUT` | `/api/admin/inquiries/{id}/status` | `ADMIN`, `EDITOR` | Update inquiry status (`NEW`, `IN_REVIEW`, `RESOLVED`) |
| `GET` | `/api/admin/notifications/status` | `ADMIN`, `EDITOR` | Socket server status, connected client IDs, broadcasts, async audit log |
| `GET`, `POST`, `DELETE /{id}` | `/api/admin/users` | `ADMIN` only | List, create, or delete `ADMIN`/`EDITOR`/`CUSTOMER` accounts (`EDITOR` gets `403`) |

---

## Verification & Test Results

### Automated Maven Test Suite (`.\mvnw.cmd clean package`)
- **Result:** `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
- `com.corporate.controller.AdminRoleAndCrudIntegrationTest` — verifies `/admin` forwarding, inquiry Bean Validation `fieldErrors`, inquiry creation, `EDITOR` CRUD + `403` enforcement on `/api/admin/users` and `DELETE` endpoints, and `ADMIN` cleanup.
- `com.corporate.network.NotificationServiceTest` — verifies broadcast delivery across concurrent clients and automatic cleanup of closed sockets.
- `com.corporate.network.SocketNotificationIntegrationTest` — starts full Spring Boot context + real TCP `SocketServer` (`port=0`), verifies `401` on unauthenticated publish, multi-client receipt of `NEW_NEWS_PUBLISHED: ...`, and surviving client continuity after abrupt disconnect.

### Live End-to-End Browser + Multi-Process TCP Run (Playwright `channel=chrome` + Packaged JAR + `NotificationClient`)
- Verified all 7 public views (`Home`, `About`, `Businesses`, `Brands & Products`, `News & Events`, `Careers & Leadership`, `Contact`), sector/keyword search, detail modals, mobile navbar toggle (`390x844`), and Contact validation + persistence (`Reference #1`, `NEW`).
- Verified `/admin` with `EDITOR` (`403` on Users panel, disabled Delete buttons, `403` on direct `DELETE /api/admin/products/1`, inquiry status update to `IN_REVIEW`) and `ADMIN` (user list, product/brand/event CRUD, draft news publish -> `NotificationClient` received `[RECEIVED] NEW_NEWS_PUBLISHED: Phase 3 Live UI Publish Verification` and public `#news` displayed it).
- Zero `pageerror`s, zero unexpected console errors, and zero unexpected HTTP 5xx responses.

---

## Known Limitations

1. **In-Memory H2 & Session Tokens:** With the default H2 profile, seeded and newly created records reset on application restart. Bearer tokens in `AuthService` are also stored in an in-memory `ConcurrentHashMap` (12-hour expiry; cleared on restart).
2. **MySQL Server Not Installed in Local Test Environment:** The `mysql` profile configuration and JDBC driver loading were verified, but live schema creation (`ddl-auto=update`) requires an external MySQL 8+ server.
3. **Plaintext Localhost TCP Sockets:** The `SocketServer` / `NotificationClient` channel uses unencrypted TCP for academic clarity and is intended for local/lab execution rather than untrusted networks.
4. **Proxied Shell Environments:** When `HTTP_PROXY` is set in a terminal, pass `--noproxy "*"` (or set `NO_PROXY=localhost,127.0.0.1`) to `curl.exe` when calling `localhost:8080`.
5. **CDN Stylesheet Dependency:** `index.html` and `admin.html` load Bootstrap 5.3.3 from `cdn.jsdelivr.net`; custom fallback modal/nav logic is included in `portal.js`, while offline environments will render without Bootstrap's remote CSS.
