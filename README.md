# Smart Recruitment & Applicant Tracking System (ATS)

An enterprise-grade Full Stack Recruitment & Applicant Tracking System built with **Java 21**, **Spring Boot 3**, **Spring Security + JWT**, **Spring Data JPA / Hibernate**, **MySQL 8**, and **React.js (Vite)**.

Supports three roles with dedicated dashboards: **Admin**, **Recruiter**, and **Candidate**.

---

## Architecture Diagram

```mermaid
flowchart TB
    subgraph Client["Frontend (React 18 + Vite - :5173)"]
        UI["Admin / Recruiter / Candidate Dashboards"]
        Axios["Axios Client + JWT Interceptor"]
        UI --> Axios
    end

    subgraph Security["Spring Security Pipeline"]
        CORS["CORS Filter"]
        JWT["JwtAuthenticationFilter"]
        RBAC["Role-Based Authorization"]
    end

    subgraph Backend["Backend (Spring Boot 3 - :8080)"]
        C["controller/"]
        S["service/ (+ SkillMatchService)"]
        M["mapper/ (AtsMapper)"]
        R["repository/ (Spring Data JPA)"]
        E["exception/ (@RestControllerAdvice)"]
    end

    subgraph Storage["Data Layer"]
        DB[("MySQL 8")]
        FS[("PDF Resume Storage")]
    end

    Axios -- "REST JSON + Bearer JWT" --> CORS --> JWT --> RBAC --> C
    C --> S
    C -. errors .-> E
    S --> M
    S --> R --> DB
    S --> FS
```

---

## Key Features

1. **Authentication & RBAC (`auth/`)**
   - Registration (`CANDIDATE` and `RECRUITER`; self-registration as `ADMIN` is blocked).
   - BCrypt password hashing & stateless JWT tokens (`jjwt 0.12.6`).
   - Logout token revocation (`TokenBlacklistService`; swap to Redis for multi-node clusters).
   - Optional env-based initial Admin bootstrap (`ADMIN_EMAIL` / `ADMIN_PASSWORD`).
2. **Job Management (`jobs/`)**
   - Full CRUD with ownership checks.
   - Multi-filter search (`title`, `location`, `skill`, `employmentType`, `status`), pagination & sorting.
   - Weighted required skills (`1–5`) per job posting.
3. **Candidate Profile & PDF Resumes (`candidates/`, `resumes/`)**
   - Profile management, experience, links, and normalized skills (`3NF`).
   - Secure PDF upload: max 5 MB, extension + MIME + `%PDF-` magic-byte check, UUID filenames, path-traversal protection.
   - Automatic PDF text extraction using **Apache PDFBox**.
4. **Application Pipeline & Audit History (`applications/`)**
   - Duplicate application prevention in both Service logic and MySQL (`UNIQUE(job_id, candidate_id)`).
   - Enforced workflow state machine: `APPLIED → SHORTLISTED → INTERVIEW_SCHEDULED → SELECTED / REJECTED`.
   - Complete timeline audit trail in `application_status_history`.
5. **Interview Management & Feedback (`interviews/`)**
   - Schedule rounds with date/time, duration, mode (`VIDEO`, `IN_PERSON`, `PHONE`), meeting link/location, and interviewer details.
   - Automatically transitions applications to `INTERVIEW_SCHEDULED`.
   - Structured feedback scorecards (unique per interview + reviewer) and interview results.
6. **Dashboard & Analytics (`dashboard/`)**
   - Role-scoped KPIs, funnel conversion rates, and interactive **Recharts** bar & donut charts.
7. **Transparent Skill-Match Engine (No Fake AI)**
   - Deterministic weighted overlap score between a job's required skills and:
     1. Candidate structured profile skills.
     2. Whole-word keyword matches extracted from the candidate's active PDF resume.
   - Formula: `score = (matched weight / total required weight) × 100`.
   - Returns exact `matchedSkills`, `missingSkills`, `matchedFromResumeText`, and a human-readable explanation.

---

## Project Structure

```text
c:\ATS\
├── .env.example
├── .gitignore
├── README.md
├── docs/
│   ├── schema.sql                         # Complete MySQL 8 DDL schema (12 normalized tables)
│   ├── API_DOCS.md                        # Endpoint & error format reference
│   └── Smart_ATS.postman_collection.json  # Ready-to-import Postman collection
├── backend/                               # Spring Boot 3.3.5 + Java 21 + Maven
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/ats/
│       │   ├── AtsApplication.java
│       │   ├── config/                    # CORS, OpenAPI/Swagger, Admin bootstrap
│       │   ├── controller/                # Thin REST controllers
│       │   ├── dto/                       # Java record request/response DTOs
│       │   ├── entity/                    # JPA entities + enums
│       │   ├── exception/                 # Custom exceptions + GlobalExceptionHandler
│       │   ├── mapper/                    # Entity ↔ DTO mapper
│       │   ├── repository/                # Spring Data JPA repositories
│       │   ├── security/                  # JWT filter, service, SecurityConfig
│       │   └── service/                   # Business logic & SkillMatchService
│       ├── main/resources/application.yml
│       └── test/                          # JUnit 5 + Mockito tests (H2 test profile)
└── frontend/                              # React 18 + Vite + Axios + React Router + Recharts
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/                           # Axios client + typed service modules
        ├── components/                    # Layout, Modal, ProtectedRoute, StatusBadge, UI
        ├── context/                       # AuthContext, ToastContext
        ├── pages/                         # auth, admin, recruiter/shared, candidate
        └── styles/index.css
```

---

## Local Setup Instructions

### Prerequisites
- **Java 21 LTS**
- **Maven 3.9+**
- **MySQL 8.0+**
- **Node.js 20 LTS+** and **npm**

### 1. Database Setup
Run [docs/schema.sql](docs/schema.sql) in MySQL Workbench or CLI (or let Hibernate create/update tables automatically once `DB_URL` points to MySQL):
```sql
source c:/ATS/docs/schema.sql;
```

### 2. Backend Setup (Spring Boot)
Set required environment variables in PowerShell (never hardcode secrets in code):
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="replace-with-a-strong-random-secret-key-at-least-32-chars"

# Optional: auto-create an initial Admin account on first boot
$env:ADMIN_EMAIL="admin@company.com"
$env:ADMIN_PASSWORD="StrongAdminPassword123!"
```

Run tests and start the server:
```powershell
cd c:\ATS\backend
mvn test
mvn spring-boot:run
```
- API base URL: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Frontend Setup (React + Vite)
```powershell
cd c:\ATS\frontend
npm install
npm run dev
```
- Open `http://localhost:5173` in your browser.
- Optional: copy `frontend/.env.example` to `frontend/.env` to customize `VITE_API_URL`.

### 4. Postman Testing
Import [docs/Smart_ATS.postman_collection.json](docs/Smart_ATS.postman_collection.json) into Postman. Running **Login** automatically saves the JWT token into the `{{token}}` collection variable for subsequent requests.

---

## Testing
- **Unit & Context Tests:** `mvn test` inside `backend/` runs:
  - `AtsApplicationTests` — verifies full Spring Security + JPA + MVC context loads cleanly using H2 (MySQL mode).
  - `AuthServiceTest` — verifies admin self-registration block, duplicate email check, BCrypt hashing, and JWT issuance.
  - `ApplicationServiceTest` — verifies duplicate application blocking, match score persistence, audit history creation, and illegal transition rejection.
  - `SkillMatchServiceTest` — verifies exact weighted overlap formula, word-boundary PDF keyword scanning, and empty-skill jobs.

---

## Production Deployment Checklist
- Set `JPA_DDL_AUTO=validate` and apply `docs/schema.sql` (or add Flyway migrations).
- Use a cryptographically strong 256-bit+ `JWT_SECRET` from a secrets manager.
- Replace in-memory `TokenBlacklistService` with Redis TTL storage if running multiple backend instances.
- Move resume PDF storage (`FileStorageService`) to object storage (S3/GCS/Azure Blob) for horizontal scaling.
- Configure HTTPS termination and set `CORS_ALLOWED_ORIGINS` strictly to your deployed frontend origin.
- Build frontend with `npm run build` and serve `frontend/dist/` via Nginx/Vercel/Netlify.
