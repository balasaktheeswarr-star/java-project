# SPICAS — Student Performance Intelligence & Career Analytics System

> **Engineering-grade Student Analytics Platform**
> Java Backend | MySQL | Bootstrap 5 | Chart.js

---

## Overview

SPICAS is a full-stack Java application that combines academic performance, competitive programming analytics, attendance tracking, activities, and ML-driven insights into one unified intelligence platform.

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Pure Java (JDK 11+), com.sun.net.httpserver |
| Database | MySQL 8.0 via JDBC |
| Frontend | HTML5 + Bootstrap 5.3 + Chart.js 4 + Font Awesome 6 |
| Security | PBKDF2WithHmacSHA256 password hashing, UUID session tokens |
| Sync | Java HttpClient → LeetCode GraphQL API |
| Scheduler | java.util.Timer (weekly sync) |
| Build | Apache Maven 3.8+ |

## Quick Start

### 1. Database Setup
```sql
-- Run in MySQL as root:
source setup.sql
```

### 2. Configure
Edit `src/main/resources/config.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/spicas_db?useSSL=false&serverTimezone=UTC
db.username=root
db.password=YOUR_PASSWORD
server.port=8080
```

### 3. Build
```cmd
mvn clean package
```

### 4. Run
```cmd
java -jar target/spicas-2.0.0.jar
```

### 5. Open
```
http://localhost:8080
```

## Default Credentials

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin@2024` |
| Advisor | `advisor1` | `Advisor@2024` |
| Staff | `staff1` | `Staff@2024` |
| Student | `stu001` | `Student@2024` |

## Features

- **Role-Based Access**: ADMIN / ADVISOR / STAFF / STUDENT
- **Student Management**: Full CRUD with academic profiles
- **Academic Analytics**: Semester-wise CGPA, SGPA, grades, attendance
- **Coding Intelligence**: LeetCode, HackerRank, CodeChef, Codeforces sync
- **Performance Intelligence Score**: ML-weighted 0-100 composite score
- **Trend Engine**: Improving / Stable / Declining classification
- **Risk Analysis**: At-risk student identification
- **Class Analytics**: Department and class-level comparisons
- **Leaderboard**: Multi-platform coding leaderboard
- **Activities**: Hackathons, certifications, projects, achievements
- **Reports**: Exportable performance reports
- **Audit Logs**: Full admin audit trail

## Package Structure

```
src/main/java/com/spicas/
├── Main.java
├── config/        AppConfig, DatabaseConfig
├── security/      Role, Session, PasswordHasher, SessionManager, AuthorizationService
├── model/         Student, AcademicRecord, CodingProfile, PerformanceScore ...
├── repository/    JDBC-based data access layer
├── service/       Business logic layer
├── analytics/     PerformanceAnalyzer, TrendAnalyzer, RankingService
├── ml/            RiskClassifier, GPAPredictor
├── sync/          LeetCodeSync, SyncService
├── scheduler/     SyncScheduler
├── web/           WebServer, Router, all Handlers
├── util/          Validator, AppException
└── exception/     AppException
```
