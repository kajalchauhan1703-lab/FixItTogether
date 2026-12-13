# FixItTogether: Viva Questions and Answers

## A. 5-minute demo plan

1. **Landing page** (logged out): numbers, categories and featured tutorials come from the database.
2. **Register** a new user, then open MySQL Workbench and show the BCrypt hash in `users`.
3. **Login**, show the dashboard: your contribution, totals, featured tutorials, popular categories.
4. **Tutorials:** search, filter by category, open one, create one with a cover image, edit it, delete it.
5. **Questions:** ask a question, then answer a question from another user.
6. **Community:** post with a photo, like, unlike, comment.
7. **Profile:** change your name, upload a picture, show points going up.
8. **Security:** log out, open /dashboard.html and show you are sent back to login.
9. **Postman:** run the collection and show the green ticks.

## B. General and architecture

**1. What is FixItTogether?**
A community platform where users share repair tutorials, ask and answer questions, and post about their fixes.

**2. Which technologies did you use?**
HTML, CSS, JavaScript and Bootstrap 5 for the frontend; Java with Spring Boot, Spring Data JPA, Hibernate and Spring Security for the backend; MySQL for the database; Maven for building.

**3. Explain the architecture.**
Layered: the browser calls a Controller, which calls a Service (business rules), which calls a Repository (database access), which talks to MySQL.

**4. Why layers?**
Each class has one job, so the code is easy to read, test and change.

**5. What is an API? What is REST?**
An API is the way the frontend asks the backend for something. REST uses web addresses plus actions: GET reads, POST creates, PUT updates, DELETE removes. Data travels as JSON.

**6. What is Spring Boot?**
A Java framework that gives a ready web server and database connection, so we write only our own features.

**7. What is Maven and pom.xml?**
Maven downloads the libraries. `pom.xml` lists them (the dependencies).

**8. What is JSON?**
A text format for data, for example `{"status":"UP"}`.

**9. How does the frontend talk to the backend?**
With the JavaScript Fetch API, for example `fetch("/api/tutorials")`.

## C. Spring, JPA and database

**10. What is an Entity?**
A Java class that matches a table, such as `Tutorial.java` for the `tutorials` table.

**11. What is a Repository?**
An interface that gives ready methods like `save`, `findById`, `findAll`, `delete` with no SQL. Spring writes the code.

**12. What is a DTO and why use it?**
A small class holding only the data sent to or from the browser. It keeps secrets such as the password hash out of responses and lets the API differ from the table.

**13. What is JPA and Hibernate?**
JPA is the standard for mapping Java objects to tables; Hibernate is the library that does it.

**14. Primary key and foreign key?**
A primary key (`id`) identifies a row. A foreign key (such as `user_id`) points to a row in another table.

**15. Explain the relationships.**
One user has many tutorials, questions, answers, posts, likes and comments. One category has many tutorials and questions. One question has many answers. One post has many likes and comments.

**16. How do you stop a user liking a post twice?**
The `likes` table has `UNIQUE (post_id, user_id)`, and the like button toggles: a second click removes the like.

**17. What does ON DELETE CASCADE do?**
When a post is deleted, its likes and comments are deleted automatically by the database.

**18. How are search and filter done without writing SQL?**
Spring Data reads the method name: `findByTitleContainingIgnoreCase...` becomes `WHERE title LIKE '%text%'`.

**19. Why `@Transactional` in services?**
The user and category of a tutorial are loaded lazily. The transaction keeps the database connection open while the service reads them.

**20. How is the dashboard calculated?**
With database queries such as `count()` and `findTop3ByOrderByCreatedAtDesc`. Nothing is hard-coded.

**21. How are contribution points calculated?**
From counts: tutorial 10, answer 5, post 3, question 2, comment 1. They are calculated each time, so no extra table is needed.

## D. Security

**22. How are passwords protected?**
With BCrypt hashing. It is one-way and adds a random salt, so the same password gives different hashes.

**23. How does login work?**
Spring Security compares the entered password with the stored BCrypt hash. If it matches, the server creates a session and the browser keeps the session cookie.

**24. Why sessions and not JWT?**
Sessions are simpler and safe enough for a single website. JWT is useful for separate apps or mobile clients.

**25. How do you stop a user from editing someone else's tutorial?**
The service compares the tutorial's owner with the logged-in user and returns 403 if they differ. This works even if the API is called directly from Postman.

**26. How do you protect pages?**
Spring Security requires login for every `/api/**` address except a few public ones. Without login the API returns 401 and the page redirects to the login page.

**27. How is user input protected?**
Validation annotations (`@NotBlank`, `@Size`, `@Email`, `@Pattern`) on the DTOs, and `esc()` in JavaScript escapes text before showing it, which stops script injection.

**28. What is not secure enough in this project?**
CSRF protection is switched off for simplicity, and the database password is written in `application.properties`. A real system should enable CSRF and keep secrets in environment variables.

## E. Images

**29. How are images stored?**
The file is saved in the `uploads` folder and only its path (`/uploads/xxxx.png`) is stored in MySQL.

**30. How do you make uploads safe?**
Only JPG, PNG and WebP; 2 MB maximum; the type is checked from the file's first bytes, not its name; a random file name is used; and the server accepts only paths that match its own pattern.

## F. Errors and design choices

**31. How are errors handled?**
`GlobalExceptionHandler` turns every error into JSON `{"message": "..."}` with the right status code.

**32. Which HTTP status codes did you use?**
200 OK, 201 Created, 400 Bad request, 401 Not logged in, 403 Not allowed, 404 Not found, 409 Duplicate, 413 File too large.

**33. Why `spring.jpa.hibernate.ddl-auto=none`?**
The tables are created by our SQL script, so Hibernate must not change them.

**34. Why did you keep the sidebar in one JavaScript file?**
`layout.js` builds the sidebar and checks login for every page, so a menu change is made in one place.

**35. What would you add next?**
Password change, edit and delete for questions and answers, pagination, email verification, notifications and admin moderation.
