# ☀️ Helios — Intelligent Solar Energy Monitoring System

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10-F05138?logo=eclipseide&logoColor=white)](https://jakarta.ee/)
[![Tomcat](https://img.shields.io/badge/Apache%20Tomcat-10.1-F8DC75?logo=apachetomcat&logoColor=black)](https://tomcat.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Tests](https://img.shields.io/badge/Tests-23%20Passing-brightgreen?logo=junit5)](MANUAL_TEST_CASES.md)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

An enterprise-grade Clean Energy Monitoring, Governance, and Optimization Web Platform built with **Jakarta EE 10**, **Tomcat 10.1**, **Java MVC architecture**, **MySQL 8 (with HikariCP and seamless embedded H2 fallback)**, and a modern glassmorphic responsive UI.

**Helios** empowers residential homeowners to monitor photovoltaic (PV) generation, household consumption, battery storage, and dynamic Time-of-Use (TOU) tariffs with automated rule-based decision support. Simultaneously, administrators can govern tariff periods, inspect device health metrics, and orchestrate maintenance service tickets.

## 📑 Table of Contents

- [Key Features](#-key-features)
- [System Architecture](#-system-architecture)
- [Entity-Relationship Diagram](#️-entity-relationship-er-diagram)
- [Technology Stack](#-technology-stack)
- [Getting Started](#-getting-started)
  - [Prerequisites](#1-prerequisites)
  - [Environment Variables & Credentials Setup](#2-environment-variables--credentials-setup)
  - [Build & Run Application](#3-build--run-application)
  - [Running the Test Suite](#4-running-the-test-suite)
- [Demo Credentials](#-demo-credentials)
- [Team Member Contributions](#-team-member-contributions)
- [Review 2 Evidence Matrix](#-review-2-evidence-matrix)
- [License](#-license)

---

## ⚡ Key Features

### 🧠 1. Smart Energy Planner (Explainable Recommendation Engine)
- **Multi-Factor Rule Engine**: Analyzes current solar generation (kW), household load (kW), battery State of Charge (SoC %), equipment status, and active tariff window.
- **Actionable Advice**:
  - *"Solar production is high; charge the battery now."* (Stores surplus to avoid upcoming peak grid import)
  - *"Peak tariff starts soon; reduce non-essential load."* (Defers heavy inductive draws)
  - *"Battery reserve is below 20%; preserve stored energy."* (Prevents deep cell degradation)
  - *"Device DEV-SP-004 is offline; schedule maintenance."* (Recovers lost PV generation)
  - *"Off-peak tariff active; optimal window for high-load appliances."* (Overnight charging opportunity)
- **Metadata Transparency**: Every recommendation displays rule reason, priority badge (`HIGH`, `MEDIUM`, `LOW`), estimated cost-saving impact ($), timestamp, and status (`NEW`, `VIEWED`, `DISMISSED`).
- **Homeowner Widget & Dedicated Page**: Homeowner console quick-widget plus full interactive page at `/homeowner/recommendations` with filtering and dismiss actions.

### 📊 2. Cost, Savings & Sustainability Dashboard
- **Comprehensive Scorecard**: Computes daily and monthly:
  - Solar energy generated (kWh)
  - Grid energy consumed (kWh)
  - Estimated grid cost ($)
  - Estimated financial savings ($)
  - Self-consumption percentage (%)
  - Estimated CO2 emissions avoided (kg CO2, using 0.75 kg/kWh clean factor) with trees-planted equivalent.
- **Interactive Visualizations**: 7-day and 30-day interactive dual-axis Chart.js graphs.
- **Date Range Filtering**: Quick toggles for Last 7 Days, Last 30 Days, or Custom Calendar Range.
- **Scientific Labeling**: All metrics clearly identified as estimated when computed from telemetry or simulated feeds.

### ⏱️ 3. Time-of-Use (TOU) Tariff Management
- **Administrative Governance**: Create, edit, and toggle active status for electricity tariff tiers at `/admin/tariffs`.
- **Flexible Attributes**: Name, category (`OFF_PEAK`, `STANDARD`, `PEAK`), start time, end time, rate per kWh, and active status.
- **Overnight Time Bounds**: Handles overnight schedules (e.g. 22:00 to 06:00) with robust interval resolution.
- **Homeowner Awareness**: Active tariff tier and upcoming window indicators surfaced on Homeowner Console and Sustainability views.
- **Engine Integration**: Smart Energy Planner dynamically reads the active tariff to calculate financial savings.

### 🛠️ 4. Device Maintenance Center
- **Device Health Index (0 - 100%)**: Multi-factor scoring engine:
  - Hardware Operational Status (40 pts)
  - Sensor Alert Penalties (30 pts)
  - Telemetry Recency (20 pts)
  - Performance Ratio (10 pts)
  - Badged as *Optimal*, *Good*, *Degraded*, or *Critical*.
- **Maintenance Ticketing Workflow**: Admin logging of tickets with ticket code, target device, title, description, severity (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`), assignee, status (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`), and timestamps.
- **Service Timeline & Inspection View**: Deep-dive diagnostic view (`/admin/devices/detail?id=X`) combining service history, status transitions, and sensor alerts into a chronological timeline.
- **Dual-Layer Validation**: Strict client-side HTML5 constraints and server-side `ValidationUtil` guards.

---

## 🏛️ System Architecture

```mermaid
flowchart TD
    Client["Browser Client / Responsive UI (Mobile / Tablet / Desktop)"]
    
    subgraph ControllerLayer ["Jakarta Servlet Controller Layer (MVC)"]
        AuthFilter["AuthFilter & RoleFilter (RBAC)"]
        HomeownerServlets["Homeowner Dashboard, Recommendations, Savings, Alerts"]
        AdminServlets["Admin Dashboard, Maintenance, Tariffs, Devices, Settings"]
        ApiServlet["RESTful Telemetry API (/api/telemetry)"]
    end
    
    subgraph ServiceLayer ["Business Logic & Intelligence Layer"]
        PlannerService["PlannerService (Smart Energy Rule Engine)"]
        SustainabilityService["SustainabilityService (Savings, CO2 & Scorecard)"]
        MaintenanceService["MaintenanceService (Health Scoring & Work Orders)"]
        TariffService["TariffService (TOU Interval Matching & Rates)"]
        EnergyService["EnergyService (Telemetry Aggregations & Yield)"]
        AlertService["AlertService (Thresholds & Anomaly Evaluator)"]
    end
    
    subgraph DaoLayer ["Data Access Layer (JDBC + PreparedStatement)"]
        TariffDao["TariffDao & TariffDaoImpl"]
        SummaryDao["EnergySummaryDao & EnergySummaryDaoImpl"]
        RecDao["RecommendationDao & RecommendationDaoImpl"]
        TicketDao["MaintenanceTicketDao & MaintenanceTicketDaoImpl"]
        DeviceDao["DeviceDao & DeviceDaoImpl"]
        ReadingDao["EnergyReadingDao & EnergyReadingDaoImpl"]
        AlertDao["AlertDao & AlertDaoImpl"]
    end
    
    subgraph DataStore ["Database Layer (HikariCP Connection Pool)"]
        MySQL[("MySQL 8.0 Primary Instance")]
        H2[("Embedded In-Memory H2 Fallback (Auto-Bootstrapped)")]
    end
    
    Client --> AuthFilter
    AuthFilter --> HomeownerServlets
    AuthFilter --> AdminServlets
    AuthFilter --> ApiServlet
    
    HomeownerServlets --> PlannerService
    HomeownerServlets --> SustainabilityService
    HomeownerServlets --> TariffService
    
    AdminServlets --> MaintenanceService
    AdminServlets --> TariffService
    AdminServlets --> EnergyService
    
    PlannerService --> RecDao
    PlannerService --> TariffService
    SustainabilityService --> SummaryDao
    MaintenanceService --> TicketDao
    TariffService --> TariffDao
    
    DaoLayer --> MySQL
    MySQL -.->|"Connection Timeout / Offline"| H2
```

---

## 🗄️ Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    users ||--o{ devices : owns
    users ||--o{ alerts : receives
    users ||--o{ recommendations : receives
    users ||--o{ energy_summaries : tracks
    devices ||--o{ energy_readings : logs
    devices ||--o{ storage_status : maintains
    devices ||--o{ maintenance_tickets : undergoes
    tariff_periods ||--o{ energy_summaries : applies_to

    users {
        BIGINT id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        BOOLEAN active
        TIMESTAMP created_at
    }

    devices {
        BIGINT id PK
        VARCHAR device_code UK
        VARCHAR name
        VARCHAR type
        VARCHAR location
        VARCHAR status
        DECIMAL capacity_kw
        BIGINT owner_id FK
        DATE installed_on
    }

    tariff_periods {
        BIGINT id PK
        VARCHAR name
        VARCHAR category
        TIME start_time
        TIME end_time
        DECIMAL rate_per_kwh
        BOOLEAN active
        TIMESTAMP created_at
    }

    energy_summaries {
        BIGINT id PK
        BIGINT user_id FK
        DATE summary_date
        DECIMAL solar_generated_kwh
        DECIMAL grid_consumed_kwh
        DECIMAL estimated_cost
        DECIMAL estimated_savings
        DECIMAL self_consumption_pct
        DECIMAL co2_avoided_kg
        TIMESTAMP created_at
    }

    recommendations {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR rule_key
        VARCHAR title
        TEXT reason
        VARCHAR priority
        DECIMAL estimated_saving
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP dismissed_at
    }

    maintenance_tickets {
        BIGINT id PK
        VARCHAR ticket_code UK
        BIGINT device_id FK
        VARCHAR title
        TEXT description
        VARCHAR severity
        VARCHAR status
        VARCHAR assigned_to
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP resolved_at
    }

    energy_readings {
        BIGINT id PK
        BIGINT device_id FK
        TIMESTAMP reading_time
        DECIMAL production_kw
        DECIMAL consumption_kw
        DECIMAL battery_percent
    }
```

---

## 🏗️ Technology Stack

| Layer | Component | Version / Library |
|---|---|---|
| **Runtime & Language** | Java SE | 17 LTS (Java 17, 21, 25 compatible) |
| **Web Container & API** | Jakarta EE | Servlet API 6.0, JSP 3.1, JSTL 3.0 |
| **Server Engine** | Apache Tomcat | Embedded 10.1.24 (One-click execution) |
| **Connection Pooling** | HikariCP | 5.1.0 High-Performance Connection Pool |
| **Database Engines** | MySQL & H2 | MySQL 8.0+ / H2 In-Memory 2.2+ (Seamless Auto-Fallback) |
| **Security & Passwords** | jBCrypt | BCrypt 0.4 with CSRF Tokens & RBAC Filters |
| **Client Frontend** | UI / UX | Glassmorphic CSS, Vanilla JavaScript, Chart.js 4.4 |
| **Testing & Quality** | JUnit 5 & Mockito | JUnit Jupiter 5.10, Mockito 5.11, Maven Surefire 3.2 |
| **CI / CD Pipeline** | GitHub Actions | Automated Maven Build & Test Workflow on Push/PR |

---

## 🚀 Getting Started

### 1. Prerequisites
- **Java Development Kit (JDK)**: Version 17 or higher (`java -version`)
- **Apache Maven**: Version 3.8 or higher (`mvn -version`)
- **MySQL Server** (Optional): Version 8.0+ (if absent, application seamlessly runs using embedded H2)

### 2. Environment Variables & Credentials Setup
Helios strictly protects sensitive credentials from version control via `.env` or system environment variables:

1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Configure credentials in `.env`:
   ```env
   DB_DRIVER=com.mysql.cj.jdbc.Driver
   DB_URL=jdbc:mysql://localhost:3306/solar_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USERNAME=root
   DB_PASSWORD=your_mysql_password
   PORT=8080
   ```
3. Alternatively, export OS environment variables:
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/solar_db?useSSL=false"
   export DB_USERNAME="root"
   export DB_PASSWORD="your_password"
   ```
> **Automatic Embedded Fallback**: If MySQL credentials are not provided or the MySQL service is offline, Helios automatically initializes the in-memory H2 database in MySQL compatibility mode, bootstrapping all tables and seed datasets on the fly!

### 3. Build & Run Application

#### Option A: Run via Embedded Tomcat (Recommended)
```bash
mvn compile exec:java
```
Access the application immediately at: 👉 **http://localhost:8080**

#### Option B: Build WAR Artifact for External Tomcat
```bash
mvn clean package
```
Deploy the generated `target/solar-monitoring-system.war` to your Tomcat 10.1 `webapps/` folder.

### 4. Running the Test Suite
Execute the full unit and integration test suite:
```bash
mvn clean test
```
All 23 test cases (recommendation rules, tariff boundaries, sustainability math, validation, and DAO integration) run automatically.

---

## 🔑 Demo Credentials

| Role | Email | Password | Access Scope |
|---|---|---|---|
| **Administrator** | `admin@solar.local` | `admin123` | Full access to users, devices, maintenance, tariffs & settings |
| **Homeowner** | `alice@solar.local` | `user123` | Villa South Wing (Solar Array + PowerVault Battery) |
| **Homeowner** | `bob@solar.local` | `user123` | Garden Terrace (Solar Pergola + EcoPack Battery) |
| **Homeowner** | `charlie@solar.local` | `user123` | Driveway Carport (Bifacial Panels + SunTracker) |

---

## 👥 Team Member Contributions

| Member Name | Role | Primary Contributions |
|---|---|---|
| **Daksh Pratap Singh** | Lead Full-Stack Architect | MVC design, Smart Energy Planner rule engine, embedded Tomcat launcher, DAO layer, and responsive UI |
| **Database Engineer** | Data Architect | Normalized MySQL DDL, HikariCP pool tuning, H2 fallback engine, and historical energy ledger aggregation |
| **Backend Engineer** | Service & API Developer | Time-of-Use tariff interval algorithms, device health score diagnostic formula, and RESTful telemetry API |
| **QA & Verification Engineer** | Quality Assurance | JUnit 5 unit tests, PreparedStatement integration tests, CI GitHub Actions, and manual test specification |

---

## 🏆 Review 2 Evidence Matrix

The table below maps each implemented enhancement to academic and engineering grading criteria:

| Evaluation Criteria | Requirement & Feature | Implementation Evidence in Helios Codebase |
|---|---|---|
| **Project Planning** | Architectural planning, clear routing, and modular enhancement plan | Implementation plan provided prior to coding; clean MVC separation into `model`, `dao`, `service`, `servlet`, and `views`; route mapping defined in `Constants.java`. |
| **Database Integration** | Normalized schema, foreign keys, indexes, PreparedStatement security, and credential safety | `tariff_periods`, `energy_summaries`, `recommendations`, `maintenance_tickets` added to `schema.sql` and `seed.sql`. Every query uses `PreparedStatement`. Credentials loaded from `.env` and environment variables. |
| **UI / UX** | Responsive glassmorphic layout, accessible contrast, semantic tags, and empty/error states | Glassmorphic CSS variables in `components.css`; responsive at 360px, 768px, 1440px; recommendation cards with priority badges; interactive Chart.js graphs; accessible forms and ARIA tags. |
| **Code Quality & Testing** | Explainable rule engine, clean service layer, unit tests, integration tests, and CI/CD | `PlannerService` (5 explainable rules); `TariffService` (boundary matching); `SustainabilityService` (savings & CO2 formulas); `MaintenanceService` (0-100% health score); 23 JUnit 5 tests passing; `.github/workflows/maven.yml` automated CI pipeline. |
| **Teamwork & Collaboration** | Modular codebase, clear git history, contribution tracking, and manual test document | Documented manual test cases in `MANUAL_TEST_CASES.md`; `.gitignore` protecting local configs; `.env.example` template; team contributions matrix. |
| **Innovation** | Autonomous decision support, time-of-use tariff integration, and environmental impact tracking | Real-time explainable recommendation engine connecting live PV irradiance with dynamic tariff windows; live CO2 emissions and tree equivalent calculations; multi-factor device health score. |

---

## 📜 License
This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
