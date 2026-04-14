# Vaccine Appointment Reservation System

This is a Java application for managing vaccine scheduling. It connects to a database to keep track of patients, caregivers, and vaccine appointments.

## Prerequisites
- **Java Development Kit (JDK):** Make sure Java is installed on your system.
- **VS Code:** Recommended for using the provided `.vscode/launch.json` configurations.

This repository supports connecting to either a local **SQLite** database or a remote **Amazon Aurora (PostgreSQL-compatible)** database.

---

## Running with Local SQLite (Default)

By default, the project is set up to connect to a local SQLite database.

1. **Verify the Driver:** Ensure the SQLite JDBC driver (`sqlite-jdbc-<version>.jar`) is present in the `lib/` directory.
2. **Environment Variable:** Set the `DBPath` environment variable to the absolute path of your SQLite database file.
    - If you are using VS Code, update `.vscode/launch.json` so the `env` config points to your database:
      ```json
      "env": {
          "DBPath": "/absolute/path/to/your/database.db"
      }
      ```
3. **Run the Application:** 
    - You can launch the application directly from VS Code using the **"Scheduler"** launch configuration. Run ConnectionManager.java from src/main/scheduler/db to test the connection.

---

## Running with Remote Amazon Aurora (PostgreSQL)

If you prefer to connect to a remote Amazon Aurora database, follow the steps below to configure the project properly:

### 1. Update the Code
Navigate to `src/main/scheduler/db/ConnectionManager.java`. 
- Comment out the active block of code under `// for SQLite code`.
- Uncomment the block of code labeled "for an alternate connection manager class... to connect to an Amazon Aurora database". 
  
  *(Note: Original Aurora implementation reference can also be found in `src/main/resources/aurora/aurora-connection-manager.txt`)*.

### 2. Add the PostgreSQL Driver
Download the PostgreSQL JDBC driver, as Amazon Aurora uses Postgres compatibility:
- [Download PostgreSQL JDBC Driver](https://jdbc.postgresql.org/download/)
- Place the downloaded `.jar` file (e.g., `postgresql-42.7.3.jar`) into the project's `lib/` directory.

### 3. Set Up Credentials
Replace the `DBPath` environment variable with your specific Aurora credentials. 

If using VS Code, edit `.vscode/launch.json` to include the following configuration:
```json
"env": {
    "Endpoint": "YOUR_AURORA_ENDPOINT",
    "Database": "YOUR_DATABASE_NAME",
    "Username": "YOUR_USERNAME",
    "Password": "YOUR_PASSWORD"
}
```

### 4. Run the Application
Start the application from your IDE. It will now connect securely to your remote Amazon Aurora database!
