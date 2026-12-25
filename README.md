# MicroTaskHub-PostgreSQL

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)

MicroTaskHub-PostgreSQL is a full-stack task and role-based access control (RBAC) web application built with Spring Boot 4.0.6 (Java 21), PostgreSQL, and React 19 + Vite 8. It is the most feature-complete iteration in the MicroTaskHub (`mth`) repository lineage, adding HttpOnly cookie-based JWT sessions, database-backed logout invalidation, composite role-menu mappings (`@IdClass`), full task CRUD, and profile JWT persistence.

---

## Key Features

- **Cookie-Based JWT Authentication & Session Revocation:** Sign-in issues an HMAC-signed JWT stored in an `HttpOnly`, `SameSite=Lax` cookie (and returned in the JSON body) and persisted on the `Users` record. `/authservice/uinfo` validates both the JWT signature and database token equality; `/authservice/logout` clears both the cookie and stored DB token.
- **Role & Dynamic Menu Management:** Create and list roles and menus, map menus to roles via composite-key entity `Rolesmapping` (`@IdClass(RolesmappingId.class)`), and load role-specific navigation menus on login.
- **Task Management CRUD:** Create, list, filter by assigned user, update, and delete tasks with priority, status, assignee, assigner, date, and time fields (`/taskservice/tasks`).
- **User Administration:** List users and toggle active/inactive account status (inactive accounts receive HTTP `403` on sign-in).
- **Profile JWT Generator & Verifier:** Authenticated endpoints (`generateprofilejwt`, `verifyprofilejwt`) that persist generated tokens in the `JwtTokens` table and verify database ownership.
- **OpenAPI / Swagger UI:** `springdoc-openapi-starter-webmvc-ui` 3.0.2 included in `pom.xml`.
- **Vite Dev Proxy:** `frontend/vite.config.js` proxies `/authservice` and `/taskservice` requests to `http://localhost:8000`.

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4.0.6 (`war`), Spring WebMVC, Spring Data JPA, `jjwt` 0.13.0, `springdoc-openapi-starter-webmvc-ui` 3.0.2, Maven Wrapper |
| Database | PostgreSQL (`sec913mth`, `ddl-auto=update`) |
| Frontend | React 19.2, React Router DOM 7.14, Vite 8.0, ESLint 9.39 |

*Note: `spring-boot-starter-mail` is declared in `pom.xml` but is not used in the codebase.*

---

## System Architecture

```mermaid
flowchart LR
    UI["React 19 SPA (Vite :5173)"]
    Proxy["Vite Dev Proxy (/authservice, /taskservice)"]
    API["Spring Boot 4.0.6 API (:8000)"]
    DB[("PostgreSQL (sec913mth)")]

    UI --> Proxy --> API
    API -->|Spring Data JPA| DB
```

### REST Endpoints

| Controller | Base Path | Endpoints |
|---|---|---|
| `UsersController` | `/authservice` | `POST /signup`, `POST /signin`, `GET /uinfo`, `POST /logout`, `POST /generateprofilejwt`, `POST /verifyprofilejwt`, `GET /listusers`, `POST /updateuserstatus`, `GET /test` |
| `RolesController` | `/authservice` | `GET /roles`, `GET /menus`, `GET /rolemenus/{role}`, `POST /addrole`, `POST /addmenu`, `POST /maprolemenus` |
| `Taskcontroller` | `/taskservice` | `POST /tasks`, `GET /tasks`, `GET /tasks/assigned?user=`, `PUT /tasks/{id}`, `DELETE /tasks/{id}` |

### Database Entities

`Users` (includes persisted `token`), `Roles`, `Menus`, `Rolesmapping` (`@IdClass(RolesmappingId.class)`), `Task`, `JwtTokens`.

---

## Project Structure

```text
MicroTaskHub-PostgreSQL/
├── backend/coreservices/
│   ├── src/main/java/mth/
│   │   ├── controller/        # UsersController, RolesController, Taskcontroller
│   │   ├── models/            # Users, Roles, Menus, Rolesmapping, RolesmappingId, Task, JwtTokens
│   │   ├── repository/        # Spring Data JPA repositories
│   │   ├── services/          # JwtService, UsersService, RolesService, TaskService
│   │   ├── CoreservicesApplication.java
│   │   └── ServletInitializer.java
│   ├── src/main/resources/application.properties
│   ├── src/test/java/mth/CoreservicesApplicationTests.java
│   ├── Readme.txt             # Manual SQL seed instructions
│   ├── mvnw / mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── public/                # UI icons
│   ├── src/
│   │   ├── components/        # Home.jsx, Landing.jsx, ProgressBar.jsx
│   │   ├── App.jsx
│   │   ├── lib.js
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
└── README.md
```

---

## Prerequisites

- **JDK 21+**
- **PostgreSQL** with a database named `sec913mth`
- **Node.js 18+** and `npm`

---

## Installation and Setup

### 1. Clone and configure database

```bash
git clone https://github.com/tarunkartikeya/MicroTaskHub-PostgreSQL.git
cd MicroTaskHub-PostgreSQL
```

Create a PostgreSQL database named `sec913mth` and update local credentials in `backend/coreservices/src/main/resources/application.properties` (do not commit real passwords). Refer to `backend/coreservices/Readme.txt` for manual table seed data.

### 2. Start the backend (`http://localhost:8000`)

```bash
cd backend/coreservices
# Windows
.\mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

### 3. Start the frontend (`http://localhost:5173`)

```bash
cd frontend
npm install
npm run dev
```

*(Note: Full runtime execution was not performed during this audit because no local PostgreSQL instance was started.)*

---

## Environment Variables

No environment variables are currently wired; database connection settings are hardcoded in `backend/coreservices/src/main/resources/application.properties`. Recommended externalization placeholders:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/sec913mth
SPRING_DATASOURCE_USERNAME=<db_user>
SPRING_DATASOURCE_PASSWORD=<db_password>
JWT_SECRET=<random-256-bit-secret>
OPENWEATHER_API_KEY=<optional-weather-key>
```

---

## Testing and Validation

- Only the default empty Spring Boot `contextLoads()` test exists (`CoreservicesApplicationTests.java`).
- No controller, service, integration, or frontend tests are implemented.
- **Audit Note:** Build/tests were not executed locally (requires PostgreSQL runtime).

---

## Known Security Issues and Limitations

Do **not** deploy this repository publicly or to production without resolving the following findings from source-code review:

1. **Unauthenticated user data exposure:** `GET /authservice/listusers` has no auth check and returns raw `Users` entities without `@JsonIgnore` or a DTO projection, exposing user passwords and active session tokens.
2. **Hardcoded secrets and credentials:** Database credentials (`application.properties`), JWT signing key (`JwtService.java`), and a third-party weather API key (`frontend/src/components/Landing.jsx`) are hardcoded in source.
3. **Plaintext passwords:** Passwords are stored and queried in plaintext (`UsersService.java`, `UsersRepository.java`) without BCrypt/Argon2 hashing.
4. **Privilege escalation on signup:** `UsersService.signup()` trusts the client-supplied `role` field.
5. **Unauthenticated mutations:** `POST /authservice/updateuserstatus`, all `RolesController` endpoints, and all `Taskcontroller` endpoints lack authentication/RBAC checks and use wildcard CORS (`*`).
6. **Cookie flag missing:** Auth cookie omits `secure(true)` (acceptable only for local HTTP development).
7. **Missing backend endpoint & widget bug:** `Home.jsx` calls `POST /authservice/resetpassword` (not implemented). `Landing.jsx` requests browser geolocation but hardcodes the weather query city.
8. **Repository hygiene:** Committed build/dev artifacts exist (`backend/coreservices/bin/`, `frontend/dist/`, `frontend/vite-*.log`), `frontend/.gitignore` is missing, and non-professional media assets (`fahhhhh.mp3`, `okbye.mp4`) are tracked in `frontend/`.

---

## Future Improvements

- Add Spring Security with BCrypt password hashing and strict `@PreAuthorize` guards across all user, role, and task endpoints.
- Return DTO projections from `/authservice/listusers` (never expose password hashes or session tokens).
- Externalize database credentials, JWT signing key, and weather API key to environment variables and rotate all committed keys.
- Remove `bin/`, `dist/`, log files, and non-professional media assets; add `frontend/.gitignore`.
- Implement `/authservice/resetpassword` and add unit/integration tests with Testcontainers or H2.

---

## Contributors

- **Bhavana Tarun Bala Anjani Kartikeya** (`tarunkartikeya` / `klu-2500030890`) — sole contributor in git history (1 commit).

---

## License

No `LICENSE` file is currently present in this repository. All rights reserved by the author until a license is added.
