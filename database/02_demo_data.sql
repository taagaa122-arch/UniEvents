USE unievents_db;

INSERT INTO accounts (full_name, email, password_hash, role) VALUES
('Sara Ali', 'sara@gmail.com', '$2y$10$mXIcLW2tPEmGZl7yfzGs6efW.dm21RMf5xB3gjRIldL0iA0jaJPUe', 'STUDENT'),
('Noura Hassan', 'noura@gmail.com', '$2y$10$ksurehQg56xtiYxanwyLBu9ee/l50Uyj/aCNBcss525KKfSbxLZGe', 'STUDENT'),
('Huda Ahmed', 'huda@gmail.com', '$2y$10$8I/U.bWwMCTgVbOoCzTEsuuWDq6GB516oEP/Kwb3zLUCGAzGzIgfG', 'STAFF')
ON DUPLICATE KEY UPDATE email = accounts.email;

INSERT INTO activities (activity_id, title, type, description, activity_date, activity_time, location) VALUES
(1, 'Introduction to Web Development', 'COURSE', 'Practice basic HTML and CSS in a guided computer lab session.', DATE_ADD(CURRENT_DATE, INTERVAL 3 DAY), '10:00:00', 'Computer Lab 2'),
(2, 'University Career Day', 'EVENT', 'Meet local employers and learn about career opportunities for graduates.', DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY), '09:30:00', 'Main Hall'),
(3, 'Presentation Skills Workshop', 'COURSE', 'Learn how to prepare and deliver a clear academic presentation.', DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY), '11:00:00', 'Training Room 1'),
(4, 'Student Research Exhibition', 'EVENT', 'Explore research posters and projects presented by university students.', DATE_ADD(CURRENT_DATE, INTERVAL 10 DAY), '12:00:00', 'University Library'),
(5, 'Introduction to Data Analysis', 'COURSE', 'Work with simple datasets and learn basic spreadsheet analysis.', DATE_ADD(CURRENT_DATE, INTERVAL 12 DAY), '10:30:00', 'Computer Lab 3'),
(6, 'Campus Volunteer Day', 'EVENT', 'Join student teams in campus volunteering activities.', DATE_ADD(CURRENT_DATE, INTERVAL 15 DAY), '08:30:00', 'Student Center'),
(7, 'Library Orientation', 'EVENT', 'A previous activity for testing the upcoming-activities filter.', DATE_SUB(CURRENT_DATE, INTERVAL 5 DAY), '10:00:00', 'University Library')
ON DUPLICATE KEY UPDATE activity_id = activities.activity_id;
