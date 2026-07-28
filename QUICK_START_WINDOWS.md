# CampusHire Quick Start on Windows

## First-time setup

1. Extract the ZIP.
2. Open MySQL Workbench.
3. Run `database/campushire.sql`.
4. Open `backend/src/main/resources/application.properties`.
5. Change `DB_PASSWORD:root` to your MySQL root password.

Example:

```properties
spring.datasource.password=${DB_PASSWORD:YourPassword}
```

## Run the project

1. Double-click `start-backend.bat`.
2. Wait until the backend shows `Started CampusHireApplication`.
3. Double-click `start-frontend.bat`.
4. Open `http://localhost:5173`.

## Demo login

```text
Student
student@campushire.com
Student@123

Company
hr@techwave.com
Company@123

Admin
admin@campushire.com
Admin@123
```

## Common errors

### Access denied for MySQL user root

Correct the password inside:

```text
backend/src/main/resources/application.properties
```

### `mvn` is not recognized

Install Apache Maven and add its `bin` folder to the Windows PATH.

### Port 8080 already in use

Change this line:

```properties
server.port=${PORT:8080}
```

For example:

```properties
server.port=${PORT:8081}
```

Then change the frontend API URL to:

```text
VITE_API_URL=http://localhost:8081/api
```
