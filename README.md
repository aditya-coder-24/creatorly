# Creatorly — Creator Collaboration Finder
**Tagline:** *Connect. Collaborate. Create.*

Creatorly is a full-stack Java 17 + Spring Boot + MySQL web application designed for social media content creators to discover compatible collaboration partners using an intelligent weighted matching algorithm.

## Features
- **Instagram-Inspired Clean White UI**: Fixed left sidebar with creator profile, stats, highlights, and 9 navigation links; top search & action bar; Featured Creators gradient-ring strip; responsive multi-column creator feed.
- **Spring Security + BCrypt Authentication**: Registration, Login (email or username), Session-based auth, Logout, and strict resource ownership validation.
- **Creator Onboarding & Profile Management**: 15 niches, 8 content types, profile editing, and validated profile picture upload (JPG/PNG/WEBP/GIF up to 5MB).
- **Intelligent Creator Matching Engine (`MatchingService`)**:
  $$M = (0.35 \times N) + (0.25 \times A) + (0.20 \times L) + (0.20 \times C)$$
  - Niche Compatibility (35%): Exact match (100), Secondary overlap (85), Related niche (75), Unrelated (25)
  - Audience Compatibility (25%): Safe follower-ratio similarity
  - Location Compatibility (20%): Same city (100), Same Indian state (70), Different state (30)
  - Collaboration Interests (20%): Jaccard overlap on shared interests
- **Discover Creators**: Live database search, 6 filters, and 4 sorting modes.
- **Collaboration Requests**: Send, Accept, Reject, and Cancel with self-request & duplicate-pending prevention.
- **Messaging & Notifications**: REST-based chat (unlocked on accepted collaborations) with 5-second polling and database-backed notifications.

## Quick Start (IntelliJ IDEA or VS Code)

### Prerequisites
- **Java 17** (JDK 17)
- **Maven 3.8+**
- **MySQL 8.0+**

### 1. Configure MySQL
Ensure MySQL is running on `localhost:3306`. Update `src/main/resources/application.properties` if your MySQL username/password differs from `root`/`root`:
```properties
spring.datasource.username=root
spring.datasource.password=root
```
*(Optional)* You can also import `database/schema.sql` directly in MySQL Workbench.

### 2. Run the Application
From IntelliJ IDEA (run `CreatorlyApplication.java`) or via terminal:
```bash
mvn spring-boot:run
```
On first boot, `DataSeeder` automatically creates `creatorly_db` tables and seeds **16 fictional Indian creator profiles**, **6 collaboration requests**, **messages**, **notifications**, and **6 showcase feed posts**.

### 3. Open in Browser
Visit: **http://localhost:8080**

### Demo Login Credentials
| Role | Email | Username | Password |
|---|---|---|---|
| Demo Creator 1 (Mumbai, Travel) | `aarav@creatorly.in` | `aarav.creates` | `Creator@123` |
| Demo Creator 2 (Mumbai, Fashion) | `ananya@creatorly.in` | `ananya.styles` | `Creator@123` |
| Demo Creator 3 (Bengaluru, Tech) | `rohan@creatorly.in` | `rohan.techlab` | `Creator@123` |
| Demo Creator 4 (Mumbai, Photography) | `meera@creatorly.in` | `meera.frames` | `Creator@123` |

*(All 16 seeded demo accounts share the password `Creator@123`.)*

### 4. Run Unit Tests
```bash
mvn test
```

## REST API Summary
- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`
- `GET /api/creators`, `GET /api/creators/{id}`, `POST /api/creators/profile`, `PUT /api/creators/profile`, `POST /api/creators/profile/picture`
- `GET /api/creators/dashboard`, `GET /api/creators/search`, `GET /api/creators/recommendations`, `GET /api/creators/{id}/match-score`
- `POST /api/collaborations`, `GET /api/collaborations/received`, `GET /api/collaborations/sent`, `PUT /api/collaborations/{id}/accept`, `PUT /api/collaborations/{id}/reject`, `DELETE /api/collaborations/{id}`
- `GET /api/messages/conversations`, `GET /api/messages/{conversationId}`, `POST /api/messages`
- `GET /api/notifications`, `PUT /api/notifications/{id}/read`, `PUT /api/notifications/read-all`

Import `docs/Creatorly_Postman_Collection.json` into Postman to test all endpoints.
