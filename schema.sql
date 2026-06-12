-- Health Monitoring System database schema
CREATE DATABASE IF NOT EXISTS health_monitoring;
USE health_monitoring;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age VARCHAR(10) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mobile VARCHAR(20) NOT NULL,
    blood_group VARCHAR(10) NOT NULL,
    medical_history TEXT,
    password VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bmi_records (
    record_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL,
    weight_kg DOUBLE NOT NULL,
    height_m DOUBLE NOT NULL,
    bmi_value DOUBLE NOT NULL,
    bmi_category VARCHAR(30) NOT NULL,
    measurement_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_bmi_email (email)
);

CREATE TABLE IF NOT EXISTS water_intake (
    intake_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL,
    amount_ml INT NOT NULL,
    water_goal INT DEFAULT 2000,
    intake_date DATE NOT NULL,
    intake_time TIME NOT NULL,
    INDEX idx_water_email (email)
);

CREATE TABLE IF NOT EXISTS mood_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    mood VARCHAR(20) NOT NULL,
    date DATETIME NOT NULL,
    INDEX idx_mood_user (user_id)
);

CREATE TABLE IF NOT EXISTS stress_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    stress_level VARCHAR(20) NOT NULL,
    cause TEXT,
    date DATETIME NOT NULL,
    INDEX idx_stress_user (user_id)
);

CREATE TABLE IF NOT EXISTS sleep_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    sleep_hours DOUBLE NOT NULL,
    sleep_quality VARCHAR(20) NOT NULL,
    date DATETIME NOT NULL,
    INDEX idx_sleep_user (user_id)
);

CREATE TABLE IF NOT EXISTS medicine_reminders (
    reminder_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    user_email VARCHAR(150),
    medicine_name VARCHAR(100) NOT NULL,
    dosage VARCHAR(50) NOT NULL,
    time VARCHAR(5) NOT NULL,
    INDEX idx_med_user (user_id)
);

CREATE TABLE IF NOT EXISTS user_preferences (
    pref_id INT AUTO_INCREMENT PRIMARY KEY,
    user_email VARCHAR(150) NOT NULL UNIQUE,
    calorie_goal INT DEFAULT 2000,
    water_goal INT DEFAULT 2000
);

CREATE TABLE IF NOT EXISTS foods (
    food_id INT AUTO_INCREMENT PRIMARY KEY,
    food_name VARCHAR(100) NOT NULL UNIQUE,
    calories_per_100g DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS user_calories (
    entry_id INT AUTO_INCREMENT PRIMARY KEY,
    user_email VARCHAR(150) NOT NULL,
    food_id INT NOT NULL,
    entry_date DATE NOT NULL,
    entry_time TIME NOT NULL,
    portion_grams INT NOT NULL,
    total_calories DOUBLE NOT NULL,
    INDEX idx_cal_email (user_email)
);

CREATE TABLE IF NOT EXISTS habits (
    habit_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    completed_date DATE
);

CREATE TABLE IF NOT EXISTS health_settings (
    setting_id INT AUTO_INCREMENT PRIMARY KEY,
    user_email VARCHAR(150) NOT NULL UNIQUE,
    hydration_reminder BOOLEAN DEFAULT FALSE,
    exercise_reminder BOOLEAN DEFAULT FALSE,
    posture_reminder BOOLEAN DEFAULT FALSE,
    sleep_goal INT DEFAULT 8,
    water_goal INT DEFAULT 2000,
    emergency_contact VARCHAR(50)
);

-- Seed foods so the Calorie Counter dropdown is not empty
INSERT IGNORE INTO foods (food_name, calories_per_100g) VALUES
('Rice (cooked)', 130), ('Chicken Breast', 165), ('Egg', 155),
('Bread (white)', 265), ('Milk', 61), ('Banana', 89),
('Apple', 52), ('Potato (boiled)', 87), ('Lentils (cooked)', 116),
('Beef', 250), ('Fish (salmon)', 208), ('Yogurt', 59),
('Oats', 389), ('Almonds', 579), ('Orange', 47),
('Tomato', 18), ('Cucumber', 16), ('Carrot', 41),
('Pasta (cooked)', 131), ('Cheese (cheddar)', 403);
