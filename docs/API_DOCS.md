# Smart ATS REST API Reference

Base URL: `http://localhost:8080/api/v1`

Interactive Swagger UI (available when backend is running):
`http://localhost:8080/swagger-ui.html`

Authentication header for protected routes:
`Authorization: Bearer <accessToken>`

## Endpoints

| Module | Method | Path | Roles | Description |
|---|---|---|---|---|
| Health | GET | `/health` | Public | Backend health check |
| Auth | POST | `/auth/register` | Public | Register `CANDIDATE` or `RECRUITER` (blocks self `ADMIN`) |
| Auth | POST | `/auth/login` | Public | Authenticate & return JWT |
| Auth | POST | `/auth/logout` | Authenticated | Revoke JWT until natural expiry |
| Auth | GET | `/auth/me` | Authenticated | Return current user profile |
| Jobs | GET | `/jobs` | Public | Search, filter (`title`, `location`, `skill`, `employmentType`, `status`), paginate & sort |
| Jobs | GET | `/jobs/{id}` | Public | Job details |
| Jobs | GET | `/jobs/mine` | Recruiter, Admin | List recruiter's jobs (or all for Admin) |
| Jobs | POST | `/jobs` | Recruiter | Create job with weighted required skills |
| Jobs | PUT | `/jobs/{id}` | Recruiter (owner), Admin | Update job posting |
| Jobs | DELETE | `/jobs/{id}` | Recruiter (owner), Admin | Delete job posting |
| Candidates | GET | `/candidates/me` | Candidate | Get own profile & skills |
| Candidates | PUT | `/candidates/me` | Candidate | Update profile & skills |
| Candidates | GET | `/candidates/me/match/{jobId}` | Candidate | Preview transparent skill-match breakdown |
| Candidates | GET | `/candidates/{candidateId}` | Recruiter, Admin, self | View candidate profile |
| Resumes | POST | `/resumes/upload` | Candidate | Upload PDF resume (max 5 MB, magic-byte checked, PDFBox text extraction) |
| Resumes | GET | `/resumes/mine` | Candidate | List uploaded resumes |
| Resumes | GET | `/resumes/{id}/download` | Candidate (owner), Recruiter, Admin | Download PDF |
| Resumes | DELETE | `/resumes/{id}` | Candidate (owner), Admin | Delete PDF |
| Applications | POST | `/applications` | Candidate | Apply for job (duplicate blocked + auto match score + initial history) |
| Applications | GET | `/applications/mine` | Candidate | Candidate application history |
| Applications | GET | `/applications` | Recruiter, Admin | List/filter/sort applications |
| Applications | GET | `/applications/{id}` | Owner, Recruiter (owner), Admin | View single application |
| Applications | PATCH | `/applications/{id}/status` | Recruiter (owner), Admin | Validated status transition + audit log |
| Applications | GET | `/applications/{id}/history` | Owner, Recruiter (owner), Admin | Audit timeline |
| Interviews | POST | `/interviews` | Recruiter (owner), Admin | Schedule interview (moves app to `INTERVIEW_SCHEDULED`) |
| Interviews | GET | `/interviews` | Authenticated | List interviews for current role |
| Interviews | GET | `/interviews/application/{applicationId}` | Owner, Recruiter (owner), Admin | Interviews for one application |
| Interviews | PATCH | `/interviews/{id}/result` | Recruiter (owner), Admin | Update interview result |
| Interviews | POST | `/interviews/{id}/feedback` | Recruiter (owner), Admin | Submit structured feedback (unique per reviewer) |
| Dashboard | GET | `/dashboard/stats` | Authenticated | Role-scoped KPIs, funnel rates & pipeline breakdown |
| Admin | GET | `/admin/users` | Admin | List/filter all users |
| Admin | PATCH | `/admin/users/{userId}/status?active=` | Admin | Activate or deactivate user |

## Application Status State Machine

- `APPLIED` → `SHORTLISTED`, `INTERVIEW_SCHEDULED`, `REJECTED`
- `SHORTLISTED` → `INTERVIEW_SCHEDULED`, `SELECTED`, `REJECTED`
- `INTERVIEW_SCHEDULED` → `INTERVIEW_SCHEDULED`, `SELECTED`, `REJECTED`
- `SELECTED` → terminal (no transitions)
- `REJECTED` → terminal (no transitions)

## Error Format

All errors return consistent JSON via `@RestControllerAdvice`:

```json
{
  "timestamp": "2026-12-24T17:50:00Z",
  "status": 400,
  "error": "Validation Failed",
  "message": "Request validation failed",
  "path": "/api/v1/auth/register",
  "validationErrors": {
    "email": "Please provide a valid email address"
  }
}
```
