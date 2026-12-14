# TELVORA – Smart Telecommunication Service Management System

Sistem manajemen layanan telekomunikasi: memantau **provider, pulsa (info), paket data, kuota, dan masa aktif**
beserta status layanan. Bukan marketplace/toko dan bukan dompet digital (pulsa hanya informasi saldo; aktivasi paket
hanya mencatat kuota & masa aktif).

Stack: Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC (JdbcTemplate) + PostgreSQL, BCrypt, JUnit 5 + JaCoCo, H2 (test).

## Menjalankan
1. Buat database PostgreSQL `proyek_pbo2026_telvora`.
2. `cp .env.example .env` lalu sesuaikan DB_*, ROOT_*, OPENAI_*.
3. Sekali saja, buat Maven Wrapper: `mvn -N wrapper:wrapper` (atau pakai `mvn` langsung).
4. Jalankan: `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`) → http://localhost:8080
5. Login admin dari ROOT_USERNAME / ROOT_PASSWORD (default `admin` / `admin12345`).
   Data contoh (provider, paket, 5 layanan dengan berbagai status) dibuat otomatis, idempoten.

Test + coverage: `./mvnw clean verify` (laporan: `target/site/jacoco/index.html`).

## Arsitektur (Clean Architecture, dependency mengarah ke dalam)
```
domain      entity, exception, port repository (tanpa Spring/Vaadin/JDBC)
usecase     aturan bisnis (Auth, User, Provider, DataPackage, ServiceLine, TelecomAi, SeedData)
adapter     ai | presenter | repository (JDBC + in-memory) | security (BCrypt) | storage
framework   auth (sesi) | view (Vaadin)
config      AppConfig (composition root) + UploadsResourceConfig
```

## Rute
| Rute | Akses |
|---|---|
| /login, /register | publik |
| / (Dashboard Layanan), /activities, /packages, /profile | USER, ADMIN |
| /providers, /users, /user-services/{id} | ADMIN |

Admin juga mengelola katalog paket dan memakai **Generate AI** (rekomendasi paket → pratinjau → Terapkan).
