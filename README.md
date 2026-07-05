# Arya Learning System - BFF (Backend for Frontend)

The BFF service for the Arya Learning System. This acts as the central data hub, serving APIs to both the Mobile App (for the child) and the AI Agent (for the curriculum planner).

## Tech Stack
* **Framework:** Java 21 / Spring Boot 3.4.0
* **Database:** MongoDB
* **Dependencies:** Spring Data MongoDB, Spring Web, Lombok, Actuator

## Prerequisites
* **Java 21**
* **Maven 3.8+**
* **MongoDB 7.0+** running locally (or adjust the URI in `application.yml`)

## Setup & Running

1. **Configure MongoDB Connection:**
   Open `src/main/resources/application.yml` and ensure the `spring.data.mongodb.uri` points to your MongoDB instance. By default it uses `mongodb://localhost:27017/arya_learning`.

2. **Build the project:**
   ```bash
   mvn clean install
   ```
   *(Note: The `maven-compiler-plugin` is configured specifically for Lombok compatibility with Java 21)*

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
   The service will start on port `8080`.

## API Structure

The BFF exposes two main sets of REST APIs:

### Mobile Endpoints (Prefix: `/api`)
Consumed by the React Native app.
* `GET /api/children/{id}/dashboard`: High-level summary of progress, streak, XP, and next lesson.
* `GET /api/children/{id}/lessons/{subject}`: Fetch learning path for a subject.
* `GET /api/lessons/{id}`: Fetch lesson content.
* `POST /api/assessments`: Submit quiz answers and calculate XP/rewards.
* `GET /api/children/{id}/rewards`: Fetch earned badges and medals.

### Agent Endpoints (Prefix: `/api/agent`)
Consumed by the Python AI Agent.
* `POST /api/agent/courses`: Upsert course skeletons.
* `POST /api/agent/lessons`: Bulk upsert newly generated lesson content.
* `GET /api/agent/children/{id}/progress`: Fetch detailed mastery scores for adaptation logic.
* `GET /api/agent/children/{id}/assessment-results`: Fetch recent quiz results.

## Data Initialization
On startup, `DataInitializer.java` will automatically create a default child profile ("Arya", age 7) if the database is empty, so you can start testing immediately.
