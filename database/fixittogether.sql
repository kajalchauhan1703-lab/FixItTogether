-- FixItTogether database: 8 tables and sample data
-- WARNING: running this again deletes and recreates these 8 tables.
CREATE DATABASE IF NOT EXISTS fixittogether_db CHARACTER SET utf8mb4;
USE fixittogether_db;

-- Child tables are dropped first because they point to other tables
DROP TABLE IF EXISTS comments, likes, posts, answers, questions, tutorials, categories, users;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    profile_image_path VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE,
    icon VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tutorials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    difficulty ENUM('BEGINNER','INTERMEDIATE') NOT NULL,
    materials TEXT NOT NULL,
    steps TEXT NOT NULL,
    cover_image_path VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    image_path VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE (post_id, user_id)
);

CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- SAMPLE DATA. Every demo user has the password Demo@123 (stored encrypted)
INSERT INTO users (full_name, username, email, password_hash) VALUES
('Aarav Sharma', 'aarav', 'aarav@example.com', '$2a$10$jTjHw9jfIA3Bs4fGkXylqu1.RSgD7X.soWWXtkcUrKLX4/G50YqYy'),
('Priya Nair', 'priya', 'priya@example.com', '$2a$10$jTjHw9jfIA3Bs4fGkXylqu1.RSgD7X.soWWXtkcUrKLX4/G50YqYy'),
('Rohan Das', 'rohan', 'rohan@example.com', '$2a$10$jTjHw9jfIA3Bs4fGkXylqu1.RSgD7X.soWWXtkcUrKLX4/G50YqYy');

INSERT INTO categories (name, icon) VALUES
('Plumbing', 'droplet'),
('Electrical', 'lightning'),
('Furniture', 'tools'),
('Appliances', 'plug'),
('Painting', 'brush'),
('Bicycle', 'bicycle');

INSERT INTO tutorials (user_id, category_id, title, description, difficulty, materials, steps) VALUES
(1, 1, 'Fix a Dripping Tap', 'Stop a leaking tap by replacing its worn washer.', 'BEGINNER', 'Adjustable spanner
Screwdriver
New washer', '1. Close the water supply valve.
2. Open the tap to drain it.
3. Unscrew the tap head.
4. Replace the old washer.
5. Reassemble and turn the water on.'),
(1, 1, 'Unclog a Kitchen Sink', 'Clear a slow or blocked sink without chemicals.', 'BEGINNER', 'Plunger
Bucket
Gloves
Baking soda
Vinegar', '1. Remove standing water.
2. Pour in baking soda, then vinegar.
3. Wait 20 minutes.
4. Flush with hot water.
5. Use the plunger if still blocked.'),
(2, 2, 'Wire a Three Pin Plug', 'Safely connect the wires of a plug.', 'INTERMEDIATE', 'Screwdriver
Wire stripper
New plug', '1. Unplug the appliance and never work on a live wire.
2. Open the plug cover.
3. Strip a little insulation from each wire.
4. Connect live, neutral and earth to the marked terminals.
5. Tighten the cord grip and close the cover.'),
(2, 3, 'Tighten a Wobbly Chair', 'Make a shaky wooden chair firm again.', 'BEGINNER', 'Wood glue
Clamp or rope
Cloth
Screwdriver', '1. Find the loose joint.
2. Clean off old glue.
3. Apply fresh wood glue.
4. Clamp the joint.
5. Leave it to dry for 24 hours.'),
(3, 5, 'Repair a Hole in a Wall', 'Patch small nail holes and cracks before painting.', 'BEGINNER', 'Wall putty
Putty knife
Sandpaper
Paint', '1. Remove loose material.
2. Fill the hole with putty.
3. Let it dry.
4. Sand it smooth.
5. Paint over the patch.'),
(3, 6, 'Fix a Punctured Bicycle Tube', 'Patch a flat tyre at home.', 'BEGINNER', 'Tyre levers
Patch kit
Pump', '1. Remove the wheel.
2. Take the tube out using tyre levers.
3. Find the hole using water.
4. Dry, roughen and patch it.
5. Refit the tube and pump it up.'),
(1, 4, 'Clean a Washing Machine Filter', 'Improve draining by cleaning the filter.', 'BEGINNER', 'Towel
Shallow tray
Old toothbrush', '1. Switch off and unplug the machine.
2. Open the filter flap.
3. Drain the water into the tray.
4. Remove and brush the filter.
5. Refit it firmly.'),
(2, 6, 'Adjust Bicycle Brakes', 'Restore strong braking on rim brakes.', 'INTERMEDIATE', 'Allen keys
Spanner', '1. Check the brake pads for wear.
2. Align the pads with the rim.
3. Loosen the cable bolt.
4. Pull the cable slightly tighter.
5. Tighten and test before riding.');

INSERT INTO questions (user_id, category_id, title, description) VALUES
(2, 4, 'Why is my fridge not cooling?', 'The light works but the food is getting warm. What should I check first?'),
(3, 2, 'Fan is running very slowly', 'My ceiling fan has become slow over the past week. What could be the reason?'),
(1, 3, 'How do I remove a rusted screw?', 'The screw head is rusted and the screwdriver keeps slipping.');

INSERT INTO answers (question_id, user_id, body) VALUES
(1, 1, 'Check that the door seal closes properly and clean the dust from the coils at the back.'),
(2, 2, 'A weak capacitor is a common cause. Switch off the mains and ask an electrician if you are unsure.'),
(3, 3, 'Put a wide rubber band between the screwdriver and the screw for better grip.');

INSERT INTO posts (user_id, content) VALUES
(1, 'Fixed my leaking bathroom tap today. It only needed a new washer!'),
(2, 'Gave an old wooden stool a second life with sandpaper and paint.'),
(3, 'First time patching a bicycle tube myself. Very satisfying.');

INSERT INTO likes (post_id, user_id) VALUES
(1, 2),
(1, 3),
(2, 1),
(3, 1);

INSERT INTO comments (post_id, user_id, body) VALUES
(1, 2, 'Great work! This saves a lot of water.'),
(2, 3, 'Which paint did you use?'),
(3, 2, 'Well done!');
