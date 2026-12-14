# DevConnect Backend — Complete Project Guide (Lab 01)

> **Group:** Group B  
> **Stack:** Spring Boot 4.1.2 | Java 17 | Spring Data JPA | Hibernate ORM | PostgreSQL  
> **Base URL:** `http://localhost:8080`

---

## 1. High-Level Architecture (Why & How)

Is project mein **4-Layer Architecture** follow kiya gaya hai taaki har layer ka kaam alag aur clean rahe:

1. **Controller Layer (`controller/`)**: Sirf HTTP requests receive karta hai, **DTOs** accept/return karta hai, aur Service ko delegate karta hai. Persistence entities (`Developer`, `Project`) kabhi bhi controller boundary ke bahar expose nahi hoti.
2. **DTO Layer (`dto/`)**: API ka contract define karta hai. Request DTOs input control karte hain (IDs aur `createdAt` user se nahi lete), aur Response DTOs infinite JSON recursion (`Developer -> ownedProjects -> owner -> ...`) ko rokhte hain.
3. **Service Layer (`service/`, `service/Impl/`)**: Business logic, duplicate checks, relationship resolution (`ownerId` → `Developer`, skill names → `Skill`), `@Transactional` boundaries, aur Entity ↔ DTO mapping yahan hoti hai.
4. **Repository Layer (`repository/`)**: `JpaRepository` ke through PostgreSQL se baat karta hai (Derived Queries, JPQL, aur Native SQL).

```mermaid
flowchart LR
    Client["Postman / Frontend Client"] -->|"JSON Request DTO"| Controller["Controller Layer"]
    Controller -->|"Request DTO"| Service["Service Layer (@Transactional)"]
    Service -->|"Entity"| Repo["Repository Layer (JpaRepository)"]
    Repo -->|"SQL via Hibernate"| DB[("PostgreSQL Database")]
    DB -->|"ResultSet -> Entity"| Repo
    Repo -->|"Entity / Optional / List"| Service
    Service -->|"Entity -> Response DTO"| Controller
    Controller -->|"JSON Response DTO + HTTP Status"| Client
```

---

## 2. Database Schema & Entity Relationships

```mermaid
erDiagram
    DEVELOPERS {
        bigint developer_id PK
        varchar name
        varchar email UK
        varchar phone_number UK
        varchar bio
        varchar city
        varchar linkedin_url UK
        varchar github_url UK
        double years_of_experience
        timestamp created_at
        timestamp updated_at
    }

    PROJECTS {
        bigint project_id PK
        varchar title
        varchar description
        varchar status
        bigint owner_id FK
        timestamp created_at
        timestamp updated_at
    }

    SKILLS {
        bigint id PK
        varchar name UK
        varchar category
    }

    PROJECT_MEMBERS {
        bigint id PK
        bigint project_id FK
        bigint developer_id FK
        varchar member_role
        timestamp joined_at
    }

    DEVELOPER_SKILLS {
        bigint developer_id FK
        bigint skill_id FK
    }

    PROJECT_SKILLS {
        bigint project_id FK
        bigint skill_id FK
    }

    DEVELOPERS ||--o{ PROJECTS : "owns"
    DEVELOPERS ||--o{ PROJECT_MEMBERS : "enrolls in"
    PROJECTS ||--o{ PROJECT_MEMBERS : "has members"
    DEVELOPERS ||--o{ DEVELOPER_SKILLS : "has"
    SKILLS ||--o{ DEVELOPER_SKILLS : "assigned to"
    PROJECTS ||--o{ PROJECT_SKILLS : "requires"
    SKILLS ||--o{ PROJECT_SKILLS : "used in"
```

---

## 3. End-to-End Request Flow (`POST /api/v1/projects` & `PATCH`)

```mermaid
sequenceDiagram
    participant C as Client
    participant PC as ProjectController
    participant PS as ProjectServiceImpl
    participant DR as DeveloperRepository
    participant SR as SkillRepository
    participant PR as ProjectRepository
    participant DB as PostgreSQL

    C->>PC: POST /api/v1/projects (CreateProjectRequestDTO)
    PC->>PS: createProject(requestDTO)
    PS->>DR: findById(ownerId)
    DR->>DB: SELECT * FROM developers WHERE developer_id = ?
    DB-->>DR: Developer row
    DR-->>PS: Optional of Developer
    PS->>SR: findByNameIgnoreCase(skillName)
    SR->>DB: SELECT * FROM skills WHERE LOWER(name) = LOWER(?)
    DB-->>SR: Skill row (or save new Skill)
    PS->>PR: save(project)
    PR->>DB: INSERT INTO projects + project_skills
    DB-->>PR: Saved Project
    PR-->>PS: Project entity
    PS-->>PC: ProjectResponseDTO (with DeveloperSummaryDTO)
    PC-->>C: 201 Created + ProjectResponseDTO JSON
```

---

## 4. Configuration & Entry Point (Har Line Samjho)

### 4.1 `pom.xml`
- `spring-boot-starter-webmvc`: Embedded Tomcat + Spring MVC + Jackson JSON serializer deta hai REST APIs chalane ke liye.
- `spring-boot-starter-data-jpa`: Spring Data JPA (`JpaRepository`) + Hibernate ORM + `@Transactional` support deta hai.
- `postgresql` (`<scope>runtime</scope>`): PostgreSQL JDBC driver hai; compile time par iski classes directly code mein use nahi hoti, runtime par Hibernate isse DB se connect karta hai.
- `spring-boot-starter-validation`: Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Min`, `@Pattern`) enable karta hai.
- `spring-boot-starter-webmvc-test` (`<scope>test</scope>`): `@SpringBootTest` aur testing utilities ke liye.

### 4.2 `src/main/resources/application.properties`
- `spring.application.name=DevConnect`: Application ka naam logs mein dikhane ke liye.
- `server.port=8080`: Embedded Tomcat port 8080 par listen karega.
- `spring.datasource.url`, `username`, `password`, `driver-class-name`: Local PostgreSQL database ka connection address aur credentials.
- `spring.datasource.hikari.*`: HikariCP connection pool settings (`maximum-pool-size=10`, `minimum-idle=2`, `connection-timeout=30000` ms) taaki har query par naya TCP connection na banana pade.
- `spring.jpa.hibernate.ddl-auto=update`: Startup par Hibernate entities scan karke missing tables/columns automatically create/update karta hai (bina existing data drop kiye).
- `spring.jpa.show-sql=true` & `format_sql=true`: Console mein formatted SQL queries print karta hai debugging ke liye.
- `spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect`: Hibernate ko batata hai ki PostgreSQL-specific SQL syntax generate karni hai.

### 4.3 `DevConnectApplication.java` & `HealthController.java`
- `@SpringBootApplication`: Teen annotations ka combo hai (`@Configuration`, `@EnableAutoConfiguration`, `@ComponentScan`) jo `com.devconnect.DevConnect` ke andar saare Controllers, Services, Repositories aur Entities auto-discover karta hai.
- `SpringApplication.run(DevConnectApplication.class, args)`: Spring ApplicationContext aur Tomcat server start karta hai.
- `HealthController`:
  - `GET /health` → Plain string `"Devconnect backend is LIVE and HEALTHY!!!"` return karta hai quick health check ke liye.
  - `GET /api/v1/status` → `Map<String, Object>` return karta hai jise Jackson automatically JSON mein convert karta hai.

---

## 5. Model / Entity Layer (`model/`)

### 5.1 `Developer.java` (`developers` table)
| Line / Annotation | Kyu kiya aur kaise kaam karta hai |
|---|---|
| `@Entity` & `@Table(name = "developers")` | Class ko JPA entity banata hai aur PostgreSQL table `developers` se map karta hai. |
| `@Id` & `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Primary key `developer_id` PostgreSQL ke `SERIAL`/`IDENTITY` auto-increment se generate hoti hai. |
| `@Column(nullable = false, unique = true)` | `email` aur `phone_number` DB level par `NOT NULL` aur `UNIQUE` constraints lagate hain. |
| `@Column(name = "linkedin_url", unique = true)` & `github_url` | Optional profile URLs, lekin agar di hain to duplicate nahi ho sakti. |
| `@ManyToMany(fetch = FetchType.LAZY)` + `@JoinTable(name = "developer_skills", ...)` | Ek developer ke paas multiple skills ho sakti hain aur ek skill multiple developers ke paas. `developer_skills` beech ka join table hai jisme `developer_id` aur `skill_id` FKs hain. `LAZY` ka matlab skills tabhi load hongi jab `.getSkills()` call hoga. |
| `@OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)` + `@JsonIgnore` | Ek developer multiple projects own kar sakta hai. `mappedBy = "owner"` batata hai ki FK `Project.owner` mein hai. `@JsonIgnore` infinite JSON loop rokta hai. |
| `@OneToMany(mappedBy = "developer", cascade = CascadeType.ALL)` | Developer jin projects mein member hai unki list (`ProjectMember`). |
| `@PrePersist` (`onCreate()`) | Insert hone se pehle `createdAt` aur `updatedAt` automatically `LocalDateTime.now()` set karta hai. |
| `@PreUpdate` (`onUpdate()`) | Update hone se pehle `updatedAt` ko current time se refresh karta hai. |
| `public Developer() {}` | JPA/Hibernate reflection ke through object banane ke liye no-arg constructor mandatory hai. |

### 5.2 `Project.java` (`projects` table)
| Line / Annotation | Kyu kiya aur kaise kaam karta hai |
|---|---|
| `@Entity` & `@Table(name = "projects")` | `projects` table se map karta hai. |
| `@Id` & `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Auto-increment primary key `project_id`. |
| `@Enumerated(EnumType.STRING)` | `ProjectStatus` enum ko number (`0,1,2`) ki jagah readable string (`"OPEN"`, `"IN_PROGRESS"`, `"COMPLETED"`, `"CANCELLED"`) mein store karta hai. |
| `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "owner_id", nullable = false)` | Har project ka ek owner (`Developer`) hona zaroori hai; `projects` table mein `owner_id` FK column banta hai. |
| `@OneToMany(mappedBy = "project", fetch = FetchType.LAZY, cascade = CascadeType.ALL)` | Project ke enrolled members (`ProjectMember`). |
| `@ManyToMany(fetch = FetchType.LAZY)` + `@JoinTable(name = "project_skills", ...)` | Project mein use hone wali skills ko `project_skills` join table se map karta hai, taaki skill-based project search (`GET /api/v1/projects/search?skill=...`) kaam kare. |
| `@PrePersist` & `@PreUpdate` | `createdAt` (`updatable = false`) aur `updatedAt` server-side manage karte hain. |

### 5.3 `Skill.java` (`skills` table)
- `id` (`@Id`, `@GeneratedValue(IDENTITY)`), `name` (`nullable = false, unique = true`), `category` (`nullable = false`).
- `@ManyToMany(mappedBy = "skills")` + `@JsonIgnore`: `Developer` ke saath bidirectional many-to-many relation ka inverse side.

### 5.4 `ProjectMember.java` (`project_members` table)
- `@UniqueConstraint(columnNames = {"project_id", "developer_id"}, name = "uc_project_memner")`: Ek hi developer same project mein do baar add nahi ho sakta.
- `@ManyToOne` `project` aur `developer` ke saath + `@Enumerated(EnumType.STRING) MemberRole` (`OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`) + `@PrePersist` `joinedAt`.

### 5.5 Enums: `ProjectStatus.java` & `MemberRole.java`
- `ProjectStatus`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.
- `MemberRole`: `OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`.

---

## 6. DTO Layer (`dto/`) — Contracts & Why Separate DTOs

### 6.1 Developer DTOs (`dto/developer/`)
1. **`CreateDeveloperRequestDTO`**:
   - Fields: `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<String>`), `yearsOfExperience` (`Integer`), `gitHubUrl`, `linkedInUrl`.
   - `developerId`, `createdAt`, `updatedAt` isme **nahi** hain kyunki wo server generate karta hai.
2. **`UpdateDeveloperRequestDTO` (PUT — Full Update)**:
   - Fields: `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<String>`), `linkedInUrl`, `gitHubUrl`, `yearsOfExperience` (`Double`).
   - PUT mein client poora resource state bhejta hai; saare mutable fields replace hote hain (ID aur `createdAt` preserve rehte hain).
3. **`PatchDeveloperRequestDTO` (PATCH — Partial Update)**:
   - Same mutable fields, lekin contract alag hai: jo field `null` / omitted hai wo database mein **unchanged** rehti hai; jo field non-null aayi hai sirf wahi update hoti hai.
4. **`DeveloperResponseDTO`**:
   - Fields: `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<String>`), `linkedInUrl`, `gitHubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.
   - `skills` ko `List<Skill>` ki jagah `List<String>` rakha gaya hai taaki clean bounded JSON mile aur entity graph expose na ho.

### 6.2 Project DTOs (`dto/project/`)
1. **`CreateProjectRequestDTO`**: `title`, `description`, `status` (`ProjectStatus`), `ownerId` (`Long`), `skills` (`List<String>`).
2. **`UpdateProjectRequestDTO` (PUT)**: Saare mutable fields replace karta hai aur `ownerId` ko `DeveloperRepository` se resolve karta hai.
3. **`PatchProjectRequestDTO` (PATCH)**: Sirf non-null fields update karta hai; omitted fields unchanged rehti hain.
4. **`DeveloperSummaryDTO`**: Bounded summary (`developerId`, `name`, `email`) — `ProjectResponseDTO` mein poora `Developer` entity bhejne ki jagah sirf zaroori owner info deta hai.
5. **`ProjectResponseDTO`**: `projectId`, `title`, `description`, `status`, `owner` (`DeveloperSummaryDTO`), `skills` (`List<String>`), `createdAt`, `updatedAt`.

---

## 7. Repository Layer (`repository/`)

### 7.1 `DeveloperRepository.java`
- `Optional<Developer> findByEmail(String email)` — Derived query: `WHERE email = ?`.
- `List<Developer> findByEmailContaining(String domainName)` — Derived query: `WHERE email LIKE %?%`.
- `Optional<Developer> findByPhoneNumber(String phoneNumber)` — Derived query: `WHERE phone_number = ?`.
- `Optional<Developer> findByLinkedInURL(String linkedInURL)` & `findByGithubInURL(String githubInURL)` — Duplicate URL check ke liye.
- `Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber)` — Combined lookup.
- `@Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")` — Custom JPQL query. `JOIN d.skills s` `Skill` entity se join karta hai, `LOWER(s.name)` case-insensitive match karta hai, aur `DISTINCT` duplicate developer rows rokta hai.
- `@Query(value = "SELECT COUNT(*) > 0 FROM developers WHERE email = :email OR phone_number = :phoneNumber", nativeQuery = true)` — Native PostgreSQL query boolean return karne ke liye.

### 7.2 `ProjectRepository.java`
- `List<Project> findByOwnerDeveloperId(Long developerId)` — Spring Data JPA property traversal (`Project.owner.developerId`) se owner ke saare projects laata hai.
- `@Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s.name) = LOWER(:skillName)")` — Project skill search JPQL query (`DISTINCT` duplicates avoid karta hai).

### 7.3 `SkillRepository.java`
- `Optional<Skill> findByNameIgnoreCase(String name)` — Case-insensitive skill lookup taaki `"java"` aur `"Java"` ke liye duplicate skill rows na banein.

---

## 8. Service Layer (`service/` & `service/Impl/`)

### 8.1 `DeveloperServiceImpl.java`
- **Constructor Injection:** `DeveloperRepository` aur `SkillRepository` inject karta hai.
- **`@Transactional`:** `getAllDevelopers`, `getDeveloperByID`, `getDevelopersBySkill`, `addDeveloper`, `replaceDeveloper`, `updateDeveloper` sab par `@Transactional` hai taaki lazy-loaded `skills` collection Hibernate session ke andar safely read ho sake.
- **`hasDuplicateContact(currentDeveloperId, email, phoneNumber, linkedInUrl, gitHubUrl)`:**
  - Create (`currentDeveloperId == null`) par agar koi bhi unique field match kare to `addDeveloper` `null` return karta hai (Controller `409 Conflict` deta hai).
  - PUT / PATCH par agar email/phone/URL kisi **doosre** developer se match kare (`!byEmail.getDeveloperId().equals(currentDeveloperId)`), to `ResponseStatusException(HttpStatus.CONFLICT, ...)` throw hota hai.
- **`resolveSkills(List<String> skillNames)`:**
  - Har skill name trim karke `skillRepository.findByNameIgnoreCase(...)` check karta hai; agar DB mein nahi hai to naya `Skill(name, "General")` save karta hai.
- **`toResponseDTO(Developer)`:** Entity ke fields aur `skills` ke names ko `DeveloperResponseDTO` mein map karta hai.

### 8.2 `ProjectServiceImpl.java`
- **Constructor Injection:** `ProjectRepository`, `DeveloperRepository`, aur `SkillRepository`.
- **Relationship Resolution:** `createProject`, `replaceProject`, aur `updateProject` mein `ownerId` ko `developerRepository.findById(ownerId)` se resolve kiya jata hai. Agar `ownerId` missing hai to `400 Bad Request`, aur agar developer DB mein nahi hai to `404 Not Found` (`ResponseStatusException`) throw hota hai.
- **`getAllProjectsForDeveloper(developerId)`:** Pehle `developerRepository.existsById(developerId)` verify karta hai (missing developer par `404`), phir `projectRepository.findByOwnerDeveloperId(developerId)` call karta hai.
- **PUT vs PATCH:**
  - `replaceProject` (PUT): `title`, `description`, `status` (default `ProjectStatus.OPEN` agar null), `owner`, aur `skills` poori tarah replace karta hai; `projectId` aur `createdAt` preserve rehte hain.
  - `updateProject` (PATCH): Sirf non-null fields (`title`, `description`, `status`, `ownerId`, `skills`) update karta hai; baaki fields untouched rehti hain.
- **`deleteProject(projectId)`:** `existsById` check karke `deleteById` call karta hai (`true`/`false`).

---

## 9. Controller Layer & Endpoint Reference (`controller/`)

### 9.1 `DeveloperController` (`/api/v1/developers`)
| Method & Path | Handler | Status Codes |
|---|---|---|
| `GET /api/v1/developers` | `getAllDevelopers()` | `200 OK` (list) / `204 No Content` (empty) |
| `GET /api/v1/developers/{id}` | `getDeveloperByID(@PathVariable Long id)` | `200 OK` / `404 Not Found` |
| `GET /api/v1/developers/search?skill=...` | `getDevelopersBySkill(@RequestParam String skill, ...)` | `200 OK` / `204 No Content` |
| `POST /api/v1/developers` | `addDeveloper(@RequestBody CreateDeveloperRequestDTO)` | `201 Created` / `409 Conflict` |
| `PUT /api/v1/developers/{id}` | `replaceDeveloper(@PathVariable Long id, @RequestBody UpdateDeveloperRequestDTO)` | `200 OK` / `404 Not Found` / `409 Conflict` |
| `PATCH /api/v1/developers/{id}` | `updateDeveloper(@PathVariable("id") Long developerId, @RequestBody PatchDeveloperRequestDTO)` | `200 OK` / `404 Not Found` / `409 Conflict` |

### 9.2 `ProjectController` (`/api/v1/projects`)
| Method & Path | Handler | Status Codes |
|---|---|---|
| `GET /api/v1/projects` | `getAllProjects()` | `200 OK` / `204 No Content` |
| `GET /api/v1/projects/{id}` | `getProjectById(@PathVariable Long id)` | `200 OK` / `404 Not Found` |
| `GET /api/v1/projects/developer/{developerId}` | `getAllProjectsForDeveloper(@PathVariable Long developerId)` | `200 OK` / `204 No Content` / `404 Not Found` |
| `GET /api/v1/projects/search?skill=...` | `getProjectsBySkill(@RequestParam String skill)` | `200 OK` / `204 No Content` |
| `POST /api/v1/projects` | `createProject(@RequestBody CreateProjectRequestDTO)` | `201 Created` / `400 Bad Request` / `404 Not Found` |
| `PUT /api/v1/projects/{id}` | `replaceProject(@PathVariable Long id, @RequestBody UpdateProjectRequestDTO)` | `200 OK` / `400 Bad Request` / `404 Not Found` |
| `PATCH /api/v1/projects/{id}` | `updateProject(@PathVariable Long id, @RequestBody PatchProjectRequestDTO)` | `200 OK` / `404 Not Found` |
| `DELETE /api/v1/projects/{id}` | `deleteProject(@PathVariable Long id)` | `204 No Content` / `404 Not Found` |

---

## 10. Postman Test Checklist (Sample JSON)

### Create Developer (`POST /api/v1/developers`)
```json
{
  "name": "Aarav Sharma",
  "email": "aarav@devconnect.io",
  "phoneNumber": "9876543210",
  "bio": "Backend engineer working with Spring Boot and PostgreSQL",
  "city": "Bengaluru",
  "skills": ["Java", "Spring Boot", "PostgreSQL"],
  "yearsOfExperience": 2,
  "gitHubUrl": "aarav-dev",
  "linkedInUrl": "https://linkedin.com/in/aarav-dev"
}
```

### Partial Update Developer (`PATCH /api/v1/developers/1`)
```json
{
  "city": "Pune"
}
```

### Create Project (`POST /api/v1/projects`)
```json
{
  "title": "DevConnect API",
  "description": "Platform for developers to collaborate on open projects",
  "status": "OPEN",
  "ownerId": 1,
  "skills": ["Java", "Spring Boot"]
}
```

### Partial Update Project (`PATCH /api/v1/projects/1`)
```json
{
  "status": "IN_PROGRESS"
}
```
