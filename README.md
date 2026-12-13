
# CyberShield Pakistan

## Project Description
CyberShield Pakistan is a Java-based web application
designed to help individuals report common cyber
incidents and access verified cybersecurity awareness
information.

## Objectives
- Provide a structured cyber incident reporting platform.
- Allow moderators to review submitted reports.
- Share anonymised cybersecurity alerts.
- Promote safe digital practices in Pakistan.

## Technologies
- Java 21
- Spring Boot
- Spring MVC and Thymeleaf
- PostgreSQL
- Spring Data JPA
- Spring Security
- Bootstrap 5
- Chart.js and Leaflet
- Maven

## Main Users
1. Reporter
2. Moderator
3. Public Visitor

## Features
- **Registration and login** for reporters; a seeded moderator account.
- **Incident reporting**: reporters submit incidents by category and track them under "My Incidents".
- **Moderator review**: moderators review incidents, change their status and keep a status history.
- **Notifications**: reporters are notified when their incident's status changes.
- **Threat alerts**: moderators publish anonymised alerts with a risk level; the public can view them.
- **Scam pattern detection**: recurring scam patterns are detected from reports and shown as emerging threats.
- **Analytics and threat map**: charts of incident trends and a map of incidents across Pakistan's provinces.
- **Live dashboard**: a summary of real incident, alert and notification data.

## Requirements
- JDK 21
- PostgreSQL (the app uses `ddl-auto: update`, so tables are created on first start)
- Internet access for the first Maven build (dependencies) and for the map's OpenStreetMap tiles

## Configuration (secrets are NOT included)
`application.yaml` optionally imports `config/application-secrets.yml` from the path written in
that file. Create it (never commit it) with:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cybershield
    username: YOUR_DB_USER
    password: YOUR_DB_PASSWORD
app:
  moderator:
    password: CHOOSE_A_MODERATOR_PASSWORD
```

If your machine does not have that exact path, either edit the `spring.config.import` path in
`src/main/resources/application.yaml`, or provide the same values as environment variables:
`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`,
`APP_MODERATOR_PASSWORD`.

The seeded moderator account is `moderator@cybershield.pk`.

## Run
```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```
Open http://localhost:8080. Reporters register at `/register`; the moderator signs in at `/login`.

## Project Structure
- `src/main/java/com/cybershield/domain` — JPA entities and enums
- `src/main/java/com/cybershield/repository` — Spring Data repositories
- `src/main/java/com/cybershield/service` — business logic
- `src/main/java/com/cybershield/controller` — MVC controllers
- `src/main/java/com/cybershield/config` — security configuration and data seeders
- `src/main/resources/templates` — Thymeleaf pages (shared layout in `fragments/layout.html`)
- `src/main/resources/static` — CSS, JavaScript, images and self-hosted Bootstrap, Chart.js, Leaflet and IBM Plex fonts

## Group Members
- Student 1: Muhammad Eshan Moazzam (053)
- Student 2: Waleed Ijaz Kayani (091)

## Project Status
Implementation complete: requirements, design and working application.
