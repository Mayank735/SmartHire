# SmartHire – AI-Powered Job Recommendation & Recruitment Platform

![Java](https://img.shields.io/badge/Java-17%20%2F%2021-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6-6DB33F?logo=springsecurity)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)
![Python](https://img.shields.io/badge/Python-3.11-3776AB?logo=python)
![Flask](https://img.shields.io/badge/Flask-3.0-black?logo=flask)
![Scikit-learn](https://img.shields.io/badge/Scikit--learn-TF--IDF%20%26%20Cosine-F7931E?logo=scikitlearn)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?logo=bootstrap)
![License](https://img.shields.io/badge/License-MIT-blue)

A full-stack, role-based recruitment platform built for B.Tech final-year demonstration that connects **students/job seekers** with **recruiters** using an explainable, machine-learning-based job recommendation and candidate scoring engine.

---

## 1. Problem Statement
Traditional campus and entry-level job portals overwhelm students with unranked listings while leaving recruiters to manually screen hundreds of resumes. Keyword-only filters miss contextual similarity across project descriptions and coursework.

## 2. Project Objectives
- Provide a secure, role-based portal for **Students**, **Recruiters**, and **Administrators**.
- Replace opaque or manual screening with an **explainable, reproducible 0–100 compatibility score** computed using **TF-IDF vectorization**, **cosine similarity**, exact skill overlap, location preference, and experience fit.
- Demonstrate end-to-end engineering across Java/Spring Boot, Spring Security, MySQL 8, Python/Scikit-learn, REST APIs, Chart.js analytics, and automated testing.

---

## 3. Key Features

### Student Portal
- Account registration, BCrypt-secured login, and editable academic profile (college, degree, branch, graduation year, CGPA, preferred roles/locations, bio).
- Interactive skill management with quick-add tags and **PDF resume upload** (type, MIME, and 5 MB size validation).
- Browse, search, and filter jobs by title/keyword, skill, location, company, and job type; sort by newest or **Best AI Match**.
- Dedicated **AI Recommendations** page showing full score breakdowns, matched vs. missing skills, and plain-language explanations.
- Apply for jobs (duplicate applications blocked), save/bookmark roles, track live status, and withdraw pending applications.
- Dashboard analytics powered by **Chart.js**.

### Recruiter Portal
- Company profile registration and management.
- Create, edit, activate/deactivate, and delete **own** job postings (ownership strictly enforced).
- View applicants ranked descending by AI match score with college, degree, CGPA, skills, resume PDF link, and status controls (`APPLIED`, `UNDER_REVIEW`, `SHORTLISTED`, `REJECTED`, `SELECTED`).
- Filter applicants by job posting, status, and minimum match score.
- Dashboard analytics: application status breakdown and applicants-per-job bar chart.

### Admin Portal
- Platform-wide KPIs: total users, students, recruiters, active/total jobs, and total applications.
- Activate or deactivate suspicious or outdated job postings.
- User directory and real-time Chart.js distribution charts.

---

## 4. Technology Stack

| Layer | Technologies |
| --- | --- |
| **Backend** | Java 17/21, Spring Boot 3.3.5, Spring MVC, Spring Data JPA, Hibernate, Spring Security 6, Maven |
| **Database** | MySQL 8.0, MySQL Workbench (H2 in-memory for tests) |
| **ML Service** | Python 3, Flask 3.0, Scikit-learn (`TfidfVectorizer`, `cosine_similarity`), Pandas, NumPy |
| **Frontend** | HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Thymeleaf, Chart.js 4.4 |
| **Testing** | JUnit 5, Mockito, Pytest / Python `unittest` |

---

## 5. System Architecture

```mermaid
flowchart LR
    Browser["Web Browser<br/>(HTML5 / Bootstrap 5 / Thymeleaf / Chart.js)"]
    subgraph SpringBoot["Spring Boot Backend (Port 8080)"]
        Sec["Spring Security 6<br/>(BCrypt + Session + RBAC + CSRF)"]
        MVC["MVC & REST Controllers"]
        Svc["Service Layer<br/>(Business Logic + Fallback Scorer)"]
        Repo["Spring Data JPA Repositories"]
    end
    DB[("MySQL 8<br/>smarthire_db")]
    ML["Python Flask ML Service (Port 5000)<br/>TfidfVectorizer + Cosine Similarity"]

    Browser -->|HTTP / Form / JSON| Sec --> MVC --> Svc
    Svc --> Repo --> DB
    Svc -->|POST /recommend<br/>RestClient| ML
    ML -->|Scores + Explanations JSON| Svc
```

---

## 6. Database ER Diagram

```mermaid
erDiagram
    USERS ||--o| STUDENT_PROFILES : "has"
    USERS ||--o| RECRUITER_PROFILES : "has"
    STUDENT_PROFILES }o--o{ SKILLS : "student_skills"
    RECRUITER_PROFILES ||--o{ JOBS : "posts"
    STUDENT_PROFILES ||--o{ APPLICATIONS : "submits"
    JOBS ||--o{ APPLICATIONS : "receives"
    STUDENT_PROFILES ||--o{ SAVED_JOBS : "bookmarks"
    JOBS ||--o{ SAVED_JOBS : "saved_in"
    STUDENT_PROFILES ||--o{ RECOMMENDATION_HISTORY : "tracks"
    JOBS ||--o{ RECOMMENDATION_HISTORY : "recommended_as"

    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password
        varchar role
        datetime created_at
        boolean enabled
    }
    STUDENT_PROFILES {
        bigint id PK
        bigint user_id FK
        varchar college
        varchar degree
        varchar branch
        int graduation_year
        double cgpa
        varchar location
        varchar preferred_roles
        double experience_years
        text bio
        varchar resume_path
    }
    RECRUITER_PROFILES {
        bigint id PK
        bigint user_id FK
        varchar company_name
        text company_description
        varchar website
        varchar location
    }
    SKILLS {
        bigint id PK
        varchar skill_name UK
    }
    JOBS {
        bigint id PK
        bigint recruiter_id FK
        varchar title
        varchar company_name
        text description
        varchar required_skills
        varchar location
        varchar job_type
        varchar salary_range
        varchar experience_required
        date application_deadline
        datetime created_at
        varchar status
    }
    APPLICATIONS {
        bigint id PK
        bigint student_id FK
        bigint job_id FK
        datetime application_date
        varchar application_status
        double match_score
    }
    SAVED_JOBS {
        bigint id PK
        bigint student_id FK
        bigint job_id FK
        datetime saved_at
    }
    RECOMMENDATION_HISTORY {
        bigint id PK
        bigint student_id FK
        bigint job_id FK
        double match_score
        varchar recommendation_reason
        datetime created_at
    }
```

---

## 7. AI Recommendation Workflow

```mermaid
flowchart TD
    A["Student Profile + Active Jobs"] --> B["Spring Boot sends JSON<br/>POST /recommend"]
    B --> C{"Flask ML Service<br/>Available?"}
    C -->|Yes| D["Text Preprocessing<br/>(lowercase, strip noise, stopwords)"]
    D --> E["TF-IDF Vectorization &<br/>Cosine Similarity (0-100)"]
    E --> F["Case-Insensitive Skill Match,<br/>Location & Experience Scoring"]
    F --> G["Weighted Final Score +<br/>Natural-Language Explanation"]
    C -->|No| H["Java Fallback Scoring Engine<br/>(same weighted formula)"]
    G --> I["Persist Top 5 in History<br/>& Display Ranked Results"]
    H --> I
```

---

## 8. Mathematical Scoring Formula

Each job is evaluated against the student profile on a **0 to 100** compatibility scale:

$$\text{Final Match Score} = 0.50 \times S_{\text{skill}} + 0.30 \times S_{\text{tfidf}} + 0.10 \times S_{\text{location}} + 0.10 \times S_{\text{experience}}$$

Where:
- **$S_{\text{skill}}$**: $\frac{\text{Matched Required Skills}}{\text{Total Required Skills}} \times 100$ (case-insensitive).
- **$S_{\text{tfidf}}$**: $\text{cosine\_similarity}(\vec{v}_{\text{student}}, \vec{v}_{\text{job}}) \times 100$ computed over TF-IDF vectors (1–2 n-grams, English stop words removed).
- **$S_{\text{location}}$**: `100` for Remote or matching preferred city, `60` when unspecified, `50` for Hybrid mismatch, `30` otherwise.
- **$S_{\text{experience}}$**: `100` if fresher/entry role or student experience meets requirement, `75` if gap ≤ 1 yr, `50` if gap ≤ 2 yrs, `25` otherwise.

### Match Categories
| Score Range | Category |
| :---: | :--- |
| 80 – 100 | **Excellent Match** |
| 60 – 79 | **Good Match** |
| 40 – 59 | **Moderate Match** |
| Below 40 | **Low Match** |

> **Note:** These are system-generated compatibility scores, **not** guaranteed hiring probabilities.

### Worked Numerical Example
- **Student Skills**: `Java, Python, SQL, HTML, Git` | Location: `Bengaluru` | Experience: `0.5 yrs`
- **Job Required Skills**: `Java, Python, SQL, Spring Boot, MySQL` | Location: `Bengaluru` | Experience: `0-1 yrs`
- **Skill Match**: $3 / 5 \times 100 = 60.0$
- **TF-IDF Cosine Similarity** (illustrative): $54.0$
- **Location Match**: Exact match (`Bengaluru`) = $100.0$
- **Experience Match**: Entry role (`0-1 yrs`) = $100.0$

$$\text{Final Match Score} = 0.50(60.0) + 0.30(54.0) + 0.10(100.0) + 0.10(100.0) = 30.0 + 16.2 + 10.0 + 10.0 = \mathbf{66.2\%\text{ (Good Match)}}$$

### Cold-Start Handling
When a student registers and has not yet added skills or bio, the engine does **not** crash or return errors. It assigns a baseline compatibility score weighted with location and experience compatibility and displays a prompt encouraging profile completion.

---

## 9. Python & Java Integration
Spring Boot communicates locally with the Flask service using Spring's `RestClient` (`AppConfig.java`, `RecommendationService.java`) configured with:
- Base URL from `ML_SERVICE_URL` (default `http://127.0.0.1:5000`)
- 3-second connect timeout and 5-second read timeout
- Automatic failover to `RecommendationService.calculateFallbackScore(...)` when Flask is offline, keeping the platform fully usable.

---

## 10. Project Folder Structure

```text
SmartHire/
├── backend/
│   ├── src/main/java/com/smarthire/
│   │   ├── config/          # SecurityConfig, AppConfig, DataInitializer
│   │   ├── controller/      # MVC controllers + api/ REST controllers
│   │   ├── dto/             # Request/Response DTOs
│   │   ├── entity/          # JPA entities & enums
│   │   ├── exception/       # Custom exceptions + GlobalExceptionHandler
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── security/        # UserDetails, service, success handler
│   │   ├── service/         # Core business logic & ML client
│   │   └── SmartHireApplication.java
│   ├── src/main/resources/
│   │   ├── templates/       # Thymeleaf views & fragments
│   │   ├── static/          # Custom CSS & JS
│   │   └── application.properties
│   ├── src/test/            # JUnit 5 + Mockito tests
│   └── pom.xml
├── ml-service/
│   ├── app.py               # Flask server (/health, /recommend)
│   ├── recommendation_engine.py
│   ├── requirements.txt
│   └── tests/test_recommendation_engine.py
├── database/
│   └── schema.sql           # MySQL 8 DDL + sample skills
├── docs/
│   └── architecture.md
├── screenshots/             # Add captured PNG screenshots here
├── .env.example
├── .gitignore
├── LICENSE
└── README.md
```

---

## 11. Prerequisites (Windows)
- **JDK 17 or JDK 21** (verify: `java -version` and `javac -version`)
- **Apache Maven 3.9+** (verify: `mvn -version`)
- **MySQL 8.0** + MySQL Workbench
- **Python 3.10+** (verify: `python --version`)
- **Git**

---

## 12. Local Setup & Running Instructions (Windows)

### Step 1: Clone the Repository
```powershell
git clone <repository-url>
cd SmartHire
```

### Step 2: Configure MySQL Database
Open **MySQL Workbench** (or MySQL CLI) and run `database/schema.sql`:
```powershell
mysql -u root -p < database/schema.sql
```
This creates the `smarthire_db` database, normalized tables, constraints, indexes, and reference skills.

### Step 3: Set Environment Variables (PowerShell)
Copy `.env.example` for reference, then set your database password before starting Spring Boot:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/smarthire_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:ML_SERVICE_URL="http://127.0.0.1:5000"
$env:APP_SEED_DEMO_DATA="true"
```

### Step 4: Start the Python ML Recommendation Service
Open **Terminal 1**:
```powershell
cd ml-service
python -m venv venv
.\venv\Scripts\Activate.ps1
pip install -r requirements.txt
python app.py
```
Verify it is running at: `http://127.0.0.1:5000/health`

### Step 5: Start the Spring Boot Backend
Open **Terminal 2**:
```powershell
cd backend
mvn spring-boot:run
```
Open your browser and visit: **`http://localhost:8080`**

---

## 13. Demo Accounts (Seeded Automatically on First Run)
When `APP_SEED_DEMO_DATA=true` and the database has no users, `DataInitializer` seeds BCrypt-hashed accounts:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Student** | `student@smarthire.local` | `Student@123` |
| **Student 2** | `ananya@smarthire.local` | `Student@123` |
| **Recruiter** | `recruiter@technova.local` | `Recruiter@123` |
| **Recruiter 2** | `hr@datapulse.local` | `Recruiter@123` |
| **Admin** | `admin@smarthire.local` | `Admin@123` |

> Disable seeding (`APP_SEED_DEMO_DATA=false`) outside local development.

---

## 14. REST API Documentation

All REST responses follow a consistent JSON wrapper:
```json
{
  "success": true,
  "message": "Success",
  "data": {}
}
```

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register Student or Recruiter |
| `POST` | `/api/auth/login` | Public | Session-based login |
| `POST` | `/api/auth/logout` | Public | Invalidate session |
| `GET` | `/api/jobs` | Public | Search/filter active jobs |
| `GET` | `/api/jobs/{id}` | Public | Job details |
| `POST` | `/api/jobs` | `RECRUITER` | Create job posting |
| `PUT` | `/api/jobs/{id}` | `RECRUITER` | Update own job |
| `DELETE` | `/api/jobs/{id}` | `RECRUITER` | Delete own job |
| `GET` | `/api/students/profile` | `STUDENT` | Get student profile |
| `PUT` | `/api/students/profile` | `STUDENT` | Update student profile & skills |
| `GET` | `/api/students/skills` | `STUDENT` | List student skills |
| `GET` | `/api/recommendations` | `STUDENT` | Ranked AI job recommendations |
| `GET` | `/api/recommendations/{jobId}` | `STUDENT` | Match breakdown for one job |
| `POST` | `/api/applications/{jobId}` | `STUDENT` | Apply to a job |
| `GET` | `/api/applications/my` | `STUDENT` | List student applications |
| `PUT` | `/api/applications/{id}/withdraw` | `STUDENT` | Withdraw pending application |
| `GET` | `/api/recruiter/jobs` | `RECRUITER` | List recruiter's postings |
| `GET` | `/api/recruiter/applicants/{jobId}` | `RECRUITER` | Applicants for own job |
| `PUT` | `/api/recruiter/applications/{applicationId}/status` | `RECRUITER` | Update candidate status |
| `GET` | `/api/admin/dashboard` | `ADMIN` | Platform KPIs & chart data |
| `GET` | `/api/admin/users` | `ADMIN` | All registered users |
| `GET` | `/api/admin/jobs` | `ADMIN` | All job postings |

### Sample `POST /recommend` (Flask ML Service)
```json
{
  "student": {
    "skills": ["Java", "Spring Boot", "SQL", "MySQL", "Git"],
    "preferredRoles": "Java Backend Developer",
    "education": "B.Tech Mathematics and Computing",
    "location": "Bengaluru",
    "experienceYears": 0.5,
    "bio": "Passionate about backend systems."
  },
  "jobs": [
    {
      "id": 1,
      "title": "Java Backend Developer Intern",
      "description": "Build REST APIs using Java, Spring Boot, and MySQL.",
      "requiredSkills": "Java, Spring Boot, SQL, MySQL, REST API",
      "location": "Bengaluru",
      "experienceRequired": "0-1 years"
    }
  ]
}
```

---

## 15. Testing

### Python ML Service Tests
```powershell
cd ml-service
pytest -v
# Or without pytest:
python -m unittest discover -s tests -v
```

### Java Backend Tests (JUnit 5 + Mockito)
```powershell
cd backend
mvn test
```

---

## 16. Screenshots
> **Placeholders:** Capture screenshots after launching both services locally and save them under `screenshots/` with the matching filenames below.

| Page | Placeholder Path |
| :--- | :--- |
| Landing Page | `screenshots/landing-page.png` |
| Student Dashboard | `screenshots/student-dashboard.png` |
| AI Recommendations | `screenshots/ai-recommendations.png` |
| Recruiter Dashboard | `screenshots/recruiter-dashboard.png` |
| Applicant Management | `screenshots/recruiter-applicants.png` |
| Admin Dashboard | `screenshots/admin-dashboard.png` |

---

## 17. Troubleshooting
- **`Access denied for user 'root'@'localhost'`**: Verify `DB_PASSWORD` matches your MySQL 8 password and MySQL service is running (`services.msc`).
- **Python ML service unavailable**: SmartHire automatically switches to its built-in **Java Fallback Engine**. Check that `python app.py` is running on port `5000` and matches `ML_SERVICE_URL`.
- **Port 8080 already in use**: Override via `$env:SERVER_PORT="8081"`.
- **PowerShell activation blocked**: Run `Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser`.

---

## 18. Future Enhancements
- Email notifications on application shortlisting/status changes.
- Automated PDF resume text extraction (Apache PDFBox / PyPDF) feeding into TF-IDF vectors.
- Pagination for large job catalogs and applicant tables.
- Semantic embeddings (e.g., Sentence-Transformers) as an optional ranking upgrade.

## 19. Learning Outcomes
Building SmartHire reinforces OOP design, Spring Boot 3 MVC & REST architecture, Spring Security 6 authentication/RBAC/CSRF, relational schema normalization in MySQL 8, inter-service integration using `RestClient`, interpretable NLP scoring (TF-IDF + Cosine Similarity), responsive UI design, and automated unit testing.

## 20. Contributing & License
Contributions, bug reports, and pull requests are welcome. Please fork the repository, create a feature branch, run tests, and submit a PR.

Licensed under the [MIT License](LICENSE).
