This is our object oriented programming lab final project Aegis which is inspired by aci plc website.
link:https://aegis-group.pages.dev/

Corporate Portal (OOP Lab Project)

Spring Boot web application built as a 6-member OOP lab project. It covers public corporate content, role-based admin management, TCP socket notifications, and background task execution.

Project Structure

For clear contribution tracking, source files are organized into 6 member folders under the shared com.corporate package:

member-1/ — App entry point (CorporatePortalApplication), public REST API (PublicPortalController), DTOs (PortalDtos), global exception handling, and public portal frontend (index.html, CSS, JS).

member-2/ — Authentication (AuthController, AuthService), PBKDF2 password hashing (PasswordUtil), custom @RequireRole annotation & RoleAuthInterceptor, User hierarchy (Admin, Editor, Customer), AdminUserController, and admin panel UI (admin.html, admin.js).

member-3/ — Maven config (pom.xml, mvnw), AppConstants, database properties, and CRUD for BusinessDivision, Brand, and Product.

member-4/ — Publishable interface, News & Event models/services/controllers, and CorporateTaskThread (multithreading).

member-5/ — Department, Employee, and Inquiry CRUD, HealthController (/api/health), and TCP socket notification server (SocketServer, ClientHandler, NotificationService, NotificationClient).

member-6/ — DataSeeder, JUnit integration tests, Cloudflare D1/Worker files, and documentation.

OOP & Java Concepts Used

Inheritance & Polymorphism: Abstract User class extended by Admin, Editor, and Customer with overridden getAccessSummary() and getDisplayBadge().

Interfaces: Publishable implemented by News and Event; HandlerInterceptor (RoleAuthInterceptor); WebMvcConfigurer (WebConfig).

Custom Annotations & Reflection: @RequireRole checked at runtime by RoleAuthInterceptor.

Multithreading: CorporateTaskThread for async audit tasks and per-client ClientHandler threads in SocketServer.

Networking: TCP ServerSocket broadcasting real-time notifications.

Security: Salted PBKDF2-HMAC-SHA256 password hashing in PasswordUtil with constant-time verification (MessageDigest.isEqual).

