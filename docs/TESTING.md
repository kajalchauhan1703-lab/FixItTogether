# FixItTogether: Testing Guide

Fill the **Result** column (Pass or Fail) while you test. Start the server first and use a browser at http://localhost:8080.

## A. Manual test cases

| ID | Module | Steps | Expected result | Result |
|---|---|---|---|---|
| T01 | Landing | Open http://localhost:8080 while logged out | Landing page shows real numbers, 6 categories, featured tutorials | |
| T02 | Register | Fill all 5 fields correctly, click Register | Login page opens with "Account created" | |
| T03 | Register | Use a password and confirm password that differ | Red message "Passwords do not match" | |
| T04 | Register | Register with an email that already exists | Red message "This email is already registered" | |
| T05 | Register | Register with a username that exists | Red message "This username is already taken" | |
| T06 | Register | Leave a field empty | Red message about the missing field | |
| T07 | Database | Run `SELECT email, password_hash FROM users;` | Passwords appear as `$2a$10$...` (BCrypt), not plain text | |
| T08 | Login | Log in with correct email and password | Dashboard opens, shows "Welcome back, name" | |
| T09 | Login | Log in with a wrong password | Red message "Invalid email or password" | |
| T10 | Session | Log out, then open /dashboard.html | Login page opens | |
| T11 | Dashboard | Open Home | 4 contribution cards, site totals, featured tutorials, recent posts, popular categories | |
| T12 | Dashboard | Type `tap` in the search box, press Search | Tutorials page shows only "Fix a Dripping Tap" | |
| T13 | Tutorials | Open Tutorials | All tutorials appear as cards | |
| T14 | Tutorials | Search `bicycle` | Only bicycle tutorials remain | |
| T15 | Tutorials | Choose category Plumbing | Only plumbing tutorials remain | |
| T16 | Tutorials | Open any tutorial | Materials and numbered steps show | |
| T17 | Tutorials | Create a tutorial with a cover image | Saved; image shows on the card and detail page | |
| T18 | Tutorials | Create a tutorial with an empty title | Red message "Title is required" | |
| T19 | Tutorials | Edit your own tutorial and save | Changes appear | |
| T20 | Tutorials | Open a tutorial written by someone else | No Edit or Delete buttons | |
| T21 | Tutorials | Delete your own tutorial | Removed from the list | |
| T22 | Questions | Ask a question | Question page opens with 0 answers | |
| T23 | Questions | Post an answer | Answer appears with your name; list shows the new count | |
| T24 | Questions | Post an empty answer | Red message "Please write your answer" | |
| T25 | Community | Create a post with a photo | Post appears at the top with the photo | |
| T26 | Community | Click the heart twice | Like count goes up, then back down | |
| T27 | Community | Add a comment | Comment appears; comment count goes up | |
| T28 | Community | Delete your own post | Post disappears; demo users' posts have no Delete button | |
| T29 | Community | Reload the page (F5) | Posts, likes and comments are still there | |
| T30 | Profile | Open My Profile | Name, username, email, tutorial count, post count, points | |
| T31 | Profile | Change full name and save | "Profile updated"; name changes | |
| T32 | Profile | Change username to an existing one (for example `aarav`) | Red message "This username is already taken" | |
| T33 | Profile | Upload a profile picture and save | Picture replaces the initials, also in the community feed | |
| T34 | Upload | Upload a PDF or text file as a photo | Red message "Only JPG, PNG or WebP images are allowed" | |
| T35 | Upload | Upload an image larger than 2 MB | Red message "Image is too large (maximum 2 MB)" | |
| T36 | Points | Create a tutorial, then open Home | Tutorials shared +1, contribution points +10 | |
| T37 | Mobile | Make the browser window narrow (phone width) | Layout stacks; sidebar moves to the top; nothing is cut off | |

## B. Testing the APIs with Postman

1. Start the server.
2. In Postman choose **Import** and select `docs/FixItTogether.postman_collection.json`.
3. Open the collection and click **Run**. Keep the order and run all requests.
4. Postman keeps the session cookie between requests, so after the Login request the other requests work as a logged-in user.
5. Every request has tests. A green tick means the status code and the data were as expected.

The collection checks: register, duplicate register (409), wrong password (401), login, profile, categories,
tutorial create, search, read, update, validation error (400), editing someone else's tutorial (403), delete, read after delete (404),
question and answer, post, like, unlike, comment, delete post, dashboard, logout, and "not logged in" (401).

Image upload is not in the collection because it needs a file. Test it from the website (T17, T25, T33, T34, T35).

## C. Checking the database

In MySQL Workbench:

```sql
USE fixittogether_db;
SELECT COUNT(*) FROM users;
SELECT id, user_id, title FROM tutorials;
SELECT * FROM answers;
SELECT * FROM likes;
SELECT * FROM comments;
```

## D. Common problems

| Problem | Fix |
|---|---|
| Page shows "Something went wrong on the server" | An old server is still running. Stop it, then start again |
| `Port 8080 was already in use` | `netstat -ano | findstr :8080`, then `taskkill /PID <number> /F` |
| `Access denied for user 'root'` | Wrong password in application.properties |
| `Unknown database` | Run database/fixittogether.sql in Workbench |
| `Communications link failure` | MySQL is not running; start the MySQL service (services.msc) |
| Upload fails for pictures over 1 MB | Add the two `spring.servlet.multipart...` lines to application.properties |
| Page looks old after an update | Press Ctrl + F5 |
