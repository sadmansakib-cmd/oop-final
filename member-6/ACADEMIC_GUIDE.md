# Academic OOP & Systems Guide

This guide maps every Object-Oriented Programming (OOP), concurrency, database, and networking concept demonstrated in **Aegis Consolidated Industries (Academic OOP Demo Portal)** to exact source files, methods, and code snippets, followed by key architectural comparisons and 15 viva questions.

---

## 1. OOP & Java Concepts Mapped to Code

### 1.1 Abstract Class & Inheritance
- **Where:** `src/main/java/com/corporate/model/User.java` (abstract base class) -> `Admin.java`, `Editor.java`, `Customer.java`
- **Method:** `User.getAccessSummary()` (abstract contract implemented by each subclass)
```java
public abstract class User {
    public static final String PLATFORM_ORIGIN = "Aegis Consolidated Academic Demo Portal";
    public abstract String getAccessSummary();
}
```

### 1.2 `super()` Constructor Chaining
- **Where:** `src/main/java/com/corporate/model/Admin.java` (also `Editor.java`, `Customer.java`, `CorporateException.java`, `CorporateTaskThread.java`)
- **Method:** `Admin(String fullName, String email, String passwordHash, String adminLevel)`
```java
public Admin(String fullName, String email, String passwordHash, String adminLevel) {
    // super() chaining to abstract User constructor
    super(fullName, email, passwordHash, Role.ADMIN);
    this.adminLevel = (adminLevel == null || adminLevel.isBlank()) ? "SYSTEM_ADMIN" : adminLevel.trim();
}
```

### 1.3 `this()` Constructor Chaining
- **Where:** `src/main/java/com/corporate/model/News.java` (also `Event.java`, `Brand.java`)
- **Method:** `News(String title, String category, String content)`
```java
public News(String title, String category, String content) {
    // this() constructor chaining to full constructor
    this(title, category, content, "Corporate Communications Desk", false);
}
```

### 1.4 `this` Keyword
- **Where:** `src/main/java/com/corporate/model/Product.java` (also `User.java`, `Brand.java`)
- **Method:** `Product.adjustStock(int delta)` / `Product.setStockQuantity(int stockQuantity)`
```java
public void adjustStock(int delta) {
    this.setStockQuantity(this.stockQuantity + delta);
}
```

### 1.5 Interface & Runtime Polymorphism
- **Where:** `src/main/java/com/corporate/model/Publishable.java` (implemented by `News.java` and `Event.java`) -> `src/main/java/com/corporate/service/PublicationService.java`
- **Method:** `PublicationService.toPolymorphicDto(Publishable item)`
```java
private PublicationDto toPolymorphicDto(Publishable item) {
    // Interface calls: runtime polymorphism across News and Event
    return new PublicationDto(
            item.getId(), item.getPublicationType(), item.getHeadline(),
            item.getSummary(), item.isPublished(), item.formatPublicationLine());
}
```

### 1.6 Encapsulation & Validated Setters
- **Where:** `src/main/java/com/corporate/model/Product.java`
- **Method:** `Product.setPrice(BigDecimal price)` and `Product.setStockQuantity(int stockQuantity)`
```java
public void setPrice(BigDecimal price) {
    if (price == null || price.compareTo(MIN_PRICE) < 0) {
        throw new InvalidDomainDataException("Product price must be non-null and >= 0.");
    }
    this.price = price;
}
```

### 1.7 Composition (Has-A Ownership)
- **Where:** `BusinessDivision.java` -> `Brand.java` -> `Product.java`, and `Department.java` -> `Employee.java`
- **Method:** `BusinessDivision.addBrand(Brand brand)` (and `Brand.addProduct(Product)`, `Department.addEmployee(Employee)`)
```java
public void addBrand(Brand brand) {
    if (brand == null) {
        throw new InvalidDomainDataException("Brand cannot be null.");
    }
    if (!this.brands.contains(brand)) { this.brands.add(brand); }
    brand.setDivision(this);
}
```

### 1.8 Method Overloading (Compile-Time Polymorphism)
- **Where:** `src/main/java/com/corporate/service/NewsService.java`
- **Methods:** `NewsService.searchNews(String keyword)` and `NewsService.searchNews(String keyword, String category)`
```java
public List<NewsResponse> searchNews(String keyword) { ... }

public List<NewsResponse> searchNews(String keyword, String category) {
    if (category == null || category.isBlank()) {
        return searchNews(keyword);
    }
    return this.newsRepository.searchPublishedByKeywordAndCategory(normalizedKeyword, category.trim())
            .stream().map(this::toResponse).toList();
}
```

### 1.9 Method Overriding (Runtime Dispatch)
- **Where:** `src/main/java/com/corporate/model/Admin.java` (overriding `User.getDisplayBadge()` and `User.getAccessSummary()`)
- **Method:** `Admin.getDisplayBadge()`
```java
@Override
public String getDisplayBadge() {
    return super.getDisplayBadge() + " - " + this.adminLevel;
}
```

### 1.10 `static` Fields & Methods
- **Where:** `src/main/java/com/corporate/model/User.java` and `src/main/java/com/corporate/config/PasswordUtil.java`
- **Method:** `User.getCreatedUserCount()` and `PasswordUtil.hashPassword(String)`
```java
private static final AtomicInteger CREATED_USER_COUNT = new AtomicInteger(0);

public static int getCreatedUserCount() {
    return CREATED_USER_COUNT.get();
}
```

### 1.11 `final` Classes, Constants & Methods
- **Where:** `src/main/java/com/corporate/config/AppConstants.java` (`final class`), `src/main/java/com/corporate/model/User.java` (`final` method), `Product.java` (`static final`)
- **Method:** `User.getPlatformOrigin()`
```java
public final String getPlatformOrigin() {
    return PLATFORM_ORIGIN;
}
```

### 1.12 Custom Exception Hierarchy & Global Handler
- **Where:** `src/main/java/com/corporate/exception/CorporateException.java`, `InvalidDomainDataException.java`, `GlobalExceptionHandler.java`
- **Method:** `GlobalExceptionHandler.handleDomainData(InvalidDomainDataException, HttpServletRequest)`
```java
@ExceptionHandler(InvalidDomainDataException.class)
public ResponseEntity<ApiErrorResponse> handleDomainData(
        InvalidDomainDataException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.BAD_REQUEST, ex.getErrorCode(), ex.getMessage(), request);
}
```

### 1.13 Multithreading (`Thread` & `Runnable` + `ExecutorService`)
- **Where:** `src/main/java/com/corporate/service/CorporateTaskThread.java` (extends `Thread`) and `src/main/java/com/corporate/network/ClientHandler.java` (implements `Runnable`)
- **Method:** `CorporateTaskThread.run()`
```java
@Override
public void run() {
    String entry = Instant.now() + " [" + Thread.currentThread().getName() + "] "
            + this.taskLabel + ": " + this.detail;
    AUDIT_LOG.add(entry);
    COMPLETED_TASKS.incrementAndGet();
}
```

### 1.14 TCP Socket Programming (`ServerSocket` & `Socket`)
- **Where:** `src/main/java/com/corporate/network/SocketServer.java` and `src/main/java/com/corporate/network/NotificationClient.java`
- **Method:** `SocketServer.acceptLoop()` and `NotificationClient.start()`
```java
Socket clientSocket = server.accept();
String clientId = "client-" + this.clientSequence.incrementAndGet() + "-" + clientSocket.getPort();
ClientHandler handler = new ClientHandler(clientSocket, clientId, this.notificationService);
this.notificationService.registerClient(handler);
executor.execute(handler);
```

### 1.15 Enums & Java `record` DTOs
- **Where:** `src/main/java/com/corporate/model/Role.java`, `InquiryStatus.java`, `src/main/java/com/corporate/service/PortalDtos.java`
- **Type:** `PortalDtos.LoginRequest` / `InquiryStatus`
```java
public record LoginRequest(
        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email,
        @NotBlank(message = "Password is required") String password
) {}
```

---

## 2. Key Technical Comparisons

| Comparison | Option A | Option B | How Used in This Project |
|---|---|---|---|
| **Overloading vs Overriding** | **Overloading:** Same method name, different parameter list in the same class; resolved at **compile time**. | **Overriding:** Subclass redefines an inherited method with the exact same signature (`@Override`); resolved at **runtime** via dynamic dispatch. | `NewsService.searchNews(keyword)` vs `searchNews(keyword, category)` (overloading); `Admin.getAccessSummary()` vs `User.getAccessSummary()` (overriding). |
| **Abstract Class vs Interface** | **Abstract Class:** Can hold instance fields, constructors, state, and concrete + abstract methods; single inheritance (`extends`). | **Interface:** Pure behavioral contract (`implements`), supports multiple inheritance of type; ideal for unrelated classes sharing behavior. | `User` holds shared `fullName`, `email`, `passwordHash`, and constructor validation; `Publishable` unifies unrelated `News` and `Event` entities. |
| **Inheritance vs Composition** | **Inheritance (`is-a`):** Subclass specializes a parent type; tightly coupled to parent hierarchy. | **Composition (`has-a`):** Parent object owns and manages lifecycle of child objects; flexible and modular. | `Admin is-a User` uses inheritance; `BusinessDivision has-a Brand`, `Brand has-a Product`, and `Department has-a Employee` use composition. |
| **JDBC vs JPA** | **JDBC:** Low-level API using raw SQL strings, `Connection`, `PreparedStatement`, and manual `ResultSet` mapping. | **JPA (Hibernate + Spring Data):** Object-Relational Mapping (ORM) mapping Java classes/relationships (`@Entity`, `@OneToMany`) to tables and generating SQL/DDL automatically. | Spring Data JPA manages all 9 repositories and Hibernate (`ddl-auto=update`) generates schema on H2 or MySQL over the underlying JDBC driver. |
| **HTTP vs TCP** | **HTTP:** Application-layer request/response protocol; client initiates each request (REST APIs on port `8080`). | **TCP:** Transport-layer, full-duplex, connection-oriented byte stream; enables persistent server-to-client push once connected (port `9090`). | Web UI & curl use HTTP REST (`/api/...`); `SocketServer` pushes `NEW_NEWS_PUBLISHED` instantaneously over long-lived TCP sockets. |
| **`ServerSocket` vs `Socket`** | **`ServerSocket`:** Server-side listener bound to a port (`9090`); waits for incoming connections via `accept()`. | **`Socket`:** Represents an active connected endpoint between server (`ClientHandler`) and client (`NotificationClient`) carrying input/output streams. | `SocketServer` holds one `ServerSocket`, and `accept()` returns a new `Socket` per connected `NotificationClient`. |
| **Multithreading (`Thread` vs `Runnable` + `ExecutorService`)** | **Extending `Thread`:** Simple one-off async worker, but consumes the class's single inheritance slot. | **Implementing `Runnable` + `ExecutorService`:** Separates task from thread execution and reuses pooled threads cleanly. | `CorporateTaskThread extends Thread` logs async publication audits; `ClientHandler implements Runnable` runs inside `Executors.newCachedThreadPool(...)`. |

---

## 3. 15 Viva Questions & Answers

1. **Why is `User` declared `abstract` instead of a concrete class?**
   To prevent instantiating a generic `User` without a concrete role (`Admin`, `Editor`, `Customer`) and to force every subclass to implement `getAccessSummary()`.
2. **How does `super()` work in `Admin`, `Editor`, and `Customer`?**
   Each subclass constructor passes common fields (`fullName`, `email`, `passwordHash`, `Role`) to `User`'s `protected` constructor, which validates them via setters and increments `CREATED_USER_COUNT`.
3. **Why did you use `this()` in `News` and `Brand`?**
   To chain convenience constructors to the primary constructor so validation and default initialization logic exist in one place without duplication.
4. **How is runtime polymorphism demonstrated with `Publishable`?**
   `PublicationService.listPublishedStream()` stores both `News` and `Event` objects in a `List<Publishable>` and calls `getPublicationType()`, `getHeadline()`, and `formatPublicationLine()`, executing each class's overridden implementation at runtime.
5. **Where is encapsulation enforced beyond private fields?**
   In `Product` (`setPrice`, `setStockQuantity`, `setSku`), `News`, `Event`, and `User`, setters validate invariants and throw `InvalidDomainDataException` if invalid values are passed—even from constructors—and collections return `Collections.unmodifiableList(...)`.
6. **Why use composition for `BusinessDivision` -> `Brand` -> `Product` instead of inheritance?**
   A `Product` is not a specialized `Brand`; it belongs to a `Brand`. Composition (`@OneToMany` with `cascade = CascadeType.ALL` and `orphanRemoval = true`) models real ownership cleanly.
7. **Where is method overloading used and how does the controller invoke it?**
   `NewsService` overloads `searchNews(String keyword)` and `searchNews(String keyword, String category)`. `PublicPortalController.searchPublishedNews` calls the 1-arg version when `category` is blank and the 2-arg version otherwise.
8. **Why is `getPlatformOrigin()` marked `final` in `User`, and why is `AppConstants` a `final` class?**
   Marking `getPlatformOrigin()` `final` prevents subclasses from altering the platform origin string; marking `AppConstants` `final` with a private constructor prevents subclassing or instantiation of a pure constants holder.
9. **How is `static` used meaningfully in the project?**
   `User.CREATED_USER_COUNT` tracks total user instances created across all subclasses using `AtomicInteger`, and `PasswordUtil` provides stateless `static` PBKDF2 hashing helpers.
10. **How are domain exceptions converted into structured HTTP error responses?**
    `GlobalExceptionHandler` (`@RestControllerAdvice`) catches `CorporateException` subclasses (`InvalidDomainDataException` -> `400`, `UnauthorizedException` -> `401`, `ForbiddenException` -> `403`, `ResourceNotFoundException` -> `404`) and returns `ApiErrorResponse`.
11. **Why is role security enforced on the backend (`RoleAuthInterceptor`) rather than only hiding buttons in JavaScript?**
    Anyone can call REST endpoints directly using `curl` or DevTools. `RoleAuthInterceptor` checks `@RequireRole` on every `/api/**` handler method before execution, returning `403 Forbidden` if an `EDITOR` calls `/api/admin/users` or any `DELETE` endpoint.
12. **What happens if a database transaction rolls back while publishing news—would TCP clients still receive a broadcast?**
    No. `NewsService.notifyAfterCommit()` registers a `TransactionSynchronization.afterCommit()` callback so `NotificationService.broadcastNewsPublished()` runs only after the DB commit succeeds.
13. **How does `SocketServer` handle multiple `NotificationClient` connections concurrently without blocking?**
    A dedicated acceptor thread (`tcp-socket-acceptor`) calls `serverSocket.accept()`, wraps each accepted `Socket` in a `ClientHandler`, registers it in `NotificationService`, and submits it to an `ExecutorService` thread pool.
14. **How does the server avoid crashing when one TCP client disconnects abruptly?**
    `NotificationService` stores handlers in a thread-safe `CopyOnWriteArrayList`. If `sendMessage()` hits an `IOException` or `readLine()` sees disconnect/EOF, `ClientHandler.close()` idempotently closes streams/socket and unregisters only that client.
15. **How does switching between H2 and MySQL work without changing Java code?**
    Spring Data JPA repositories depend on JPA interfaces rather than vendor SQL. Activating `--spring.profiles.active=mysql` overrides datasource properties via `application-mysql.properties` and switches the JDBC driver to `com.mysql.cj.jdbc.Driver` while keeping `ddl-auto=update`.
