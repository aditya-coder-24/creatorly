# CREATORLY: AN INTELLIGENT SOCIAL MEDIA CREATOR DISCOVERY AND COLLABORATION RECOMMENDATION SYSTEM
**B.Tech Computer Science & Engineering — Final Year Project Report**

---

## 1. Abstract
Creatorly is a full-stack web platform engineered to solve the creator discovery and collaboration bottleneck faced by independent social media content creators. Built with Java 17, Spring Boot, Spring Security, Hibernate/JPA, MySQL, and a responsive HTML5/CSS3/JavaScript frontend, Creatorly implements a configurable weighted compatibility recommendation engine ($M = 0.35N + 0.25A + 0.20L + 0.20C$) to rank potential collaborators across content niche, audience size, geographic proximity, and shared collaboration interests.

## 2. Introduction
Content creators rely heavily on cross-promotions, joint reels, podcasts, and co-produced series to grow organically. However, discovering peers with comparable audience reach, complementary niches, and aligned creative goals remains manual and fragmented. Creatorly provides a dedicated collaboration workflow from discovery to pitch management and messaging.

## 3. Problem Statement
Existing social networks optimize for passive content consumption rather than structured creator-to-creator partnership discovery. Creators struggle with cold DMs getting lost in spam folders, mismatched audience tiers, and lack of transparent compatibility metrics.

## 4. Existing System
- Manual hashtag searching on Instagram/YouTube.
- Unstructured WhatsApp/Telegram creator groups with high noise.
- Influencer marketing agencies focused only on paid brand deals rather than peer-to-peer creator collaborations.

## 5. Proposed System
Creatorly introduces structured creator profiles, multi-criteria filtering, an explainable weighted compatibility algorithm, formal collaboration request lifecycles (`PENDING`, `ACCEPTED`, `REJECTED`, `CANCELLED`), permission-gated messaging, and database-backed notifications.

## 6. Objectives
1. Design an intuitive, responsive, Instagram-inspired creator dashboard.
2. Implement secure BCrypt + Spring Security session authentication and ownership enforcement.
3. Build a configurable, unit-tested Java matching service with transparent score explanations.
4. Provide end-to-end collaboration request management, messaging, and notifications backed by MySQL.

## 7. Scope of the Project
Covers user registration/login, onboarding, profile management with photo upload, discovery with search/filters/sorting, compatibility scoring, collaboration request workflow, accepted-partner messaging, and notifications. Excludes private social media scraping or unauthorized third-party APIs.

## 8. Software and Hardware Requirements
- **Hardware:** 8 GB RAM (minimum), Dual-Core 2.0 GHz+ CPU, 2 GB free disk space.
- **Software:** JDK 17, Apache Maven 3.8+, MySQL 8.0+, IntelliJ IDEA / VS Code, Postman, Modern Web Browser.

## 9. Technology Stack
- **Frontend:** HTML5, CSS3 (Custom Creatorly Theme), Vanilla JavaScript (ES6+), Font Awesome 6, Poppins/Inter typography.
- **Backend:** Java 17, Spring Boot 3.2.5, Spring Web, Spring Data JPA, Spring Security, Hibernate, Bean Validation.
- **Database:** MySQL 8.0 (InnoDB).
- **Testing:** JUnit 5, Mockito, Postman.

## 10. System Architecture
Layered 3-tier architecture:
1. **Presentation Layer:** Responsive HTML/CSS/JS pages communicating via Fetch API (`credentials: 'include'`).
2. **Application Layer:** Spring Boot REST Controllers -> Service Layer (`AuthService`, `CreatorProfileService`, `DiscoveryService`, `MatchingService`, `CollaborationService`, `MessageService`, `NotificationService`) -> Spring Security Filter Chain.
3. **Persistence Layer:** Spring Data JPA Repositories -> Hibernate ORM -> MySQL Database.

## 11. Database Design
Nine normalized tables in `creatorly_db`: `users`, `creator_profiles`, `niches`, `user_interests`, `collaboration_requests`, `matches`, `messages`, `notifications`, and `creator_posts`. Full DDL is provided in `database/schema.sql`.

## 12. ER Diagram (Mermaid)
```mermaid
erDiagram
    USERS ||--o| CREATOR_PROFILES : has
    USERS ||--o{ USER_INTERESTS : has
    USERS ||--o{ COLLABORATION_REQUESTS : sends
    USERS ||--o{ COLLABORATION_REQUESTS : receives
    USERS ||--o{ MATCHES : source
    USERS ||--o{ MATCHES : target
    COLLABORATION_REQUESTS ||--o{ MESSAGES : contains
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ CREATOR_POSTS : publishes
```

## 13. Use Case Diagram (Mermaid)
```mermaid
flowchart LR
    Creator((Content Creator))
    Creator --> UC1[Register & Login]
    Creator --> UC2[Complete Onboarding & Edit Profile]
    Creator --> UC3[Discover & Filter Creators]
    Creator --> UC4[View Match Score & Breakdown]
    Creator --> UC5[Send / Accept / Reject / Cancel Collab Request]
    Creator --> UC6[Message Accepted Collaborators]
    Creator --> UC7[View & Mark Notifications Read]
```

## 14. Data Flow Diagram — Level 0
```mermaid
flowchart LR
    User[Content Creator] -->|Auth, Profile, Filters, Requests, Messages| System((Creatorly System))
    System -->|Dashboard, Match Scores, Notifications, Chat| User
```

## 15. Data Flow Diagram — Level 1
```mermaid
flowchart TD
    U[Creator] --> P1[1.0 Auth & Security]
    P1 --> D1[(users)]
    U --> P2[2.0 Profile Management]
    P2 --> D2[(creator_profiles & user_interests)]
    U --> P3[3.0 Discovery & Matching Engine]
    D2 --> P3
    P3 --> D3[(matches)]
    U --> P4[4.0 Collaboration Workflow]
    P4 --> D4[(collaboration_requests)]
    P4 --> P6[6.0 Notification Service]
    U --> P5[5.0 Messaging]
    D4 --> P5
    P5 --> D5[(messages)]
    P6 --> D6[(notifications)]
```

## 16. Module Description
- **Auth Module:** Handles validation, duplicate checks, BCrypt hashing, and session cookies.
- **Profile Module:** Manages onboarding, visibility, and validated image uploads.
- **Discovery Module:** Filters database records by niche, city, follower range, content type, collaboration preferences, and sorts dynamically.
- **Matching Module:** Computes weighted scores and human-readable compatibility explanations.
- **Collaboration Module:** Enforces business rules (no self-requests, no duplicate pending requests, strict sender/receiver ownership).
- **Messaging & Notifications Modules:** Enables accepted-pair chat and event-driven alerts.

## 17. Matching Algorithm Explanation
$$M = (0.35 \times N) + (0.25 \times A) + (0.20 \times L) + (0.20 \times C)$$
- **Niche ($N$):** Exact primary match = 100; secondary-primary overlap = 85; related niche graph = 75; unrelated = 25.
- **Audience ($A$):** $20 + 80 \times (\min(f_1, f_2) / \max(f_1, f_2))^{0.55}$ with zero-follower safe handling.
- **Location ($L$):** Same city = 100; same Indian state (via city-to-state map) = 70; different state = 30.
- **Interests ($C$):** Scaled Jaccard similarity over normalized collaboration interests.
- **Tiers:** 90–100 Excellent Match, 75–89 Strong Match, 60–74 Good Match, <60 Low Compatibility.

## 18. API Documentation
See `README.md` and `docs/Creatorly_Postman_Collection.json` for full endpoint payloads and status codes.

## 19. Test Cases
| ID | Module | Test Scenario | Expected Outcome |
|---|---|---|---|
| TC-01 | Auth | Register with duplicate email | HTTP 400 with clear error message |
| TC-02 | Auth | Login with valid credentials | HTTP 200 + authenticated session cookie |
| TC-03 | Matching | Same niche + same city + similar followers | Overall score >= 90 (Excellent Match) |
| TC-04 | Matching | Zero followers & null location | Safe execution, no exception, score 0–100 |
| TC-05 | Collab | Send request to self | HTTP 400 Bad Request |
| TC-06 | Collab | Sender tries to accept own request | HTTP 403 Forbidden |
| TC-07 | Messaging | Unrelated user reads conversation | HTTP 403 Forbidden |

## 20. Testing Results
Unit tests implemented in `MatchingServiceTest.java` and `CollaborationServiceTest.java` verify core business logic and edge cases via `mvn test`.

## 21. Screenshots
*(Capture screenshots of Landing Page, Login, Dashboard, Discover Creators, Creator Profile Match Breakdown, Collaborations, and Messages after running locally on `http://localhost:8080`.)*

## 22. Limitations
- Uses 5-second REST polling instead of WebSockets for messaging.
- Creator follower counts are self-reported (no scraping or unofficial Instagram API).
- Matching weights are static per configuration rather than ML-trained on historical outcomes.

## 23. Future Enhancements
- Official Instagram/YouTube API OAuth verification where permitted.
- Real-time WebSocket chat & typing indicators.
- AI-powered collaborative content idea generator & campaign tracker.
- Creator ratings, reviews, and brand sponsorship marketplace.

## 24. Conclusion
Creatorly demonstrates a complete, secure, and well-architected full-stack web application combining modern UI/UX design with an explainable algorithmic recommendation engine tailored for content creators.

## 25. References
1. Spring Boot 3.2 Documentation — https://docs.spring.io/spring-boot/
2. Spring Security Reference — https://docs.spring.io/spring-security/
3. Hibernate ORM & Spring Data JPA Documentation — https://spring.io/projects/spring-data-jpa
4. MySQL 8.0 Reference Manual — https://dev.mysql.com/doc/
