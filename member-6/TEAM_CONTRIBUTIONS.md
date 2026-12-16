# Team Contribution Matrix & 6-Member Package Guide (`aegis-team-6-members.zip`)

This document divides **100% of the Aegis Consolidated Industries project** cleanly across **6 group members (`member-1` through `member-6`)** at the **whole-file and whole-subsystem level**:

- Every `.java` class, `.html`/`.css`/`.js` file, SQL script, and test suite is **100% owned by a single member** (no class or file is split half-and-half between two people).
- **All 65 `.java` files** and **23 frontend/config/database/documentation files** (**88 files total**) are distributed cleanly into **`aegis-team-6-members.zip`** containing **6 folders (`member-1/` through `member-6/`)**.
- Zero files overlap across members, so all 6 Pull Requests merge into `main` with **zero merge conflicts**.

---

## 1. Team Architecture & Role Ownership (`member-1` – `member-6`)

| Member | Zip Folder | Primary Role / Subsystem Owned | Java OOP Files | Non-Java Files | Total Files | Suggested Branch |
|---|---|---|---:|---:|---:|---|
| **Member 1** | `member-1/` | **Complete Public Portal (UI + Frontend API Client) + Public REST Gateway & Exception Hierarchy** | 10 | 4 | 14 | `feat/member-1-public-portal-api-exceptions` |
| **Member 2** | `member-2/` | **Complete Admin & Editorial Console (UI + API Calls) + Auth, RBAC & User OOP Hierarchy** | 13 | 2 | 15 | `feat/member-2-admin-console-auth-rbac` |
| **Member 3** | `member-3/` | **Corporate Divisions, Brands & Product Catalog Backend + Maven/MySQL Configuration** | 13 | 8 | 21 | `feat/member-3-catalog-backend-config` |
| **Member 4** | `member-4/` | **News, Events, `Publishable` Interface Polymorphism & Async Editorial Threading** | 10 | 0 | 10 | `feat/member-4-publishing-events-async` |
| **Member 5** | `member-5/` | **HR Composition, Client Inquiries, Health Telemetry & Multithreaded TCP Socket Bus** | 15 | 0 | 15 | `feat/member-5-hr-inquiries-tcp-sockets` |
| **Member 6** | `member-6/` | **Startup Data Seeding, JUnit 5 Automated Tests, Cloudflare Edge Worker/D1 SQL & Docs** | 4 | 9 | 13 | `feat/member-6-seeder-tests-edge-docs` |

---

## 2. Detailed Member Contributions & File Line Ranges (`L1 – End`)

### Member 1 — Complete Public Portal UI, Public REST Gateway & Custom Exceptions (`member-1/`)

**What Member 1 Built:**
- **100% of the Customer-Facing Public Portal (`index.html`, `portal.css`, `portal.js`, `favicon.svg`):** Hero, custom inline SVG artwork, responsive 7-section layout (`#home`, `#about`, `#businesses`, `#brands`, `#news`, `#careers`, `#contact`), interactive catalog filtering, modal detail views, and validated contact inquiry submission.
- **Public REST Gateway (`PublicPortalController`) & Validated DTOs (`PortalDtos`):** Exposes `/api/divisions`, `/api/brands`, `/api/products`, `/api/news`, `/api/news/search`, `/api/events`, `/api/publications`, `/api/departments`, and `POST /api/inquiries`.
- **OOP Exception Inheritance & Centralized Handler:** Abstract `CorporateException extends RuntimeException` inherited by `ResourceNotFoundException` (`404`), `InvalidDomainDataException` (`400`), `UnauthorizedException` (`401`), and `ForbiddenException` (`403`), handled uniformly by `@RestControllerAdvice` `GlobalExceptionHandler` returning `ApiErrorResponse` records.

| File Path (`member-1/...`) | Exact Lines | Component / OOP Role |
|---|---:|---|
| `src/main/resources/static/index.html` | `L1 - L846` | Full public corporate website UI |
| `src/main/resources/static/css/portal.css` | `L1 - L564` | Design system & responsive styling |
| `src/main/resources/static/js/portal.js` | `L1 - L929` | Public `apiFetch` calls, filters, modals & router |
| `src/main/resources/static/favicon.svg` | `L1 - L5` | Corporate brand SVG icon |
| `src/main/java/com/corporate/CorporatePortalApplication.java` | `L1 - L13` | Spring Boot entry point (`main`) |
| `src/main/java/com/corporate/controller/PublicPortalController.java` | `L1 - L146` | Unified public `/api/*` REST controller |
| `src/main/java/com/corporate/service/PortalDtos.java` | `L1 - L224` | Validated Java `record` DTO contracts |
| `src/main/java/com/corporate/exception/CorporateException.java` | `L1 - L17` | Abstract runtime exception base class |
| `src/main/java/com/corporate/exception/ApiErrorResponse.java` | `L1 - L23` | Structured error response `record` |
| `src/main/java/com/corporate/exception/GlobalExceptionHandler.java` | `L1 - L86` | Centralized `@RestControllerAdvice` handler |
| `src/main/java/com/corporate/exception/ResourceNotFoundException.java` | `L1 - L10` | HTTP `404` exception subclass |
| `src/main/java/com/corporate/exception/InvalidDomainDataException.java` | `L1 - L10` | HTTP `400` validation exception subclass |
| `src/main/java/com/corporate/exception/UnauthorizedException.java` | `L1 - L10` | HTTP `401` authentication exception subclass |
| `src/main/java/com/corporate/exception/ForbiddenException.java` | `L1 - L10` | HTTP `403` role authorization subclass |

---

### Member 2 — Complete Admin Console UI/JS, Authentication, Security & User OOP Hierarchy (`member-2/`)

**What Member 2 Built:**
- **100% of the Staff Admin & Editorial Console (`admin.html`, `admin.js`):** Staff sign-in screen, Bearer token session management, KPI overview, and management panels for Products, Brands, News, Events, Inquiries, Users, and Live Broadcasts.
- **Abstract `User` Inheritance Hierarchy:** Single-table JPA inheritance with abstract `User` (`abstract getAccessSummary()`, `final getPlatformOrigin()`, static `CREATED_USER_COUNT`) extended by `Admin`, `Editor`, and `Customer` using `super(...)` chaining and `@Override` behavior.
- **Server-Side Security & RBAC Interceptor:** PBKDF2 hashing/constant-time verification (`PasswordUtil`), thread-safe `ConcurrentHashMap` tokens (`AuthService`), `@RequireRole` custom annotation, `RoleAuthInterceptor implements HandlerInterceptor`, `WebConfig implements WebMvcConfigurer`, `AuthController`, and `ADMIN`-only `AdminUserController`.

| File Path (`member-2/...`) | Exact Lines | Component / OOP Role |
|---|---:|---|
| `src/main/resources/static/admin.html` | `L1 - L569` | Complete staff admin/editor HTML console UI |
| `src/main/resources/static/js/admin.js` | `L1 - L832` | Admin auth state & `/api/admin/*` API calls |
| `src/main/java/com/corporate/model/Role.java` | `L1 - L8` | `ADMIN`, `EDITOR`, `CUSTOMER` role enum |
| `src/main/java/com/corporate/model/User.java` | `L1 - L111` | Abstract JPA base entity with validated setters |
| `src/main/java/com/corporate/model/Admin.java` | `L1 - L51` | `Admin extends User` with privilege overrides |
| `src/main/java/com/corporate/model/Editor.java` | `L1 - L52` | `Editor extends User` with assigned-beat overrides |
| `src/main/java/com/corporate/model/Customer.java` | `L1 - L52` | `Customer extends User` with organization overrides |
| `src/main/java/com/corporate/repository/UserRepository.java` | `L1 - L11` | Case-insensitive JPA user lookup |
| `src/main/java/com/corporate/config/PasswordUtil.java` | `L1 - L57` | PBKDF2-HMAC-SHA256 hashing & constant-time check |
| `src/main/java/com/corporate/config/RequireRole.java` | `L1 - L15` | Custom runtime RBAC annotation |
| `src/main/java/com/corporate/config/RoleAuthInterceptor.java` | `L1 - L40` | `HandlerInterceptor` enforcing `@RequireRole` |
| `src/main/java/com/corporate/config/WebConfig.java` | `L1 - L32` | Registers interceptor & `/admin` route forward |
| `src/main/java/com/corporate/service/AuthService.java` | `L1 - L195` | Session/token lifecycle & `AuthenticatedUser` record |
| `src/main/java/com/corporate/controller/AuthController.java` | `L1 - L51` | `/api/auth/login`, `/register`, `/me`, `/logout` |
| `src/main/java/com/corporate/controller/AdminUserController.java` | `L1 - L99` | `ADMIN`-only user creation & deletion API |

---

### Member 3 — Corporate Catalog Backend (Divisions, Brands, Products) & Build Configuration (`member-3/`)

**What Member 3 Built:**
- **3-Level Composition & Domain Encapsulation:** `BusinessDivision` owns `List<Brand>` (`addBrand()`, `removeBrand()`, unmodifiable `getBrands()`), `Brand` owns `List<Product>`, and `Product` enforces SKU/price/stock invariants (`MIN_PRICE`, `MIN_STOCK`, `adjustStock(int)`).
- **Catalog Repositories, Services & Admin REST Controllers:** `DivisionService`, `BrandService`, `ProductService`, `AdminDivisionController`, `AdminBrandController`, and `AdminProductController`.
- **Project Build & Database Profile Configuration:** `AppConstants`, `pom.xml`, H2 default properties, safe MySQL profile templates (`application-mysql.properties`, `application.properties.example`), Maven Wrapper scripts, and `.gitignore`.

| File Path (`member-3/...`) | Exact Lines | Component / OOP Role |
|---|---:|---|
| `src/main/java/com/corporate/config/AppConstants.java` | `L1 - L17` | Application name & default TCP socket port |
| `src/main/java/com/corporate/model/BusinessDivision.java` | `L1 - L120` | Division entity owning `List<Brand>` |
| `src/main/java/com/corporate/model/Brand.java` | `L1 - L129` | Brand entity owning `List<Product>` |
| `src/main/java/com/corporate/model/Product.java` | `L1 - L158` | Product entity with SKU/price/stock encapsulation |
| `src/main/java/com/corporate/repository/BusinessDivisionRepository.java` | `L1 - L11` | Division JPA repository |
| `src/main/java/com/corporate/repository/BrandRepository.java` | `L1 - L14` | Brand JPA repository & division filter |
| `src/main/java/com/corporate/repository/ProductRepository.java` | `L1 - L16` | Product JPA search & brand filter |
| `src/main/java/com/corporate/service/DivisionService.java` | `L1 - L95` | Division CRUD & composition mapping |
| `src/main/java/com/corporate/service/BrandService.java` | `L1 - L101` | Brand CRUD & division linkage |
| `src/main/java/com/corporate/service/ProductService.java` | `L1 - L136` | Catalog search, brand binding & CRUD |
| `src/main/java/com/corporate/controller/AdminDivisionController.java` | `L1 - L62` | `/api/admin/divisions` REST controller |
| `src/main/java/com/corporate/controller/AdminBrandController.java` | `L1 - L61` | `/api/admin/brands` REST controller |
| `src/main/java/com/corporate/controller/AdminProductController.java` | `L1 - L63` | `/api/admin/products` REST controller |
| `src/main/resources/application.properties` | `L1 - L21` | H2, JPA, Jackson & socket configuration |
| `src/main/resources/application.properties.example` | `L1 - L17` | Safe MySQL env-var configuration template |
| `src/main/resources/application-mysql.properties` | `L1 - L8` | `mysql` Spring profile (`ddl-auto=update`) |
| `pom.xml` | `L1 - L73` | Maven POM, Java 17 & Spring Boot dependencies |
| `.gitignore` | `L1 - L8` | Git ignore rules |
| `.mvn/wrapper/maven-wrapper.properties` | `L1 - L3` | Maven wrapper distribution config |
| `mvnw` | `L1 - L295` | Unix/macOS Maven wrapper script |
| `mvnw.cmd` | `L1 - L189` | Windows Maven wrapper script |

---

### Member 4 — Editorial News, Events, Interface Polymorphism & Async Threading (`member-4/`)

**What Member 4 Built:**
- **Interface Contract & Runtime Polymorphism:** `Publishable` interface implemented cleanly by both `News` (including `this(...)` constructor chaining) and `Event`. `PublicationService` aggregates `List<Publishable>` into a unified polymorphic stream.
- **Method Overloading & Transaction Sync:** `NewsService` overloads `searchNews(String keyword)` and `searchNews(String keyword, String category)`, dispatches `Publishable.publish()`, and overrides `TransactionSynchronization.afterCommit()` so TCP notifications only broadcast after DB commit.
- **Multithreaded Audit Worker (`CorporateTaskThread extends Thread`):** Executes async audit logging with `CopyOnWriteArrayList` and `AtomicInteger`, inspected via `AdminNewsController` (`/api/admin/news`, `/api/admin/events`, `/api/admin/notifications/status`).

| File Path (`member-4/...`) | Exact Lines | Component / OOP Role |
|---|---:|---|
| `src/main/java/com/corporate/model/Publishable.java` | `L1 - L19` | Publication interface contract |
| `src/main/java/com/corporate/model/News.java` | `L1 - L162` | `News implements Publishable` + `this()` chaining |
| `src/main/java/com/corporate/model/Event.java` | `L1 - L153` | `Event implements Publishable` |
| `src/main/java/com/corporate/repository/NewsRepository.java` | `L1 - L36` | Published, keyword & category JPQL queries |
| `src/main/java/com/corporate/repository/EventRepository.java` | `L1 - L13` | Event date ordering queries |
| `src/main/java/com/corporate/service/NewsService.java` | `L1 - L162` | Overloaded search, publishing & post-commit hook |
| `src/main/java/com/corporate/service/EventService.java` | `L1 - L101` | Event CRUD & `Publishable` lifecycle |
| `src/main/java/com/corporate/service/PublicationService.java` | `L1 - L45` | Polymorphic `List<Publishable>` aggregator |
| `src/main/java/com/corporate/controller/AdminNewsController.java` | `L1 - L136` | Editorial REST endpoints + socket telemetry check |
| `src/main/java/com/corporate/service/CorporateTaskThread.java` | `L1 - L40` | `Thread` subclass for async publication audits |

---

### Member 5 — HR Composition, Client Inquiries & Multithreaded TCP Socket Bus (`member-5/`)

**What Member 5 Built:**
- **HR Composition & Enum State Machine:** `Department` owns `List<Employee>` via `@OneToMany` cascade/orphanRemoval (`addEmployee()`, `removeEmployee()`, unmodifiable `getEmployees()`), while `Inquiry` tracks `InquiryStatus` (`NEW`, `REVIEWED`, `RESOLVED`) via `InquiryService` and `AdminInquiryController`.
- **Multithreaded TCP Socket Server & Client (`java.net.ServerSocket` / `Socket`):**
  - `SocketServer implements SmartLifecycle` manages a `ServerSocket` on port `9090`, acceptor thread, and `ExecutorService` cached thread pool.
  - `ClientHandler implements Runnable, Closeable` processes client commands (`PING` → `PONG`, `QUIT`/`EXIT`) with thread-safe synchronized writes.
  - `NotificationService` maintains a thread-safe `CopyOnWriteArrayList<ClientHandler>` observer registry broadcasting `NEW_NEWS_PUBLISHED: <title>`.
  - `NotificationClient` provides a standalone interactive CLI TCP listener; `HealthController` exposes `/api/health`.

| File Path (`member-5/...`) | Exact Lines | Component / OOP Role |
|---|---:|---|
| `src/main/java/com/corporate/model/Department.java` | `L1 - L105` | Department entity owning `List<Employee>` |
| `src/main/java/com/corporate/model/Employee.java` | `L1 - L108` | Employee entity linked to Department |
| `src/main/java/com/corporate/model/InquiryStatus.java` | `L1 - L8` | `NEW`, `REVIEWED`, `RESOLVED` enum |
| `src/main/java/com/corporate/model/Inquiry.java` | `L1 - L129` | Client inquiry entity & status transitions |
| `src/main/java/com/corporate/repository/DepartmentRepository.java` | `L1 - L11` | Department JPA repository |
| `src/main/java/com/corporate/repository/EmployeeRepository.java` | `L1 - L14` | Employee JPA repository |
| `src/main/java/com/corporate/repository/InquiryRepository.java` | `L1 - L11` | Inquiry JPA repository ordered by timestamp |
| `src/main/java/com/corporate/service/DepartmentService.java` | `L1 - L78` | Department + employee listing & assignment |
| `src/main/java/com/corporate/service/InquiryService.java` | `L1 - L60` | Public inquiry save & admin status update |
| `src/main/java/com/corporate/controller/AdminInquiryController.java` | `L1 - L48` | `/api/admin/inquiries` management controller |
| `src/main/java/com/corporate/controller/HealthController.java` | `L1 - L41` | `/api/health` live server & socket telemetry |
| `src/main/java/com/corporate/network/SocketServer.java` | `L1 - L202` | TCP `ServerSocket` & `ExecutorService` lifecycle |
| `src/main/java/com/corporate/network/ClientHandler.java` | `L1 - L118` | Per-client `Runnable` + `Closeable` handler |
| `src/main/java/com/corporate/network/NotificationService.java` | `L1 - L88` | Thread-safe TCP broadcast hub |
| `src/main/java/com/corporate/network/NotificationClient.java` | `L1 - L128` | Standalone interactive TCP CLI client |

---

### Member 6 — Data Seeding, Automated JUnit 5 Tests, Cloudflare Edge API/D1 & Docs (`member-6/`)

**What Member 6 Built:**
- **Startup Seeder (`DataSeeder implements CommandLineRunner`):** Seeds default staff (`Admin`, `Editor`), divisions, brands, products, departments, employees, news, and events cleanly on boot.
- **Full Automated JUnit 5 Test Suite:** MockMvc role & CRUD integration tests (`AdminRoleAndCrudIntegrationTest`), TCP hub unit tests (`NotificationServiceTest`), and live HTTP-to-Socket end-to-end tests (`SocketNotificationIntegrationTest`).
- **Cloudflare Serverless Edge Backend & D1 SQL:** Full parity Cloudflare Worker (`cloudflare/worker.js` with Web Crypto PBKDF2, D1 prepared queries, bearer sessions), D1 SQLite schema & seed (`cloudflare/schema.sql`, `cloudflare/seed.sql`), `wrangler.jsonc`, plus `README.md`, `ACADEMIC_GUIDE.md`, `PROGRESS.md`, `PROJECT_RULES.md`, and `TEAM_CONTRIBUTIONS.md`.

| File Path (`member-6/...`) | Exact Lines | Component / OOP Role |
|---|---:|---|
| `src/main/java/com/corporate/config/DataSeeder.java` | `L1 - L249` | `CommandLineRunner` database initializer |
| `src/test/java/com/corporate/controller/AdminRoleAndCrudIntegrationTest.java` | `L1 - L149` | MockMvc RBAC & CRUD integration tests |
| `src/test/java/com/corporate/network/NotificationServiceTest.java` | `L1 - L74` | Socket broadcast unit tests |
| `src/test/java/com/corporate/network/SocketNotificationIntegrationTest.java` | `L1 - L115` | Live HTTP publish → TCP client test |
| `cloudflare/schema.sql` | `L1 - L108` | Cloudflare D1 relational SQLite schema |
| `cloudflare/seed.sql` | `L1 - L60` | Cloudflare D1 seed dataset |
| `cloudflare/worker.js` | `L1 - L1075` | Serverless Edge Worker REST + Web Crypto auth |
| `wrangler.jsonc` | `L1 - L29` | Cloudflare Workers + D1 + Assets config |
| `README.md` | `L1 - L170` | Setup, APIs, MySQL guide & test summary |
| `ACADEMIC_GUIDE.md` | `L1 - L223` | OOP mapping, comparisons & 15 viva Q&A |
| `PROGRESS.md` | `L1 - L174` | Phase-by-phase build log |
| `PROJECT_RULES.md` | `L1 - L9` | Engineering & accuracy constraints |
| `TEAM_CONTRIBUTIONS.md` | Full file | This 6-member ownership & PR guide |

---

## 3. GitHub Fork → Pull Request → Merge Workflow

All 6 folders live inside **`aegis-team-6-members.zip`** (`member-1/` through `member-6/`). Unzip once and send each `member-X/` folder to the corresponding teammate.

Because `sadmansakib-cmd/oop-lab-project` (`main`) currently already contains these files under the repo owner's commits, follow these steps so **all 6 teammates record real commits and code additions (`+`) in GitHub Contributors**:

1. **Leader (`sadmansakib-cmd`) creates a backup and clean starter `main` (or clean `team-submission` branch):**
   ```powershell
   git branch backup-complete-app
   git push origin backup-complete-app

   git checkout --orphan clean-starter
   git rm -rf .
   git checkout backup-complete-app -- .gitignore TEAM_CONTRIBUTIONS.md
   git commit -m "chore: initialize 6-member repository starter"
   git branch -M main
   git push -f origin main
   ```
2. **Each teammate (`member-1` through `member-6`):**
   - Clicks **Fork** on `https://github.com/sadmansakib-cmd/oop-lab-project` from their own GitHub account.
   - Clones their fork and creates a branch:
     ```powershell
     git clone https://github.com/<their-username>/oop-lab-project.git
     cd oop-lab-project
     git checkout -b feat/member-X
     ```
   - Copies **everything inside their assigned `member-X/` folder** straight into the root of their cloned repo (`oop-lab-project/`).
   - Commits and pushes from their GitHub account:
     ```powershell
     git add -A
     git commit -m "feat(member-X): contribute assigned OOP module and component"
     git push -u origin feat/member-X
     ```
   - Opens a **Pull Request** targeting `sadmansakib-cmd/oop-lab-project` (`main`).
3. **Leader merges all 6 PRs (`member-3` → `member-2` → `member-1` → `member-4` → `member-5` → `member-6`, or any order — zero merge conflicts!).**
4. **Pull and verify full build after merging:**
   ```powershell
   git pull origin main
   .\mvnw.cmd clean package
   ```
