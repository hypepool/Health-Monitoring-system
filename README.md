# Health Monitoring System

A desktop health tracking application built with Java Swing and MySQL. Users can register, log in, and track a range of personal health metrics from a central dashboard.

## Features

- **User accounts** — registration and login with BCrypt-hashed passwords
- **Dashboard** — overview cards for BMI, water intake, mood, calories, and upcoming medicine
- **BMI Calculator** — with feet/inches conversion and history table
- **Calorie Counter** — food log with portion-based calorie calculation and BMI-adjusted daily goals
- **Water Intake Tracker** — quick-add glass/bottle buttons, daily goal and progress bar
- **Mood Log, Stress Level, Sleep Logger** — daily logging with 7-day trend analysis
- **Medicine Reminder** — scheduled medication list
- **Habit Tracker, Food Suggestions, Health Settings** — additional wellness tools

## Tech Stack

- Java 23 (Swing/AWT)
- MySQL 8.0 (JDBC)
- Libraries: `mysql-connector-j`, `jbcrypt`, `jcalendar` (bundled in `lib/`)

## Setup

1. **Database** — start MySQL and run the schema script:
   ```
   mysql -u root -p < schema.sql
   ```
   This creates the `health_monitoring` database, all tables, and seeds the food list.

2. **Credentials** — copy `db.properties.example` to `src/db.properties` and set your MySQL username/password.

3. **Run** — open the folder in VS Code (with the Java Extension Pack) and press F5, or from a terminal:
   ```
   javac -cp "lib/*" -d bin (all .java files under src/)
   cp src/db.properties bin/
   java -cp "bin;lib/*" finalproject2.FinalProject2
   ```
   The project also opens directly in NetBeans (Ant build included).

## Project Structure

```
src/
├── finalproject2/      Entry point
├── Utilities/          UI windows (Dashboard, trackers, forms) + DatabaseConnector
├── Utility/            Data fetchers for dashboard metrics + helpers
└── DBConnection/       Singleton connection wrapper
schema.sql              Full database schema + seed data
lib/                    Required JARs
```
