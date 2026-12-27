# ProTask Planner

A desktop task manager built with **Java Swing** and **MySQL (JDBC)**. Tasks are saved to a database, so they are still there after you close the app.

## Features
- Add tasks with a name, priority (1-5) and due date
- Mark tasks as completed
- Sort tasks by priority or by due date
- Delete a single task or clear the whole list
- Input validation with error dialogs
- Tasks persist in MySQL and load automatically on startup

## Tech Stack
- Java (Swing for the GUI)
- JDBC with the MySQL Connector/J driver
- MySQL 8

## How to Run

**Prerequisites:** JDK 17 or later, MySQL Server, and the [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) `.jar` file.

1. Create the database in MySQL:
   ```sql
   CREATE DATABASE taskplanner;
   ```
   The `tasks` table is created automatically on first run.

2. Put `TaskPlannerSwing.java` and the Connector/J `.jar` in the same folder.

3. Set your database password as an environment variable (nothing is hardcoded in the code).
   - Windows PowerShell:
     ```
     $env:DB_PASSWORD='your_password'
     ```
   - Optional: set `DB_USER` if you don't use `root`.

4. Compile and run (on Linux or Mac, use `:` instead of `;`):
   ```
   javac -cp ".;*" TaskPlannerSwing.java
   java -cp ".;*" TaskPlannerSwing
   ```

## Project Structure
- `TaskPlannerSwing.java` - GUI, task model (`Task1`) and database operations

## Possible Improvements
- Date picker and stricter date validation
- Edit existing tasks
- Move the database settings into a config file
