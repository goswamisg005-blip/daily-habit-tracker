CREATE DATABASE IF NOT EXISTS daily_habit_db;
USE daily_habit_db;

CREATE TABLE user_habits (
    habit_id INT AUTO_INCREMENT PRIMARY KEY,
    habit_title VARCHAR(120) NOT NULL UNIQUE,
    category VARCHAR(50) DEFAULT 'General',
    start_date DATE NOT NULL DEFAULT (CURRENT_DATE)
);

CREATE TABLE daily_checkins (
    habit_id INT NOT NULL,
    checkin_date DATE NOT NULL,
    remarks VARCHAR(200),
    PRIMARY KEY (habit_id, checkin_date),
    CONSTRAINT fk_habit_checkin 
        FOREIGN KEY (habit_id) REFERENCES user_habits(habit_id) 
        ON DELETE CASCADE
);