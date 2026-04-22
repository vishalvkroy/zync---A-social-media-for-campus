# ⚡ Zync — Campus Social Network

A **pure Java desktop application** built with **JavaFX + Spring Boot + PostgreSQL**.
No Node.js. No React. One JAR file runs everything.

---

## Tech Stack

| Layer     | Technology                          |
|-----------|-------------------------------------|
| Frontend  | JavaFX 21 + FXML + CSS              |
| Backend   | Spring Boot 3 (embedded Tomcat)     |
| Database  | PostgreSQL 16                       |
| Auth      | Spring Security + JWT               |
| Real-time | WebSocket (STOMP)                   |
| Build     | Maven                               |
| ORM       | Spring Data JPA (Hibernate)         |
| Migration | Flyway                              |

---

## Prerequisites

Install these before running Zync:

1. **JDK 21** — https://adoptium.net (choose Temurin 21 LTS)
2. **PostgreSQL 16** — https://www.postgresql.org/download
3. **Maven 3.9+** — https://maven.apache.org/download.cgi  
   *(or use the IntelliJ built-in Maven)*

---

## Database Setup

Open **pgAdmin 4** or **psql** and run:

```sql
CREATE DATABASE zync_db;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE zync_db TO postgres;
```

> Flyway will automatically create all tables when you first run the app.

---

## Configuration

Edit `src/main/resources/application.properties` if your PostgreSQL credentials differ:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/zync_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

---

## Run the App

```bash
# 1. Clone / extract the project
cd zync

# 2. Build
mvn clean package -DskipTests

# 3. Run
mvn javafx:run
```

Or open the project in **IntelliJ IDEA**, right-click `ZyncApp.java` → Run.

---

## Project Structure

```
zync/
├── pom.xml                                         ← Maven dependencies
└── src/main/
    ├── java/com/zync/
    │   ├── ZyncApp.java                            ← JavaFX entry point
    │   ├── ZyncServer.java                         ← Spring Boot launcher
    │   ├── model/                                  ← JPA entities
    │   │   ├── User.java
    │   │   ├── Post.java
    │   │   ├── Comment.java
    │   │   ├── Message.java
    │   │   ├── HackathonRequest.java
    │   │   ├── Event.java
    │   │   ├── Club.java
    │   │   └── Notification.java
    │   ├── dto/
    │   │   └── DTOs.java                           ← All request/response DTOs
    │   ├── repository/
    │   │   └── Repositories.java                   ← All JPA repositories
    │   ├── service/
    │   │   ├── AuthService.java
    │   │   ├── PostService.java
    │   │   ├── MessageService.java
    │   │   ├── UserService.java
    │   │   ├── HackathonService.java
    │   │   └── EventService.java
    │   ├── api/
    │   │   ├── rest/
    │   │   │   ├── Controllers.java                ← All REST endpoints
    │   │   │   └── GlobalExceptionHandler.java
    │   │   └── websocket/
    │   │       └── ChatWebSocketController.java
    │   ├── config/
    │   │   ├── SecurityConfig.java
    │   │   └── WebSocketConfig.java
    │   ├── security/
    │   │   ├── JwtUtil.java
    │   │   └── JwtAuthFilter.java
    │   ├── util/
    │   │   ├── ApiClient.java                      ← JavaFX → Spring HTTP client
    │   │   └── SessionState.java                   ← Logged-in user state
    │   └── controller/                             ← JavaFX screen controllers
    │       ├── LoginController.java
    │       ├── MainController.java
    │       ├── FeedController.java
    │       ├── MessagesController.java
    │       ├── HackathonsController.java
    │       ├── EventsController.java
    │       ├── PeopleController.java
    │       └── LeaderboardController.java
    └── resources/
        ├── application.properties
        ├── css/
        │   └── zync.css                            ← Full app stylesheet
        ├── fxml/
        │   ├── login.fxml
        │   ├── main.fxml
        │   ├── feed.fxml
        │   ├── messages.fxml
        │   ├── hackathons.fxml
        │   ├── events.fxml
        │   ├── people.fxml
        │   └── leaderboard.fxml
        └── db/migration/
            └── V1__init_schema.sql                 ← Full database schema
```

---

## Features Implemented

| Feature                    | Status |
|----------------------------|--------|
| Register / Login (JWT)     | ✅     |
| Social Feed (Posts)        | ✅     |
| Like & Comment             | ✅     |
| Real-time Chat (WebSocket) | ✅     |
| Hackathon Partner Finder   | ✅     |
| Events + RSVP              | ✅     |
| People Search              | ✅     |
| Leaderboard                | ✅     |
| Skill Filtering            | ✅     |
| Notifications (model)      | ✅     |

---

## API Endpoints

| Method | Path                          | Description              |
|--------|-------------------------------|--------------------------|
| POST   | /api/auth/register            | Register new user        |
| POST   | /api/auth/login               | Login, returns JWT token |
| GET    | /api/users/me                 | Get own profile          |
| PUT    | /api/users/me                 | Update profile           |
| GET    | /api/users/search?q=...       | Search users             |
| GET    | /api/users/leaderboard        | Top users by reputation  |
| GET    | /api/posts?page=0&size=10     | Paginated feed           |
| POST   | /api/posts                    | Create post              |
| POST   | /api/posts/{id}/like          | Like a post              |
| GET    | /api/posts/{id}/comments      | Get comments             |
| POST   | /api/posts/{id}/comments      | Add comment              |
| GET    | /api/messages/partners        | Chat partners list       |
| GET    | /api/messages/conversation/{id} | Load conversation      |
| POST   | /api/messages                 | Send message             |
| GET    | /api/hackathons               | List open requests       |
| POST   | /api/hackathons               | Post team request        |
| GET    | /api/hackathons/search?skill= | Filter by skill          |
| PUT    | /api/hackathons/{id}/close    | Close your request       |
| GET    | /api/events                   | List events              |
| POST   | /api/events                   | Create event             |
| POST   | /api/events/{id}/rsvp         | RSVP to event            |
| WS     | /ws (STOMP)                   | Real-time chat           |

---

## IntelliJ IDEA Setup (Recommended)

1. Open IntelliJ → `File → Open` → select the `zync` folder
2. Install plugins: **JavaFX**, **Lombok**, **Database Navigator**
3. Go to `File → Project Structure → SDKs` → add JDK 21
4. In `pom.xml`, right-click → `Maven → Reload Project`
5. Run `ZyncApp.java`

---

## Common Issues

**"Cannot connect to database"**
→ Make sure PostgreSQL is running on port 5432 and `zync_db` exists.

**"JavaFX runtime components are missing"**
→ Ensure you're using JDK 21 from Adoptium (it includes JavaFX support via the Maven plugin).

**"Port 8080 already in use"**
→ Change `server.port=8081` in `application.properties` and update `ApiClient.java` BASE URL.

---

## Extend Zync

- **Add clubs**: The `Club` and `ClubMember` tables are already in the schema — just add services and controllers.
- **Add resources sharing**: `Resource` table is in the schema — wire it up similarly to posts.
- **Add notifications UI**: The `Notification` model and table are ready — create `NotificationsController.java`.
- **Multi-college support**: Add a `college_id` column to users and filter all queries by it.

---

*Built with ❤️ in pure Java*
