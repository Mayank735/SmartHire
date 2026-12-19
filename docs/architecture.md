# SmartHire Architecture Guide

## 1. Architectural Overview
SmartHire follows a classic layered **Spring MVC + REST API** architecture integrated with a lightweight, locally hosted **Python Flask ML Microservice**.

- **Presentation Layer**: Thymeleaf server-side templates styled with Bootstrap 5, custom CSS (`styles.css`), Chart.js analytics, and lightweight JS (`app.js`).
- **Controller Layer**: Role-segregated MVC controllers (`StudentController`, `RecruiterController`, `AdminController`, `JobViewController`, `HomeController`) and JSON REST controllers under `com.smarthire.controller.api`.
- **Service Layer**: Business rules, ownership checks, PDF upload validation, fallback scoring, and transactional workflows.
- **Repository Layer**: Spring Data JPA repositories with parameterized JPQL search queries preventing SQL injection.
- **Database Layer**: Normalized MySQL 8 schema (`database/schema.sql`).
- **ML Recommendation Layer**: Separate Flask app (`ml-service/app.py`) calling `recommendation_engine.py` (Scikit-learn `TfidfVectorizer` + `cosine_similarity`).

## 2. Security Design
- **Authentication**: Session-based form login (`JSESSIONID`, `HttpOnly`, `SameSite=Lax`) backed by `CustomUserDetailsService`.
- **Password Hashing**: `BCryptPasswordEncoder` (no plain-text passwords stored anywhere).
- **Authorization**: Strict role-based route protection (`ROLE_STUDENT`, `ROLE_RECRUITER`, `ROLE_ADMIN`) plus service-layer ownership checks so recruiters can only edit/delete their own postings and review their own applicants.
- **CSRF**: Enabled across MVC forms via `CookieCsrfTokenRepository`.
- **Upload Safety**: Resume uploads enforce `.pdf` extension, PDF MIME type, 5 MB limit, UUID-renamed filenames, and normalized path traversal guards.

## 3. Resilience Strategy
When Spring Boot requests recommendations via `RestClient`:
1. Sends `POST http://127.0.0.1:5000/recommend` with a 3s connect / 5s read timeout.
2. If Flask returns HTTP 200, parses the Scikit-learn score breakdown and stores the top 5 recommendations in `recommendation_history`.
3. If Flask is offline or times out, logs a warning and computes scores locally via `RecommendationService.calculateFallbackScore(...)` using the exact same weighted formula (`0.50` skill + `0.30` text cosine + `0.10` location + `0.10` experience).
