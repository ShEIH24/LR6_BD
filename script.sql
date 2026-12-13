CREATE DATABASE university CHARACTER SET utf8mb4;
USE university;

CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50),
    age INT,
    group_name VARCHAR(10)
);
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100),
    credits INT
);
CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    course_id INT,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
);

INSERT INTO students (name, age, group_name) VALUES
    ('Иван Петров', 19, 'ИС-21'),
    ('Мария Иванова', 20, 'ИС-21'),
    ('Алексей Смирнов', 21, 'ПИ-11'),
    ('Ирина Соколова', 19, 'ПИ-11'),
    ('Иван Кузнецов', 22, 'ИС-22');

INSERT INTO courses (title, credits) VALUES
    ('Математика', 5),
    ('Программирование', 6),
    ('Физика', 4);

INSERT INTO enrollments (student_id, course_id) VALUES
    (1, 1), (1, 2),
    (2, 1),
    (3, 2), (3, 3),
    (4, 1), (4, 3),
    (5, 2);