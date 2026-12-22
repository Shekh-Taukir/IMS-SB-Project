# 🏥 IMS V2 — Clinical Information Management System (Backend)

A production-ready, end-to-end **Clinical & Hospital Information Management System (IMS)** REST API built with **Spring Boot** and **PostgreSQL**. Designed around real-world clinic workflows—from patient registration and insurance onboarding to pre-visit clinical intake, physician visit notes, ICD diagnosis mapping, care plans, and lab orders.

> 🔗 **Live Interactive API Docs (Swagger UI):** https://ims-practice-sb-project.onrender.com/swagger-ui/index.html  
> _(Note: Hosted on Render's free tier—please allow ~40 seconds for initial server wake-up on the first request.)_

---

## ✨ Key Engineering Highlights

- **🔐 Stateless JWT Authentication & Session Management:** Full login, refresh token rotation, and session tracking using Spring Security.
- **🛡️ Role-Based Access Control (RBAC):** Method-level authorization (`@PreAuthorize`) tailored to real clinic duties (`FRONT_DESK`, `CLINICAL_STAFF`, `DOCTOR`, `ADMIN`).
- **🗄️ Version-Controlled Database Migrations:** Schema evolution managed cleanly via **Flyway** (`V1..Vn`) with Hibernate schema validation enabled.
- **🕵️ Automatic JPA Auditing:** Tracks `createdBy`, `updatedBy`, `createdAt`, and `updatedAt` across all 17+ domain entities via Spring Security's `AuditorAware`.
- **⚡ Modern Java & Clean Architecture:** Built using **Java Records** for immutable DTOs, **MapStruct** for compile-time object mapping, and a centralized global exception handler returning standardized `ApiError` responses.
- **📚 Modular OpenAPI / Swagger Documentation:** Endpoints organized into 3 logical API groups (_Core IMS_, _Visit Notes_, and _Master Setup_) with built-in JWT authorization and role matrices.
- **🧹 Code Quality & Observability:** Integrated with **SonarQube / SonarLint** static analysis rules and structured application logging.

---

## 🏗 System Architecture & Security Flow

```mermaid
flowchart LR
    Client([Swagger UI / REST Client]) -->|HTTPS Request| Render[Render Cloud Container<br/>Java 21 + Spring Boot]
    Cron([cron-job.org<br/>Mon–Fri Keep-Alive]) -->|HEAD /v1/user/ping| Render

    subgraph Spring Boot Application
        Render --> JwtFilter{JwtAuthenticationFilter}
        JwtFilter -->|/v1/auth/** & /v1/user/ping| PublicCtrl[Public Endpoints<br/>DB-Free Ping / Login / Refresh]
        JwtFilter -->|Bearer JWT| SecContext[SecurityContext +<br/>4-Tier @PreAuthorize RBAC]
        SecContext --> Controller[16 REST Controllers<br/>Java Record DTOs]
        Controller --> Mapper[MapStruct Mappers]
        Mapper --> Service[Transactional Service Layer]
        Service --> Audit[JPA AuditorAware<br/>createdBy / updatedBy]
        Audit --> Repo[Spring Data JPA]
    end

    Repo <-->|Hibernate Validate +<br/>Flyway V1..V20| Neon[(Neon Serverless<br/>PostgreSQL)]
```

## 🔄 End-to-End Clinical Workflow (4-Tier RBAC)

```mermaid
flowchart TD
    A[🛡 ADMIN<br/>Master Data Setup] -->|Configures Offices, Providers,<br/>Visit Types, ICD Codes & Templates| B[🏥 FRONT_DESK<br/>Patient Onboarding]
    B -->|Registers Patient, Attaches<br/>Insurance & Opens Clinical Case| C[🩺 CLINICAL_STAFF<br/>Pre-Visit Intake]
    C -->|Records Vitals, Intake Notes<br/>& Drafts Preliminary Lab Orders| D[👨‍⚕️ DOCTOR<br/>Physician Consultation]
    D -->|Completes Visit Notes, Assigns<br/>ICD Diagnoses & Approves Labs| E([✅ Completed Clinical Encounter])
```

1. **Master Data Setup (`ADMIN`):** Configure clinic Offices, Providers, Visit Types, ICD Codes, and Careplan Templates.
2. **Patient Onboarding (`FRONT_DESK`):** Register patients, attach insurance policies, and open a clinical **Case**.
3. **Pre-Visit Clinical Intake (`CLINICAL_STAFF`):** Record initial vitals, intake notes, and draft preliminary lab orders.
4. **Physician Consultation (`DOCTOR`):** Complete **Visit Notes**, assign ICD diagnoses, finalize care plans, and approve lab orders.

---

### 🤖 AI Clinical Encounter Summary (`Spring AI`)

Synthesizes cohesive clinical handoff narratives from structured visit records (`GET /v1/visit-notes/{pnId}/ai-summary`) using **Spring AI 2.0 (`ChatClient`)**:

- **N+1-Free Aggregation:** Batch-fetches `VisitNote`, ranked `ICD-10 Diagnoses`, `Care Plans`, and `Lab Orders` with mapped ICDs using in-memory `groupingBy` assembly.
- **PII Redaction Boundary:** Strips `patientName`, `providerName`, `officeName`, and internal DB IDs (`tranId`) into a clean `AiVisitNoteInput` Java Record before calling the external LLM.
- **Graceful Deterministic Fallback:** Automatically returns a Java-built clinical summary (`aiGenerated: false`) if the LLM API times out or hits rate limits, preventing `500` errors.
- **RBAC Protected:** Secured via Spring Security `@PreAuthorize` for authorized clinical roles.

```mermaid
flowchart LR
    API["GET /ai-summary<br/>(JWT + RBAC)"] --> DB["N+1-Free Batch Queries<br/>(Visit, ICD-10, Labs, CarePlans)"]
    DB --> PII["PII Redaction Record<br/>(AiVisitNoteInput)"]
    PII --> AI["Spring AI ChatClient<br/>(Groq API)"]
    AI -->|Success| OK["Narrative Summary<br/>(aiGenerated: true)"]
    AI -.->|API Error / Timeout| FB["Deterministic Java Fallback<br/>(aiGenerated: false)"]
```

**New Environment Variables:** `GROQ_API_KEY` (LLM API key) and `GROQ_MODEL` (default: `openai/gpt-oss-120b`).

---

## 🛠️ Tech Stack

| Category                  | Technology                                           |
| :------------------------ | :--------------------------------------------------- |
| **Backend Framework**     | Java, Spring Boot, Spring Web, Spring Data JPA       |
| **Security**              | Spring Security, JWT (Access + Refresh Tokens), RBAC |
| **Database & Migrations** | PostgreSQL, Flyway                                   |
| **Mapping & Boilerplate** | MapStruct, Lombok, Java Records                      |
| **API Documentation**     | Springdoc OpenAPI (Swagger UI)                       |
| **Code Quality & DevOps** | SonarQube / SonarLint, Docker, Maven                 |

---

## 🧪 Demo Credentials (Role-Based Testing)

Use the credentials below via `POST /v1/auth/login` (or directly inside Swagger UI) to test role permissions:

| Role                 | Access Scope                                                | Demo Email          | Password   |
| :------------------- | :---------------------------------------------------------- | :------------------ | :--------- |
| **`FRONT_DESK`**     | Patient registration, Cases, and Insurance management       | `frontdesk@ims.com` | `Pass@123` |
| **`CLINICAL_STAFF`** | Pre-visit vitals, intake notes, and drafting lab orders     | `nurse@ims.com`     | `Pass@123` |
| **`DOCTOR`**         | Full clinical access: Diagnoses, Careplans, and Visit Notes | `doctor@ims.com`    | `Pass@123` |
| **`ADMIN`**          | Master data setup (Offices, Providers, ICDs) & overrides    | `admin@ims.com`     | `Pass@123` |

---

## 📂 Project Structure

```text
IMS-practice-SB-Project/
└── IMS_v2/
    ├── src/main/java/.../
    │   ├── config/          # SwaggerConfig, SecurityConfig, JpaAuditingConfig
    │   ├── controller/      # REST Controllers grouped by Core, Visit Notes & Setup
    │   ├── dto/             # Immutable Java Records (Requests & Responses)
    │   ├── entity/          # JPA Entities extending audited BaseEntity
    │   ├── exception/       # GlobalExceptionHandler & standardized ApiError
    │   ├── mapper/          # MapStruct interfaces
    │   ├── repository/      # Spring Data JPA Repositories
    │   ├── security/        # JWT Filter, Refresh Token & RBAC utilities
    │   └── service/         # Business logic layer
    └── src/main/resources/
        ├── db/migration/    # Flyway SQL migration scripts
        └── application.properties
```

---

## 🚀 Running Locally

### Prerequisites

- **Java 21+** & **Maven 3.9+**
- **PostgreSQL 17+**

### Setup Steps

1. **Clone the repository**

   ```bash
   git clone https://github.com/Shekh-Taukir/IMS-SB-Project
   cd IMS-practice-SB-Project/IMS_v2
   ```

2. **Configure environment variables** (or update `src/main/resources/application.properties`)

   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/ims_db
   export DB_USERNAME=postgres
   export DB_PASSWORD=your_password
   export JWT_SECRET=your_256_bit_secret_key
   ```

3. **Run the application** _(Flyway will automatically create all tables on startup)_

   ```bash
   mvn spring-boot:run
   ```

4. **Open Swagger UI**
   Navigate to `http://localhost:9081/swagger-ui/index.html`

---

## 🗺️ Roadmap

- [x] Core Patient, Case, Insurance & Visit Note modules
- [x] Flyway database migrations & JPA Auditing (`createdBy` / `updatedBy`)
- [x] JWT Authentication with Refresh Tokens & 4-Tier RBAC
- [x] Grouped OpenAPI / Swagger UI documentation
- [x] Dockerization & Cloud Deployment (Render + Cloud PostgreSQL)
- [x] Unit & Integration Testing (JUnit 5, Mockito, Testcontainers)
- [ ] Distributed Caching & Session/Token Management using Redis
- [ ] Event-driven Lab Order notifications using Apache Kafka
