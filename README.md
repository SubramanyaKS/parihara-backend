# Parihara Backend

**Parihara** is a Spring Boot 3.5 (Java 17) REST API backend for citizen grievance reporting and municipal resolution. It powers:
- **Parihara Mobile (Flutter)** — for **Citizens (`USER`)**
- **Parihara Web (Next.js)** — for **Field Officers (`OFFICER`)** and **Admins (`ADMIN`)**

---

## Features

- **Authentication & Sessions:**
  - Short-lived JWT access tokens (15 min default) + SHA-256 hashed rotating refresh tokens (30 days default) with reuse detection
  - Role-based access control (`USER`, `OFFICER`, `ADMIN`) and resource ownership checks
  - Admin bootstrap seeder via environment variables
  - Profile editing, Cloudinary avatar upload, password change, logout & logout-all-devices
- **Citizen Complaint Lifecycle:**
  - Raise complaints with optional Cloudinary image upload, GPS coordinates (`latitude`, `longitude`), and automatic SLA deadline calculation
  - Community feed with search (`q`), filters (`categoryId`, `status`, `severity`), sorting, pagination, and `upvotedByMe` indicator
  - Per-user toggle upvoting, comments thread, status history timeline, post-resolution rating & feedback (1–5), reopen, and withdraw
- **Officer & Admin Operations:**
  - Officer assigned queue (`/assigned-to-me`) sorted by earliest SLA deadline
  - Assign / reassign officers, update complaint status, and resolve with Cloudinary proof photo + resolution note
  - Full CRUD for Categories, Departments, and Wards
  - Officer account creation, role management, and account enable/disable (with automatic session revocation)
  - Role-scoped Dashboard Analytics API (`/api/v1/dashboard/stats`)
- **Observability & Docs:** Swagger/OpenAPI UI (`/swagger-ui.html`), Spring Boot Actuator (`/actuator/health`), Docker & Docker Compose support.

---

## Tech Stack

- **Java 17**, **Spring Boot 3.5.5**
- **Spring Security** (Stateless JWT + Refresh Tokens + `@EnableMethodSecurity`)
- **Spring Data JPA (Hibernate)** + **PostgreSQL 15+**
- **Cloudinary** (complaint photos, resolution proofs, user avatars)
- **SpringDoc OpenAPI 2.8** (Swagger UI)
- **Maven** & **Docker**

---

## Prerequisites

- Java 17+
- Maven 3.9+ (or use the included `./mvnw` / `.\mvnw.cmd` wrapper)
- PostgreSQL 15+
- Cloudinary account

---

## Configuration (`.env`)

Create a `.env` file in the project root (`parihara/.env` — never commit this file):

```dotenv
DATABASE_URL=jdbc:postgresql://localhost:5432/parihara
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=your_db_password

# Base64-encoded 256-bit+ secret
JWT_SECRET=your_base64_encoded_secret_key
JWT_EXPIRATION_MS=900000
JWT_REFRESH_EXPIRATION_MS=2592000000

CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret

# Comma-separated browser origins for Parihara Web
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173

# Optional: bootstrap initial ADMIN user on first startup
ADMIN_BOOTSTRAP_ENABLED=true
ADMIN_USERNAME=admin
ADMIN_EMAIL=admin@parihara.local
ADMIN_PHONE=9999999999
ADMIN_PASSWORD=Admin@1234
```

> **Note:** `JPA_DDL_AUTO` defaults to `update` in `application.yml` for local development and is locked to `validate` in `application-prod.yml`.

---

## Running Locally

### With Maven Wrapper
```bash
# Default profile (port 8080)
./mvnw spring-boot:run

# Dev profile (port 8081)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### With Docker Compose
```bash
docker compose up --build
```

### Seed Demo Categories (Optional)
An idempotent PostgreSQL seed script with 10 starter categories is provided:
```bash
psql -U <DATABASE_USERNAME> -d parihara -f src/main/resources/sql/seed_categories.sql
```

---

## API Overview

Full request/response schemas and Flutter integration examples are documented in **[API_CONTRACT.md](API_CONTRACT.md)**.

| Module | Base Path | Highlights |
| :--- | :--- | :--- |
| **Auth & Users** | `/api/v1/auth/users` | `/register`, `/login`, `/refresh`, `/logout`, `/logout-all`, `/me`, `/me/avatar`, `/change-password`, `/admin/all`, `/admin/officers`, `/admin/{id}/role`, `/admin/{id}/status` |
| **Complaints** | `/api/v1/complaint` | `/raise` (multipart), `/feed`, `/my`, `/all`, `/assigned-to-me`, `/{id}`, `/{id}/assign`, `/{id}/status`, `/{id}/resolve` (multipart), `/{id}/upvote`, `/{id}/comments`, `/{id}/history`, `/{id}/feedback`, `/{id}/reopen` |
| **Categories** | `/api/v1/category` | `/all`, `/admin/add`, `/admin/{id}` |
| **Departments** | `/api/v1/departments` | `/all`, `/admin/add`, `/admin/{id}` |
| **Wards** | `/api/v1/wards` | `/all`, `/admin/add`, `/admin/{id}` |
| **Dashboard** | `/api/v1/dashboard` | `/stats` (`ADMIN` / `OFFICER`) |

Interactive Swagger docs: `http://localhost:8080/swagger-ui.html`

---

## Testing

Run the unit test suite (25 tests):
```bash
./mvnw test "-Dtest=ComplaintMapperTest,UserMapperTest,ComplaintServiceImplTest,RefreshTokenServiceImplTest,DashboardServiceImplTest"
```

---

## Additional Documentation

- [API_CONTRACT.md](API_CONTRACT.md) — Complete REST API specification for Flutter & Web clients
- [FLUTTER_CITIZEN_GUIDE.md](FLUTTER_CITIZEN_GUIDE.md) — Flutter Citizen app models, screens, and Dio integration snippets
- [ROADMAP.md](ROADMAP.md) — Prioritized roadmap (P0 → P3) for future milestones
