# Parihara

**Parihara** is a Spring Boot-based backend application for submitting and managing citizen complaints to government authorities. It provides user authentication (JWT), role-based access (user/admin), complaint lifecycle management, category management, and image uploads via Cloudinary.

---

## Table of Contents

- [Features](#features) ✅
- [Tech Stack](#tech-stack) 🔧
- [Requirements](#requirements) 📋
- [Quick Start](#quick-start) ⚡️
- [Configuration](#configuration) 🔐
- [Running & Building](#running--building) 🛠️
- [API Overview](#api-overview) 🧭
- [Testing](#testing) ✅
- [Contributing](#contributing) 🤝
- [License](#license) 📄
- [Maintainers / Support](#maintainers--support) 📬

---

## Features

- User registration & authentication (JWT based)
- Role-based authorization (ADMIN / USER)
- Create, list, view and withdraw complaints
- Category management (create, list, delete)
- Image upload and storage via Cloudinary
- PostgreSQL persistence with Spring Data JPA
- Profiles for `dev`, `test`, and `prod`

## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Security (JWT)
- Spring Data JPA (Hibernate)
- PostgreSQL
- Cloudinary for media storage
- Maven for build

## Requirements

- Java 17
- Maven 3.6+
- PostgreSQL (or any JDBC-compatible DB configured in `application.yml`)
- Cloudinary account (for image uploads)

## Quick Start

1. Clone the repository:

```bash
git clone https://github.com/SubramanyaKS/parihara-backend
cd parihara-backend
```

2. Create environment variables required by `src/main/resources/application.yml` (see Configuration below).

3. Run the application:

```bash
# run with Maven
mvn spring-boot:run

# or build then run jar
mvn clean package -DskipTests
java -jar target/parihara-0.0.1-SNAPSHOT.jar
```

You can activate a profile by setting `-Dspring.profiles.active=dev|test|prod` or via environment variables.

## Configuration

This project reads sensitive values from environment variables referenced in `src/main/resources/application.yml`:

- `DATABASE_URL` (jdbc url)
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`
- `JWT_SECRET`
- `CLOUDINARY_CLOUD_NAME`
- `CLOUDINARY_API_KEY`
- `CLOUDINARY_API_SECRET`

Example `.env` (do NOT commit this file):

```dotenv
DATABASE_URL=jdbc:postgresql://localhost:5432/<your-database>
DATABASE_USERNAME=<your db username>
DATABASE_PASSWORD=changeme
JWT_SECRET=replace_with_secure_random_value
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
```

> Note: `spring.jpa.hibernate.ddl-auto=update` is configured: convenient for development but not recommended for production migrations—use a migration tool such as Flyway or Liquibase for production.

## Running & Building

- Build: `mvn clean package`
- Run: `mvn spring-boot:run` or `java -jar target/parihara-0.0.1-SNAPSHOT.jar`
- Run with profile: `-Dspring.profiles.active=dev`

## API Overview

Base path: `/api/v1`

Auth:
- `POST /api/v1/auth/users/register` — Register a new user. Body: `UserRequestDTO` JSON.
- `POST /api/v1/auth/users/login` — Login. Body: `AuthRequestDTO` JSON. Returns a JWT string.

Users (admin scoped):
- `GET /api/v1/auth/users/admin/all` — List all users (requires `ADMIN`).
- `GET /api/v1/auth/users/{id}` — Get single user by id.
- `DELETE /api/v1/auth/users/{id}` — Delete a user.

Complaints:
- `POST /api/v1/complaint/raise` — Raise a complaint (multipart/form-data):
  - `complaint` (JSON string — `ComplaintRequestDTO`) and optional `images` (file)
- `GET /api/v1/complaint/all` — List all complaints
- `GET /api/v1/complaint/{complaintId}` — Retrieve complaint by id
- `GET /api/v1/complaint/user/{userId}` — Complaints by user
- `DELETE /api/v1/complaint/{complaintId}` — Withdraw complaint

Categories:
- `POST /api/v1/category/add` — Add a category
- `GET /api/v1/category/all` — List categories
- `DELETE /api/v1/category/{categoryId}` — Delete category

Authentication:
- Protected endpoints require the `Authorization` header: `Authorization: Bearer <JWT_TOKEN>`

## Testing

- Unit & integration: `mvn test`
- Add tests in `src/test/java` following existing patterns.

## Contributing

Thanks for considering contributing! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch: `git checkout -b feat/your-feature`
3. Commit changes with clear messages
4. Open a Pull Request with a description of the change

Please open issues for bugs or feature requests. Consider adding tests for any bug fixes or features.

## License

This repository does not currently contain a `LICENSE` file. Add a license (for example, the [MIT License](https://opensource.org/licenses/MIT)) to make the project open-source-friendly.

## Maintainers / Support

If you need help or want to contribute, please open an issue in this repository.

---

Thank you for using Parihara — contributions and feedback are welcome! 🎉
