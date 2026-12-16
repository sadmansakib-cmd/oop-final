# Project Progress

## Done
- Created `PROJECT_RULES.md` defining scope, stack, package layout, OOP requirements, auth/socket rules, and priority slice.
- Implemented core domain model, repositories, exceptions, password/role auth infrastructure (`AuthService`, `RoleAuthInterceptor`, `@RequireRole`, `WebConfig`), `DataSeeder`, and service layer (`DivisionService`, `BrandService`, `ProductService`, `NewsService`, `EventService`, `PublicationService`, `DepartmentService`, `InquiryService`, `CorporateTaskThread`).
- Implemented REST API controllers in `com.corporate.controller`:
  - `HealthController` (`GET /api/health`)
  - `AuthController` (`POST /api/auth/login`, `POST /api/auth/register`, `POST /api/auth/logout`, `GET /api/auth/me`)
  - `PublicPortalController` (`/api/divisions`, `/api/brands`, `/api/products`, `/api/news`, `/api/news/search`, `/api/events`, `/api/publications`, `/api/departments`, `/api/inquiries`)
  - `AdminNewsController` (`@RequireRole({ADMIN, EDITOR})` for `/api/admin/news`, `/api/admin/news/{id}/publish`, `/api/admin/events`, `/api/admin/events/{id}/publish`, `/api/admin/notifications/status`)
- **Phase 2 TCP Socket Notification System** (`com.corporate.network`):
  - `SocketServer`: manages a real TCP `ServerSocket` on port `9090` (`corporate.socket.port`) using Spring `SmartLifecycle` (`start()` / `stop()`) and an `ExecutorService` thread pool (`Executors.newCachedThreadPool`) plus dedicated acceptor thread.
  - `ClientHandler`: `Runnable` and `Closeable` per-client worker handling `PING`/`QUIT`, UTF-8 synchronized message writes, disconnect detection (`readLine() == null` / `IOException`), and idempotent cleanup of socket/streams and registry entry.
  - `NotificationService`: thread-safe `CopyOnWriteArrayList<ClientHandler>` observer registry broadcasting `"NEW_NEWS_PUBLISHED: <title>"` and automatically removing broken clients.
  - `NotificationClient`: standalone TCP client with `main(String[] args)` connecting to `localhost:9090`, printing received broadcasts in real time, and handling clean shutdown.
  - Hooked `NewsService` (`createNews` with `publishImmediately=true` and `publishNews(id)`) to broadcast via `NotificationService` inside `TransactionSynchronization.afterCommit()` so TCP notifications only fire after database commit.
- Added automated unit & integration tests (`NotificationServiceTest`, `SocketNotificationIntegrationTest`) and verified real multi-process execution.

- **Phase 3 Admin CRUD & Static Web UI**:
  - Added full backend admin CRUD controllers with server-side `@RequireRole` enforcement (`EDITOR` blocked from `DELETE` and `/api/admin/users` with HTTP `403`):
    - `AdminBrandController` (`/api/admin/brands`)
    - `AdminProductController` (`/api/admin/products`)
    - `AdminDivisionController` (`/api/admin/divisions`)
    - `AdminUserController` (`/api/admin/users`, `@RequireRole(Role.ADMIN)`)
    - `AdminInquiryController` (`/api/admin/inquiries`, `PATCH`/`PUT /{id}/status`)
    - Added `PUT /api/admin/news/{id}` and `PUT /api/admin/events/{id}` in `AdminNewsController` (`NewsService.updateNews`, `EventService.updateEvent`), combined `brandId` + `search` filtering in `ProductService.listAll`, `/admin` + `/favicon.ico` view forwarding in `WebConfig`, and `404` `NoResourceFoundException` handling in `GlobalExceptionHandler`.
  - Built Bootstrap 5 + custom CSS static public portal (`src/main/resources/static/index.html`, `css/portal.css`, `js/portal.js`, `favicon.svg`) with white surface, deep navy primary, restrained teal accent, large hero, responsive navbar, clean footer, and REST-backed views for Home, About (with live `/api/health` telemetry), Businesses, Brands & Products (sector + brand + keyword search + detail modals), News & Events (search/category filter + detail modals + `Publishable` stream), Careers & Leadership (division heads + `/api/departments` rosters + role inquiry prefill), and Contact form (`POST /api/inquiries` with client & backend `fieldErrors` feedback).
  - Built `/admin` console (`src/main/resources/static/admin.html`, `js/admin.js`) with token login/logout, sidebar counts, overview cards, CRUD for Products, Brands, News, and Events, live draft publishing with TCP broadcast dispatch, inquiry status updates, ADMIN-only User Management, and live TCP Notification / `CorporateTaskThread` audit telemetry.
- Added automated integration test `AdminRoleAndCrudIntegrationTest` covering `/admin` forwarding, inquiry validation, CRUD, and `EDITOR` vs `ADMIN` role enforcement.
- **Phase 4 MySQL Profile Verification & Documentation**:
  - Updated `src/main/resources/application.properties.example` to align MySQL connection parameters (`useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`, `com.mysql.cj.jdbc.Driver`, `ddl-auto=update`) with `application-mysql.properties` (zero hardcoded credentials).
  - Tested launching `corporate-portal-0.1.0-SNAPSHOT.jar` with `--spring.profiles.active=mysql`: confirmed Spring Boot activates the `mysql` profile, loads `com.mysql.cj.jdbc.Driver`, and attempts connection to `localhost:3306/corporate_oop_db`, failing with `Communications link failure` (`SQLState: 08S01`) because no MySQL Server instance is installed or running on port `3306` in this environment (`Test-NetConnection 127.0.0.1:3306` -> `False`; no `mysql`/`mysqld` binary or service; Docker daemon stopped). Live MySQL schema creation via `ddl-auto=update` is explicitly documented as unexecuted here.
  - Created `README.md` (setup, run commands, H2/MySQL config & MySQL status note, URLs, seeded credentials, TCP socket port/client command, full API list, test results, known limitations).
  - Created `ACADEMIC_GUIDE.md` (15 OOP/system concepts mapped to exact files, methods, and 3-5 line snippets; 7 technical comparisons; 15 viva questions with short answers).

## In Progress / Next
- Optional demo runner / showcase package (`com.corporate.demo`) if desired for oral lab presentation.

## Known Issues
- No local MySQL Server instance is installed/running on port `3306` in this environment, so live MySQL DDL execution (`ddl-auto=update`) was not verified against a live MySQL database (only profile activation and JDBC driver loading were verified).
- In environments with `HTTP_PROXY` set (e.g., sandboxed shells), pass `--noproxy "*"` (or set `NO_PROXY=localhost,127.0.0.1`) to `curl.exe` when calling `localhost:8080`.
- Antigravity's `browser` subagent requires Chrome remote debugging enabled (`chrome://inspect/#remote-debugging`); automated headless Chrome verification was executed via Playwright (`channel="chrome"`).

## How to Run
1. Build and run automated tests:
   ```powershell
   .\mvnw.cmd clean package
   ```
2. Start the Spring Boot server (HTTP on `:8080`, TCP `SocketServer` on `:9090`):
   ```powershell
   java -jar target\corporate-portal-0.1.0-SNAPSHOT.jar
   ```
   *(Or `.\mvnw.cmd spring-boot:run`)*
3. Start one or more standalone `NotificationClient` processes in separate terminals:
   ```powershell
   java -cp target\classes com.corporate.network.NotificationClient localhost 9090
   ```
4. Log in as Demo Admin (`admin@corporate-demo.local` / `Admin@123`) or Demo Editor (`editor@corporate-demo.local` / `Editor@123`) at `http://localhost:8080/admin`, or browse the public portal at `http://localhost:8080/`.

## Phase 3 Verification Output (Actual Runs)

### Automated Maven Test Suite (`.\mvnw.cmd clean package`)
```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
- com.corporate.controller.AdminRoleAndCrudIntegrationTest (1 passed)
- com.corporate.network.NotificationServiceTest (1 passed)
- com.corporate.network.SocketNotificationIntegrationTest (1 passed)
BUILD SUCCESS
```

### Live End-to-End Browser + TCP Verification (Playwright `channel=chrome` + Live JAR + `NotificationClient`)
- Public Portal (`http://localhost:8080/`):
  - Home hero & live counts rendered (`divisions=4, brands=6, products=9, news=3`), About live telemetry rendered (`Running (:9090)`), Businesses division detail modal verified.
  - Brands & Products sector/keyword filter (`Multivitamin` -> 1 match) and product detail modal verified.
  - News & Events search (`Gazipur`), news/event detail modals, and `Publishable` publication stream verified.
  - Careers & Leadership departments/employees and "Apply via Contact Form" subject prefill verified.
  - Contact form client/server validation error banner and valid submission (`Reference #1`, status `NEW`) verified.
  - Responsive mobile navbar (`390x844`) verified.
- Admin Console (`http://localhost:8080/admin`):
  - `EDITOR` login verified: Delete buttons disabled in UI, Users panel returned backend `HTTP 403`, direct `DELETE /api/admin/products/1` returned `HTTP 403`, Inquiry `#1` status updated to `IN_REVIEW`.
  - `ADMIN` login verified: Users panel loaded (`2` users), Product/Brand/Event create, publish & delete verified, News draft created & published from Admin UI (`broadcastsSent=1`, `connectedClients=1`), and newly published news verified live on public `#news`.
  - Standalone `NotificationClient` process logged `[RECEIVED] NEW_NEWS_PUBLISHED: Phase 3 Live UI Publish Verification`.
  - Browser `pageerror`, unexpected console errors, and unexpected HTTP 5xx checks all reported `[]`.

## Phase 2 Verification Output (Actual Terminal Runs)

### Automated Maven Test Run (`.\mvnw.cmd clean package`)
```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.corporate.network.NotificationServiceTest
15:19:21.740 [main] INFO com.corporate.network.NotificationService -- Registered TCP client test-client-1 (active clients: 1)
15:19:21.746 [main] INFO com.corporate.network.NotificationService -- Registered TCP client test-client-2 (active clients: 2)
15:19:21.839 [main] INFO com.corporate.network.NotificationService -- Broadcasted 'NEW_NEWS_PUBLISHED: Quarterly Safety Report' to 2/2 connected TCP client(s)
15:19:21.841 [pool-2-thread-1] INFO com.corporate.network.ClientHandler -- TCP client test-client-1 closed the connection cleanly
15:19:21.841 [pool-2-thread-1] INFO com.corporate.network.NotificationService -- Unregistered TCP client test-client-1 (active clients: 1)
15:19:21.988 [main] INFO com.corporate.network.NotificationService -- Broadcasted 'NEW_NEWS_PUBLISHED: Second Headline' to 1/1 connected TCP client(s)
15:19:21.989 [main] INFO com.corporate.network.NotificationService -- Unregistered TCP client test-client-2 (active clients: 0)
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.476 s -- in com.corporate.network.NotificationServiceTest
[INFO] Running com.corporate.network.SocketNotificationIntegrationTest
...
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 15.46 s -- in com.corporate.network.SocketNotificationIntegrationTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Live Multi-Process Test (Server + 2 `NotificationClient` Processes + `curl.exe` + Kill Client #1)
```text
=== 1. Starting Spring Boot Application (HTTP :8080, TCP SocketServer :9090) ===
> java -jar target\corporate-portal-0.1.0-SNAPSHOT.jar (PID=2600)
> curl.exe -s http://localhost:8080/api/health
{"status":"UP","application":"Aegis Consolidated Academic Demo Portal","disclaimer":"Academic OOP Lab only — inspired by ACI PLC Bangladesh; NOT official; placeholder data only.","socketServerRunning":true,"socketPort":9090,"connectedClients":0,"totalBroadcastsSent":0,"asyncAuditTasksCompleted":0,"createdUsersCount":0}

=== 2. Starting 2 Standalone NotificationClient Processes ===
> java -cp target\classes com.corporate.network.NotificationClient localhost 9090 (Client #1 PID=18604)
> java -cp target\classes com.corporate.network.NotificationClient localhost 9090 (Client #2 PID=17056)
> curl.exe -s http://localhost:8080/api/health
{"status":"UP","application":"Aegis Consolidated Academic Demo Portal","disclaimer":"Academic OOP Lab only — inspired by ACI PLC Bangladesh; NOT official; placeholder data only.","socketServerRunning":true,"socketPort":9090,"connectedClients":2,"totalBroadcastsSent":0,"asyncAuditTasksCompleted":0,"createdUsersCount":2}

=== 3. Admin Login & Publish News #1 via curl ===
> curl.exe -s -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"admin@corporate-demo.local","password":"Admin@123"}'
{"token":"1ddff790-bb7d-455f-952a-a06ab5e10c04","userId":1,"fullName":"Tariq Mahmud (Demo Admin)","email":"admin@corporate-demo.local","role":"ADMIN","displayBadge":"Tariq Mahmud (Demo Admin) [ADMIN] - SUPER_ADMIN","accessSummary":"Full administrative control (divisions, brands, products, news, events, inquiries) [SUPER_ADMIN]","platformOrigin":"Aegis Consolidated Academic Demo Portal"}

> curl.exe -s -X POST http://localhost:8080/api/admin/news -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d '{"title":"Live Phase 2 Broadcast Test","category":"Corporate",...,"publishImmediately":true}'
{"id":5,"title":"Live Phase 2 Broadcast Test","category":"Corporate","content":"Real multi-process TCP notification test from curl to two NotificationClient processes.","authorName":"Tariq Mahmud (Demo Admin)","published":true,"publishedAt":"2026-12-06T09:21:40.422337800Z","createdAt":"2026-12-06T09:21:40.422337800Z","formattedLine":"[NEWS][Corporate][PUBLISHED] Live Phase 2 Broadcast Test — by Tariq Mahmud (Demo Admin)"}

--- NotificationClient #1 stdout ---
[15:21:39] [NotificationClient] Connecting to TCP notification server at localhost:9090...
[15:21:39] [NotificationClient] Connected to localhost/127.0.0.1:9090. Waiting for news broadcasts...
[15:21:39] [NotificationClient] [RECEIVED] CONNECTED: client-1-65176 | Aegis Consolidated Academic Demo Portal
[15:21:40] [NotificationClient] [RECEIVED] NEW_NEWS_PUBLISHED: Live Phase 2 Broadcast Test
--- NotificationClient #2 stdout ---
[15:21:39] [NotificationClient] Connecting to TCP notification server at localhost:9090...
[15:21:39] [NotificationClient] Connected to localhost/127.0.0.1:9090. Waiting for news broadcasts...
[15:21:39] [NotificationClient] [RECEIVED] CONNECTED: client-2-65177 | Aegis Consolidated Academic Demo Portal
[15:21:40] [NotificationClient] [RECEIVED] NEW_NEWS_PUBLISHED: Live Phase 2 Broadcast Test

=== 4. Kill NotificationClient #1 and Confirm Server Survives ===
> Stop-Process -Id 18604 -Force
> curl.exe -s http://localhost:8080/api/health
{"status":"UP","application":"Aegis Consolidated Academic Demo Portal","disclaimer":"Academic OOP Lab only — inspired by ACI PLC Bangladesh; NOT official; placeholder data only.","socketServerRunning":true,"socketPort":9090,"connectedClients":1,"totalBroadcastsSent":1,"asyncAuditTasksCompleted":1,"createdUsersCount":2}

=== 5. Publish Draft News #4 via curl to Confirm Surviving Client Receives It ===
> curl.exe -s -X POST http://localhost:8080/api/admin/news/4/publish -H "Authorization: Bearer <TOKEN>"
{"id":4,"title":"Annual University OOP Lab Partnership Draft","category":"Community","content":"Draft press note outlining student software engineering benchmarks and placeholder telemetry architecture.","authorName":"Editorial Lead","published":true,"publishedAt":"2026-12-06T09:21:41.410420400Z","createdAt":"2026-12-06T09:21:39.578837Z","formattedLine":"[NEWS][Community][PUBLISHED] Annual University OOP Lab Partnership Draft — by Editorial Lead"}

--- NotificationClient #2 stdout (after client #1 killed) ---
[15:21:39] [NotificationClient] Connecting to TCP notification server at localhost:9090...
[15:21:39] [NotificationClient] Connected to localhost/127.0.0.1:9090. Waiting for news broadcasts...
[15:21:39] [NotificationClient] [RECEIVED] CONNECTED: client-2-65177 | Aegis Consolidated Academic Demo Portal
[15:21:40] [NotificationClient] [RECEIVED] NEW_NEWS_PUBLISHED: Live Phase 2 Broadcast Test
[15:21:41] [NotificationClient] [RECEIVED] NEW_NEWS_PUBLISHED: Annual University OOP Lab Partnership Draft

--- Server Log Excerpt ---
2026-12-06T15:21:38.424+06:00  INFO 2600 --- [corporate-portal] [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080 (http) with context path '/'
2026-12-06T15:21:38.432+06:00  INFO 2600 --- [corporate-portal] [           main] com.corporate.network.SocketServer       : TCP SocketServer listening on port 9090
2026-12-06T15:21:38.471+06:00  INFO 2600 --- [corporate-portal] [           main] c.corporate.CorporatePortalApplication   : Started CorporatePortalApplication in 13.932 seconds (process running for 15.041)
2026-12-06T15:21:39.807+06:00  INFO 2600 --- [corporate-portal] [socket-acceptor] com.corporate.network.SocketServer       : Accepted TCP connection client-1-65176 from /127.0.0.1:65176
2026-12-06T15:21:39.811+06:00  INFO 2600 --- [corporate-portal] [socket-acceptor] c.corporate.network.NotificationService  : Registered TCP client client-1-65176 (active clients: 1)
2026-12-06T15:21:39.821+06:00  INFO 2600 --- [corporate-portal] [socket-acceptor] com.corporate.network.SocketServer       : Accepted TCP connection client-2-65177 from /127.0.0.1:65177
2026-12-06T15:21:39.821+06:00  INFO 2600 --- [corporate-portal] [socket-acceptor] c.corporate.network.NotificationService  : Registered TCP client client-2-65177 (active clients: 2)
2026-12-06T15:21:40.430+06:00  INFO 2600 --- [corporate-portal] [nio-8080-exec-5] c.corporate.network.NotificationService  : Broadcasted 'NEW_NEWS_PUBLISHED: Live Phase 2 Broadcast Test' to 2/2 connected TCP client(s)
2026-12-06T15:21:40.983+06:00  INFO 2600 --- [corporate-portal] [lient-handler-1] com.corporate.network.ClientHandler      : TCP client client-1-65176 disconnected unexpectedly: Connection reset
2026-12-06T15:21:40.984+06:00  INFO 2600 --- [corporate-portal] [lient-handler-1] c.corporate.network.NotificationService  : Unregistered TCP client client-1-65176 (active clients: 1)
2026-12-06T15:21:41.430+06:00  INFO 2600 --- [corporate-portal] [nio-8080-exec-1] c.corporate.network.NotificationService  : Broadcasted 'NEW_NEWS_PUBLISHED: Annual University OOP Lab Partnership Draft' to 1/1 connected TCP client(s)

=== 6. Cleanup Processes ===
Stopped PID=17056
Stopped PID=2600
```
