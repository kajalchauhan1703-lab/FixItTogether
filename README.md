# FixItTogether: DIY and Repair Community Platform

A full-stack web application where people share DIY and repair tutorials, ask and answer repair questions,
and post about their fixes in a community feed. Built as an MCA college project.

## 1. Features

| Module | What users can do |
|---|---|
| User management | Register, log in, log out, view and edit their profile, upload a profile picture |
| Tutorials | View, search by title, filter by category, create, edit and delete their own tutorials, add a cover image |
| Questions and answers | Ask a question, browse and search questions, answer questions |
| Community | Create posts with an optional photo, like and unlike, comment, delete their own posts |
| Dashboard and statistics | Contribution numbers and points, site totals, featured tutorials, recent posts, popular categories |
| Landing page | Public home page with live numbers, categories and featured tutorials |

## 2. Technology stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript (Fetch API), Bootstrap 5, Bootstrap Icons |
| Backend | Java, Spring Boot, Spring Web (REST), Spring Data JPA, Hibernate, Spring Security |
| Database | MySQL 8 |
| Tools | VS Code, MySQL Workbench, Postman, Maven |

## 3. Architecture

```
Browser (HTML, CSS, Bootstrap, JavaScript)
      |  fetch() sends a request, gets JSON back
      v
Controller   receives the request and returns JSON          (controller package)
      v
Service      business rules: ownership, validation, points  (service package)
      v
Repository   reads and writes the database (Spring Data)    (repository package)
      v
MySQL        fixittogether_db
```

Supporting packages: `entity` (classes that match tables), `dto` (the data sent to and from the browser),
`config` (security and file serving), `exception` (one place that turns errors into JSON).

## 4. Database design

Database: `fixittogether_db` with 8 tables.

| Table | Main columns | Links to |
|---|---|---|
| users | id, full_name, username (unique), email (unique), password_hash, profile_image_path, created_at | |
| categories | id, name (unique), icon, created_at | |
| tutorials | id, title, description, difficulty, materials, steps, cover_image_path, created_at | users, categories |
| questions | id, title, description, created_at | users, categories |
| answers | id, body, created_at | questions, users |
| posts | id, content, image_path, created_at | users |
| likes | id, created_at, UNIQUE (post_id, user_id) | posts, users |
| comments | id, body, created_at | posts, users |

Relationships (one to many):

```
users      --< tutorials, questions, answers, posts, likes, comments
categories --< tutorials, questions
questions  --< answers
posts      --< likes, comments
```

- Every table has a primary key `id` and a `created_at` timestamp.
- Foreign keys connect the tables. Deleting a user, question or post also deletes its dependent rows (`ON DELETE CASCADE`).
- `UNIQUE (post_id, user_id)` on `likes` guarantees one like per user per post.
- Contribution points are calculated from these tables (tutorial 10, answer 5, post 3, question 2, comment 1), so they need no extra table.

## 5. REST API

All APIs read and write the real MySQL database. APIs marked "login" need a logged-in session, otherwise they return 401.

| Method | Address | Purpose | Access |
|---|---|---|---|
| POST | /api/auth/register | Create an account | open |
| POST | /api/auth/login | Log in (creates a session) | open |
| POST | /api/auth/logout | Log out | open |
| GET | /api/users/me | My profile and contribution numbers | login |
| PUT | /api/users/me | Edit my name, username, picture | login |
| GET | /api/categories | List categories | open |
| GET | /api/tutorials?search=&categoryId= | List, search, filter tutorials | login |
| GET | /api/tutorials/{id} | One tutorial | login |
| POST | /api/tutorials | Create a tutorial | login |
| PUT | /api/tutorials/{id} | Edit (owner only, else 403) | login |
| DELETE | /api/tutorials/{id} | Delete (owner only, else 403) | login |
| GET | /api/questions?search=&categoryId= | List questions | login |
| POST | /api/questions | Ask a question | login |
| GET | /api/questions/{id} | One question with its answers | login |
| POST | /api/questions/{id}/answers | Answer a question | login |
| GET | /api/posts | The community feed | login |
| POST | /api/posts | Create a post | login |
| DELETE | /api/posts/{id} | Delete my post | login |
| POST | /api/posts/{id}/like | Like or unlike (toggle) | login |
| POST | /api/posts/{id}/comments | Comment on a post | login |
| GET | /api/dashboard/stats | Dashboard numbers and lists | login |
| POST | /api/uploads | Upload an image, returns its path | login |
| GET | /api/public/home | Landing page data | open |
| GET | /api/health | Check server and database | open |

Errors are always JSON, for example `{"message": "Title is required"}`.
Status codes used: 200 OK, 201 Created, 400 Bad request, 401 Not logged in, 403 Not allowed, 404 Not found, 409 Conflict (duplicate), 413 File too large.

## 6. Security

- Passwords are hashed with BCrypt and never stored or sent as plain text.
- Login uses a server session (Spring Security). The browser keeps a session cookie.
- Every `/api/**` address except register, login, logout, categories, health and the public landing data needs login.
- Ownership is checked on the server: a user cannot edit or delete another user's tutorial or post, even by calling the API directly.
- Input is validated on the server (required fields, length, email format, username pattern).
- Text from users is escaped before it is shown, which stops script injection.
- Uploaded images: only JPG, PNG, WebP; maximum 2 MB; checked by the file's real content; saved with a random name; only server-made paths are accepted.
- CSRF protection is switched off to keep the project simple. A production system should enable it.

## 7. Folder structure

```
FixItTogether/
  backend/
    pom.xml
    uploads/                      (created automatically; holds uploaded images)
    src/main/java/com/fixittogether/
      FixItTogetherApplication.java
      controller/   AuthController, UserController, TutorialController, QuestionController,
                    PostController, DashboardController, CategoryController, UploadController,
                    PublicController, HealthController
      service/      UserService, AuthService, CustomUserDetailsService, TutorialService,
                    QuestionService, PostService, DashboardService, ContributionService,
                    CategoryService, FileStorageService, PublicService
      repository/   one repository per table
      entity/       User, Category, Tutorial, Question, Answer, Post, PostLike, Comment, Difficulty
      dto/          request and response classes
      config/       SecurityConfig, WebConfig
      exception/    ApiException, GlobalExceptionHandler
    src/main/resources/application.properties
  frontend/
    index.html, login.html, register.html, dashboard.html,
    tutorials.html, tutorial-details.html, tutorial-form.html,
    questions.html, question-details.html, community.html, profile.html
    css/style.css
    js/api.js, js/layout.js
  database/fixittogether.sql
  docs/        TESTING.md, VIVA.md, FixItTogether.postman_collection.json
  README.md
```

## 8. How to set up and run

Requirements: JDK 21 or newer, Maven, MySQL 8 with Workbench, internet for the first run (Maven downloads libraries).

1. **Database.** In MySQL Workbench open `database/fixittogether.sql` and run it (lightning icon).
   It creates `fixittogether_db`, the 8 tables and the sample data.
   Warning: running it again deletes and recreates these 8 tables.
2. **Settings.** Open `backend/src/main/resources/application.properties` and set your MySQL password:

   ```
   spring.datasource.password=YOUR_PASSWORD
   spring.servlet.multipart.max-file-size=2MB
   spring.servlet.multipart.max-request-size=3MB
   ```
3. **Start the server.** In a terminal:

   ```
   cd backend
   mvn spring-boot:run
   ```
   Wait for `Started FixItTogetherApplication`. Keep the terminal open.
4. **Open the website:** http://localhost:8080
5. **Stop the server:** click in the terminal and press Ctrl + C.

If port 8080 is busy, an old server is still running. Find it with `netstat -ano | findstr :8080`
and stop it with `taskkill /PID <number> /F`.

## 9. Demo accounts

| Email | Password |
|---|---|
| aarav@example.com | Demo@123 |
| priya@example.com | Demo@123 |
| rohan@example.com | Demo@123 |

You can also register a new account.

## 10. Limitations and future scope

- No password change or "forgot password".
- Questions and answers cannot be edited or deleted after posting.
- No pagination: lists load everything (fine for a demo-size database).
- Deleting a tutorial or post does not delete its image file from the `uploads` folder.
- CSRF protection is off.
- Possible additions: email verification, notifications, tutorial bookmarks, admin moderation.
