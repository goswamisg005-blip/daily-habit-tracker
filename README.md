# Daily Habit & Consistency Tracker

A simple, terminal-based habit tracker built with Java and MySQL. I made this to practice core JDBC concepts while building something actually useful for keeping track of daily coding, study, and health routines without bloated UIs.

## What It Does
- **Manage Habits:** Add new habits under categories like `Coding`, `Health`, or `Study`, view all active habits, or delete old ones.
- **Daily Check-Ins & Backfilling:** Mark today's habit as done, or log a missed day from earlier in the week with a quick note.
- **Streak & Consistency Tracking:** Automatically calculates your current consecutive-day streak and your completion percentage over the last 30 days.
- **Safe Database Storage:** Uses MySQL with foreign keys and composite primary keys so you can't accidentally log the same habit twice on the same day.

## Built With
- **Java** (JDK 17+)
- **MySQL** (8.0+)
- **JDBC** (`mysql-connector-j-9.6.0.jar`)

## Folder Layout
```text
daily-habit-tracker/
├── lib/
│   └── mysql-connector-j-9.6.0.jar
├── src/
│   ├── config/DatabaseConfig.java      # Reads DB credentials from db.properties
│   ├── model/HabitItem.java            # Holds habit details, streak, and 30d rate
│   ├── repository/HabitRepository.java # All SQL queries & streak logic
│   └── App.java                        # CLI menu and user input loop
├── .gitignore
├── db.properties.example
├── schema.sql
└── README.md
```

## How to Run Locally

1. **Set up the database**
   Open MySQL Workbench (or your MySQL terminal) and run the queries inside `schema.sql`. This creates the `daily_habit_db` database along with the `user_habits` and `daily_checkins` tables.

2. **Add your database credentials**
   Make a copy of `db.properties.example`, rename it to `db.properties`, and put in your local MySQL password:
   ```properties
   db.url=jdbc:mysql://localhost:3306/daily_habit_db
   db.username=root
   db.password=your_password_here
   ```

3. **Compile and start the app**
   Run these two commands from the main project folder:
   ```bash
   javac -cp "lib/mysql-connector-j-9.6.0.jar" -d bin src/config/*.java src/model/*.java src/repository/*.java src/App.java
   java -cp "bin;lib/mysql-connector-j-9.6.0.jar" App
   ```