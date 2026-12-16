# DevConnect API — Lab 01

**Group:** Group B (`DevConnectGroupB`)  
**Stack:** Spring Boot 4.1.2, Java 17, Spring Data JPA, PostgreSQL, Bean Validation

---

## 1. Setup & Database Instructions

### Prerequisites
- Java 17+
- PostgreSQL (running on `localhost:5432`)
- Maven Wrapper (`mvnw` / `mvnw.cmd` included)

### Database Setup
1. Create the PostgreSQL database and user (matching your local `src/main/resources/application.properties`):
   ```sql
   CREATE DATABASE devconnect;
   CREATE USER devconnect_user WITH PASSWORD 'your_password';
   GRANT ALL PRIVILEGES ON DATABASE devconnect TO devconnect_user;
   ```
2. On PostgreSQL 15+, grant schema permissions on the `devconnect` database so Hibernate (`spring.jpa.hibernate.ddl-auto=update`) can create tables:
   ```sql
   GRANT ALL ON SCHEMA public TO devconnect_user;
   ALTER SCHEMA public OWNER TO devconnect_user;
   ```
3. Configure `src/main/resources/application.properties` locally (do not commit real/production passwords).

### Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
Server starts on `http://localhost:8080`.

---

## 2. Endpoint List

### Health & Status
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Basic health check | `200` |
| `GET` | `/api/v1/status` | Service status & timestamp | `200` |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers | `200`, `204` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200`, `404` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill name (case-insensitive) | `200`, `204` |
| `PUT` | `/api/v1/developers/{id}` | Full update of a developer | `200`, `404` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `200`, `404` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201`, `400`, `404` |
| `GET` | `/api/v1/projects` | List all projects | `200`, `204` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200`, `404` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Get projects owned by a developer | `200`, `204` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by skill name (case-insensitive) | `200`, `204` |
| `PUT` | `/api/v1/projects/{id}` | Full update of a project | `200`, `404` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200`, `404` |
| `DELETE` | `/api/v1/projects/{id}` | Delete a project by ID | `204`, `404` |

---

## 3. Request / Response Field Descriptions

### Developer DTOs
- **`CreateDeveloperRequestDTO`** (`POST /api/v1/developers`):
  - `name` (String, required, 2–100 chars)
  - `email` (String, required, valid email, unique)
  - `phoneNumber` (String, required, 10–15 digits, unique)
  - `bio` (String, required, max 2000 chars)
  - `yearsOfExperience` (Double, required, 0–60)
  - `gitHubUrl` (String, optional, valid GitHub username pattern)
  - `linkedInUrl` (String, optional, max 255 chars)
- **`UpdateDeveloperRequestDTO`** (`PUT`) & **`PatchDeveloperRequestDTO`** (`PATCH`):
  - `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<String>`), `linkedInUrl`, `gitHubUrl`, `yearsOfExperience`
  - **PUT vs PATCH:** `PUT` replaces all permitted fields (including `skills`); `PATCH` updates only non-null fields and leaves omitted/`null` fields unchanged. `developerId` and `createdAt` remain server-controlled.
- **`DeveloperResponseDTO`**:
  - `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `createdAt`, `updatedAt` (no nested entity graphs).

### Project DTOs
- **`CreateProjectRequestDTO`**, **`UpdateProjectRequestDTO`**, **`PatchProjectRequestDTO`**:
  - `title` (String), `description` (String), `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `ownerId` (Long — resolved via `DeveloperRepository`), `skills` (`List<String>`)
  - **PUT vs PATCH:** `PUT` replaces all fields; `PATCH` updates only non-null fields and leaves omitted/`null` fields unchanged. `projectId` and `createdAt` remain server-controlled.
- **`ProjectResponseDTO`**:
  - `projectId`, `title`, `description`, `status`, `owner` (`DeveloperSummaryDTO`: `developerId`, `name`, `email`), `skills` (`List<String>`), `createdAt`, `updatedAt`.

---

## 4. Checks Performed

All checks were executed against a running Spring Boot instance connected to PostgreSQL (`devconnect`):
- **Build check:** `.\mvnw.cmd clean compile` passed (`BUILD SUCCESS`, 28 source files compiled).
- **Developer checks:**
  - `POST /api/v1/developers` returned `201 Created` and persisted to PostgreSQL; duplicate email/phone returned `409 Conflict`.
  - `GET /api/v1/developers` and `GET /api/v1/developers/{id}` returned `200 OK` with DTO responses; unknown ID (`999999`) returned `404 Not Found`.
  - `PUT /api/v1/developers/{id}` updated all fields and resolved `skills` (`["Java", "SpringBoot"]`) while preserving `createdAt`.
  - `PATCH /api/v1/developers/{id}` updated only `bio` while keeping untouched fields unchanged.
  - `GET /api/v1/developers/search?skill=SpringBoot` returned `200 OK`; non-matching skill returned `204 No Content`.
- **Project checks:**
  - `POST /api/v1/projects` returned `201 Created` with bounded `DeveloperSummaryDTO` owner and resolved `skills`; missing `ownerId` returned `400 Bad Request`.
  - `GET /api/v1/projects`, `GET /api/v1/projects/{id}`, and `GET /api/v1/projects/developer/{developerId}` returned `200 OK`; unknown ID returned `404 Not Found`.
  - `PUT /api/v1/projects/{id}` updated all fields and `skills`; `PATCH /api/v1/projects/{id}` updated only `status` (`COMPLETED`) leaving other fields unchanged.
  - `GET /api/v1/projects/search?skill=PostgreSQL` returned `200 OK`; non-matching skill returned `204 No Content`.
  - `DELETE /api/v1/projects/{id}` returned `204 No Content`, and subsequent `GET /api/v1/projects/{id}` returned `404 Not Found`.

---

## 5. Notes / Incomplete Work

- All required Lab 01 endpoints for both **Developer** and **Project** modules are implemented end-to-end with DTOs and PostgreSQL JPA persistence.
- `CreateDeveloperRequestDTO` does not accept `skills` or `city` on initial creation (synced with starter DTO); skills and city can be added/updated via `PUT` or `PATCH`.
- `ProjectMember` enrollment/management endpoints are outside the scope of Lab 01.

---

## 6. API Request Checklist

1. `GET http://localhost:8080/health` → expect `200`
2. `POST http://localhost:8080/api/v1/developers` with `{ "name": "Alice", "email": "alice@example.com", "phoneNumber": "9876543210", "bio": "Java Dev", "yearsOfExperience": 3.0, "gitHubUrl": "alice-dev", "linkedInUrl": "https://linkedin.com/in/alice" }` → expect `201`
3. Repeat step 2 → expect `409`
4. `GET http://localhost:8080/api/v1/developers` → expect `200`
5. `GET http://localhost:8080/api/v1/developers/1` → expect `200`; `.../999999` → expect `404`
6. `PUT http://localhost:8080/api/v1/developers/1` with `{ "name": "Alice Updated", "email": "alice@example.com", "phoneNumber": "9876543210", "bio": "Spring Boot Dev", "city": "Bengaluru", "skills": ["Java", "SpringBoot"], "yearsOfExperience": 4.0 }` → expect `200`
7. `PATCH http://localhost:8080/api/v1/developers/1` with `{ "bio": "Patched Bio" }` → expect `200` (other fields unchanged)
8. `GET http://localhost:8080/api/v1/developers/search?skill=SpringBoot` → expect `200`; `?skill=Unknown` → expect `204`
9. `POST http://localhost:8080/api/v1/projects` with `{ "title": "DevConnect", "description": "API", "status": "OPEN", "ownerId": 1, "skills": ["Java", "SpringBoot"] }` → expect `201`
10. `GET http://localhost:8080/api/v1/projects` & `GET http://localhost:8080/api/v1/projects/1` → expect `200`; `.../999999` → expect `404`
11. `GET http://localhost:8080/api/v1/projects/developer/1` → expect `200`
12. `PUT http://localhost:8080/api/v1/projects/1` with `{ "title": "DevConnect v2", "description": "Updated", "status": "IN_PROGRESS", "ownerId": 1, "skills": ["Java", "PostgreSQL"] }` → expect `200`
13. `PATCH http://localhost:8080/api/v1/projects/1` with `{ "status": "COMPLETED" }` → expect `200`
14. `GET http://localhost:8080/api/v1/projects/search?skill=PostgreSQL` → expect `200`; `?skill=Unknown` → expect `204`
15. `DELETE http://localhost:8080/api/v1/projects/1` → expect `204`, then `GET .../1` → expect `404`
