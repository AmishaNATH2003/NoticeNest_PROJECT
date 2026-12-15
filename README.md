# NoticeNest

A Java console app for keeping track of tasks. Each task has a permanent ID, a priority, an optional deadline and a completion status.

## Windows quick start with Docker Desktop

Start Docker Desktop with Linux containers enabled. From the project folder in CMD, run:

    start-mysql.cmd

The first run downloads Java 21, Connector/J and MySQL 8.4. No local Java or MySQL installation is required. The script builds the app, waits for the database, runs a JDBC smoke test and opens the menu only if the test passes. The test rolls back its changes but can leave gaps in task IDs.

Choose 5 to exit. To stop the database without deleting tasks, run:

    stop-mysql.cmd

Run start-mysql.cmd again to resume. Tasks live in the Docker volume noticenest_tasks. Keep the generated password file at %LOCALAPPDATA%\\NoticeNest\\mysql.env private and retain it for future runs. The database has no published host port. This setup is for a single local user and does not import file-based tasks.

## Run locally

Use JDK 21. From the repository root in PowerShell or Bash:

    javac -encoding UTF-8 -d out src/*.java tests/*.java
    java -cp out main

Choose **1** to add a task, **2** to list tasks, **3** to delete, **4** to complete, **5** to exit, **6** to edit or **7** to search. Use the ID printed beside a task, even when the list is sorted.

- Leave priority blank to default to Medium. Enter dates as YYYY-MM-DD.
- During edits, Enter keeps the current value and a dash clears the deadline.
- Search matches any part of a name, ignoring case. Filter by pending, completed or overdue and sort by ID, priority or due date. Undated tasks sort last by deadline.
- An unfinished task is overdue starting the day after its deadline.

By default, changes are saved in .noticenest/tasks.properties under your home directory. Run one local session at a time. The file is plain text.

## Optional MySQL storage

Create a dedicated database called noticenest and give your application account permission to create the table and read and write rows. Put the MySQL Connector/J jar in a local lib directory. Set NOTICENEST_DB_PASSWORD in your terminal environment or IDE. Keep credentials out of Git.

PowerShell:

    $env:NOTICENEST_DB_URL = "jdbc:mysql://localhost:3306/noticenest"
    $env:NOTICENEST_DB_USER = "noticenest"
    java -cp "out;lib/*" main

Use a colon instead of a semicolon in the classpath on Linux or macOS. The app creates notice_tasks on first use. All sessions using that table share one task list. If the connection fails, the app exits. Unset NOTICENEST_DB_URL to return to file storage. The two stores are independent.

## Tests

    java -ea -cp out TaskTest

This uses a temporary file and tests edits, completion, sorting, search, deadlines and recovery across restarts. For the JDBC test, point the environment variables at a separate MySQL test database and run:

    java -ea -cp "out;lib/*" MySqlTest

The JDBC test creates the table if needed and rolls back its row changes.
