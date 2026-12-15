# DevConnect API — Lab 01 (Group C)

Spring Boot REST API for the **DevConnect** platform, completing both the **Developer** and **Project** modules end-to-end with DTOs at the API boundary, service-layer mapping, and Spring Data JPA persistence on PostgreSQL.

- **Group:** Group C
- **Base starter commit:** `7dd3080`
- **Postman Collection:** [`DevConnect_API.postman_collection.json`](./DevConnect_API.postman_collection.json)

---

## Setup & Database Configuration

### 1. Prerequisites
- Java 17+
- Maven (wrapper included: `mvnw` / `mvnw.cmd`)
- PostgreSQL running locally with a database created (e.g. `devconnectc`)

### 2. Environment Variables
Database credentials are configured via environment variables in `src/main/resources/application.properties` (no passwords are committed):

| Variable | Description | Example |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/devconnectc` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | *(your local password)* |

Set them in your shell or OS environment before running:

```powershell
# PowerShell example
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnectc"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your-password>"
```

### 3. Build & Run

```powershell
.\mvnw.cmd compile
.\mvnw.cmd spring-boot:run
```

The server starts on `http://localhost:8080` (configurable via `--server.port=<port>`).

---

## API Endpoints

### Developer Module (`/api/v1/developers`)

| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a new developer profile | `201 Created`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of a developer profile | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer profile | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive skill search | `200 OK` |

### Project Module (`/api/v1/projects`)

| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a new project (owner added as `ADMIN`) | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve a project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{projectId}` | Full update of a project | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of a project | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive tech-stack skill search | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned or joined by a developer | `200 OK`, `404 Not Found` |

---

## Request & Response DTO Contracts

### Developer DTOs
- **`CreateDeveloperRequest`** (`POST`) & **`ReplaceDeveloperRequest`** (`PUT`):
  - `name` (`String`), `phoneNumber` (`String`), `email` (`String`), `bio` (`String`), `city` (`String`), `githubUrl` (`String`), `linkedInUrl` (`String`), `yearsOfExperience` (`Double`), `skills` (`List<String>` — resolved case-insensitively to `Skill` entities, creating missing skills automatically).
  - On `PUT`, all mutable fields are replaced with the request values; `id`, `createdAt`, `ownedProjects`, and `joinedProjects` are preserved.
- **`PatchDeveloperRequest`** (`PATCH`):
  - Same fields as above. **Omitted or explicit `null` fields leave the existing database value unchanged**; only non-null fields are applied.
- **`DeveloperResponse`**:
  - `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills` (`List<String>`), `ownedProjectIds` (`List<Long>`), `joinedProjectIds` (`List<Long>`), `createdAt`, `updatedAt`.

### Project DTOs
- **Entity Model Note (`Project.techStack`):** The legacy `@ElementCollection` `skills` and `memberIds` fields from Lecture 4 were removed from `Project` so `Project.techStack` (`@ManyToMany` with `Skill`) and `Project.members` (`@OneToMany` with `ProjectMember`) are the single source of truth without table-name collisions on `project_members`.
- **Entity-to-DTO Mapping:** Handled by `DeveloperMapper` and `ProjectMapper` in `com.devconnect.DevConnect.mapper` (used by the service layer).
- **`CreateProjectRequest`** (`POST`):
  - `projectTitle` (`String`), `projectDescription` (`String`), `ownerDeveloperId` (`Long`, required — returns `400 Bad Request` if missing), `gitHubUrl` (`String`), `techStack` (`List<String>`), `memberIds` (`List<Long>`, optional — added as `MEMBER`; owner is automatically added as `ADMIN`).
- **`ReplaceProjectRequest`** (`PUT`):
  - `projectTitle`, `projectDescription`, `ownerDeveloperId`, `gitHubUrl`, `techStack` (`List<String>`).
  - **Null-title / null-owner behavior on `PUT`:** If `ownerDeveloperId` is `null`, the existing owner is retained. `projectTitle` and `projectDescription` are non-null database columns (`nullable = false`), so passing `null` for them on `PUT` fails at persistence.
  - **Owner-change behavior (`PUT` / `PATCH`):** When `ownerDeveloperId` changes to a different developer, the old owner is demoted to `MEMBER` and the new owner is promoted to `ADMIN` (or added as `ADMIN` if not yet in `members`).
- **`PatchProjectRequest`** (`PATCH`):
  - Same fields as `ReplaceProjectRequest`. **Omitted or explicit `null` fields leave the existing database value unchanged.** Applies the same owner-change membership sync when `ownerDeveloperId` changes.
- **`ProjectResponse`**:
  - `projectId`, `projectTitle`, `projectDescription`, `ownerDeveloperId`, `ownerName`, `gitHubUrl`, `techStack` (`List<String>`), `members` (`List<MemberSummary>` with `developerId`, `developerName`, `role`, `joinedAt`), `projectCreatedAt`.

---

## Verification & Checks Performed

All endpoints were verified against local PostgreSQL (`devconnectc`):
1. **Developer CRUD & Search:** Create (`201`), duplicate email/phone (`409`), list (`200`), get by ID (`200`), unknown ID (`404`), full `PUT` (`200`), partial `PATCH` with omitted and explicit `null` fields (`200`, untouched fields preserved), matching & non-matching skill search (`200`).
2. **Project CRUD & Queries:** Create with owner and members (`201`), unknown owner (`404`), duplicate title for same owner (`409`), list (`200`), get by ID (`200`), unknown ID (`404`), full `PUT` (`200`), partial `PATCH` (`200`), matching & non-matching skill search (`200`), projects by developer ID for both owner and member (`200`), unknown developer ID (`404`).
3. **Persistence Across Restart:** Restarted the Spring Boot application with `ddl-auto=update` and confirmed created/updated Developer and Project records remained intact in PostgreSQL.
4. **DTO Boundary Check:** Confirmed JSON responses contain no recursive entity relationships or raw JPA entities.

## Incomplete / Out-of-Scope Work
Per the Lab 01 specification, the following are intentionally not included:
- Bean Validation annotations (`@Valid`) and custom `@RestControllerAdvice` global exception handling
- Authentication / authorization
- Pagination
- `DELETE` endpoints (not listed in Lab 01's required operations)
