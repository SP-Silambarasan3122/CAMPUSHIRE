# CampusHire – Campus Placement Management System

A full-stack placement portal for students, recruiters and administrators. It demonstrates JWT authentication, role-based authorization, REST APIs, MySQL relationships, eligibility checking and application status tracking.

## Features

### Student
- Register and login
- Complete academic profile
- View open placement drives
- Automatic CGPA and department eligibility
- Apply once per drive
- Track Applied, Shortlisted, Interview, Selected and Rejected status

### Company
- Maintain company profile
- Publish or close placement drives
- Set minimum CGPA and eligible departments
- View applicants and update selection status
- View recruiter dashboard statistics

### Admin
- View students, companies, jobs, applications and selections
- Review all registered accounts and placement drives

## Technology

- Frontend: React 19, Vite 8, Axios, responsive CSS
- Backend: Java 21, Spring Boot 3.5, Spring Security, JWT
- Database: MySQL
- Tools: Postman, GitHub Actions

## Requirements

- Java 21
- Maven 3.9+
- Node.js 20.19+ or 22.12+
- MySQL 8+

## Start the project

### 1. Create the database

Run `database/campushire.sql` in MySQL Workbench, or run:

```sql
CREATE DATABASE campushire;
```

### 2. Configure MySQL

Open:

```text
backend/src/main/resources/application.properties
```

Change the default password when required:

```properties
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
```

Example:

```properties
spring.datasource.password=${DB_PASSWORD:mysql123}
```

### 3. Start backend

```bash
cd backend
mvn spring-boot:run
```

API health URL:

```text
http://localhost:8080/api/public/health
```

### 4. Start frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open:

```text
http://localhost:5173
```

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Student | student@campushire.com | Student@123 |
| Company | hr@techwave.com | Company@123 |
| Admin | admin@campushire.com | Admin@123 |

Demo accounts are created automatically when `SEED_DEMO=true`.

## Eligibility rules

A student can apply only when:

1. The drive is open.
2. The deadline has not passed.
3. Student CGPA meets the minimum.
4. Student department appears in the comma-separated department list.
5. The student has not already applied.

Example departments:

```text
CSE, IT, ECE
```

Use `ALL` to accept every department.

## Main API routes

```text
POST   /api/auth/register
POST   /api/auth/login
GET    /api/public/jobs

GET    /api/student/profile
PUT    /api/student/profile
GET    /api/student/jobs
POST   /api/student/jobs/{jobId}/apply
GET    /api/student/applications

GET    /api/company/profile
PUT    /api/company/profile
POST   /api/company/jobs
GET    /api/company/jobs
PATCH  /api/company/jobs/{id}/status
GET    /api/company/jobs/{id}/applications
PATCH  /api/company/applications/{id}/status

GET    /api/admin/stats
GET    /api/admin/users
GET    /api/admin/jobs
```

## Deployment variables

Backend:

```text
PORT
DB_URL
DB_USERNAME
DB_PASSWORD
FRONTEND_URL
JWT_SECRET
JWT_EXPIRATION_MS
SEED_DEMO
```

Frontend:

```text
VITE_API_URL=https://YOUR-BACKEND/api
```

Before production, change `JWT_SECRET`, disable demo seeding and use secure database credentials.

## GitHub upload

```bash
git init
git add .
git commit -m "Build CampusHire placement management system"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/CAMPUSHIRE.git
git push -u origin main
```

## Suggested screenshots

1. Landing page
2. Student profile and job eligibility
3. Student application tracking
4. Company create-drive form
5. Company applicants table
6. Admin dashboard
