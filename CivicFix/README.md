# CivicFix — Smart Local Problem Reporting System

A beginner-friendly full-stack mini project using HTML, CSS, JavaScript, Java, Spring Boot, Spring Data JPA/Hibernate, and MySQL.

## Features
- Submit local civic issue reports
- Store reports in MySQL
- View all reports and summary counts
- Filter by status
- Update status to Pending, In Progress, or Resolved
- Calculate a simple priority score from severity and affected people
- Flag a possible duplicate when the same category and location already have an unresolved report
- Input validation and readable API errors

## Requirements
- JDK 17 or newer
- MySQL Server 8.x (or a compatible recent MySQL version)
- Maven 3.6+ if Maven is not bundled through an IDE
- IntelliJ IDEA, Eclipse, or VS Code with Java support (optional)

## 1. Set up the database
Start MySQL and run:

```sql
CREATE DATABASE civicfix;
```

The application is configured to create the database if it does not exist. The SQL above is an optional explicit setup step.

## 2. Configure the database password
Open `src/main/resources/application.properties`.

The default username is `root` and the default password is blank. Change the password if your local MySQL account uses one:

```properties
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
```

You can instead set environment variables `DB_USERNAME` and `DB_PASSWORD`. Do not commit real passwords to GitHub.

## 3. Run the application
From the folder containing `pom.xml`:

```bash
mvn spring-boot:run
```

Or open the project in IntelliJ IDEA, wait for Maven dependencies to load, then run `CivicFixApplication.java`.

Open **http://localhost:8080** in Chrome. The HTML, CSS, and JavaScript are served by Spring Boot, so you do not need to open `index.html` directly or install a separate frontend server.

## 4. REST API reference
Base URL: `http://localhost:8080/api/complaints`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/complaints` | List reports |
| GET | `/api/complaints/{id}` | Get one report |
| POST | `/api/complaints` | Submit a report |
| PATCH | `/api/complaints/{id}/status` | Update status |
| DELETE | `/api/complaints/{id}` | Delete a report |

Example POST body:

```json
{
  "title": "Pothole near bus stop",
  "category": "Road Damage",
  "description": "A deep pothole is difficult to see at night.",
  "location": "Main Road, Vijayapura",
  "severity": "HIGH",
  "affectedPeople": 30
}
```

Example PATCH body:

```json
{
  "status": "IN_PROGRESS"
}
```

Allowed categories: `Road Damage`, `Garbage`, `Streetlight`, `Water Leakage`, `Drainage`, `Other`.

Allowed severities: `LOW`, `MEDIUM`, `HIGH`.

Allowed statuses: `PENDING`, `IN_PROGRESS`, `RESOLVED`.

## 5. Test the app
1. Start MySQL.
2. Start the Spring Boot application.
3. Open `http://localhost:8080`.
4. Submit a sample complaint.
5. Confirm the report appears in the list and the counters update.
6. Change its status to In Progress and then Resolved.
7. Submit the same category and location again to see the duplicate warning.
8. Try an invalid API request in Postman and check the validation error.

## 6. Suggested GitHub upload
Create an empty GitHub repository named `CivicFix`. From this project folder:

```bash
git init
git add .
git commit -m "Build CivicFix civic issue reporting app"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/CivicFix.git
git push -u origin main
```

Replace `YOUR-USERNAME` with your GitHub username. Never commit passwords, API keys, or private information.

## Important limitations
This is a learning/demo application. The status controls are not protected by authentication or role-based access, so anyone who can reach the app can change or delete reports through the API. Do not deploy it as a real public civic service until authentication, authorization, rate limiting, privacy protections, and production database configuration are added. Duplicate detection is a basic category-and-location match, not AI or a guarantee that two reports describe the same physical problem.
