# IT Service Desk Management System

A Java 21 web application for managing IT support tickets. The project demonstrates a small full-stack workflow with a Java HTTP API, SQLite persistence, a browser-based dashboard, and automated tests.

## Features

- Create, view, update, and delete support tickets (CRUD).
- Assign tickets to technicians.
- Track ticket status: Open, In Progress, Resolved, and Closed.
- Track priority: Low, Medium, High, and Critical.
- Filter tickets by status and priority.
- Search tickets by ID or title.
- Dashboard statistics for total, open, in-progress, and resolved/closed tickets.
- SQLite persistence so ticket records remain after restarting the server.
- Atomic ticket updates: status, priority, and technician are saved in one transaction.
- Server-side validation and prepared SQL statements.
- JUnit 5 automated tests.

## Technology stack

| Layer | Technology |
|---|---|
| Backend | Java 21 |
| HTTP server | Java built-in `HttpServer` |
| Build and dependencies | Maven |
| Database | SQLite |
| Database access | JDBC |
| JSON | Gson |
| Frontend | HTML, CSS, JavaScript |
| Testing | JUnit 5 |

## Application structure

```text
it-service-desk/
├── src/
│   ├── main/
│   │   ├── java/com/itservicedesk/
│   │   │   ├── DatabaseConnection.java
│   │   │   ├── Main.java
│   │   │   ├── Ticket.java
│   │   │   ├── TicketManager.java
│   │   │   └── WebServer.java
│   │   └── resources/static/
│   │       ├── index.html
│   │       ├── script.js
│   │       └── style.css
│   └── test/
│       └── java/com/itservicedesk/
│           └── TicketManagerTest.java
├── .gitignore
├── pom.xml
└── README.md
```

### Architecture

- **WebServer** handles HTTP routes, request parsing, response codes, and serving the frontend.
- **TicketManager** contains ticket business rules and input validation.
- **DatabaseConnection** manages SQLite persistence and transactions.
- **Ticket** represents a support ticket.
- **Frontend** communicates with the backend through the `/api/tickets` REST-style endpoints.

## Requirements

- Java Development Kit (JDK) 21
- Apache Maven 3.9 or newer
- A modern web browser

Check your installations:

```bash
java -version
mvn -version
```

## Run locally

1. Clone the repository:

   ```bash
   git clone https://github.com/YOUR-USERNAME/it-service-desk.git
   cd it-service-desk
   ```

2. Run the automated tests:

   ```bash
   mvn clean test
   ```

3. Start the application:

   ```bash
   mvn clean compile exec:java
   ```

4. Open the dashboard:

   [http://localhost:8080](http://localhost:8080)

The SQLite database file (`service_desk.db`) is created automatically in the project working directory when the application starts. It is intentionally excluded from Git so each user has their own local data.

## Run tests

```bash
mvn clean test
```

The tests use a temporary SQLite database and do not modify the local application database.

## API overview

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check whether the API is running |
| GET | `/api/tickets` | Retrieve all tickets |
| POST | `/api/tickets` | Create a ticket |
| PUT | `/api/tickets/{id}` | Update status, priority, and technician |
| DELETE | `/api/tickets/{id}` | Delete a ticket |

### Example: create a ticket

```http
POST /api/tickets
Content-Type: application/json
```

```json
{
  "title": "Unable to connect to VPN",
  "description": "VPN disconnects immediately after login.",
  "priority": "High",
  "category": "Network",
  "assignedTechnician": "Unassigned"
}
```

A successful request returns HTTP `201 Created` and the created ticket, including its database-generated ID.

### Example: update a ticket

```http
PUT /api/tickets/1
Content-Type: application/json
```

```json
{
  "status": "In Progress",
  "priority": "Critical",
  "assignedTechnician": "Alex Johnson"
}
```

## Design and implementation notes

- SQL statements use JDBC `PreparedStatement` parameters.
- SQLite generates ticket IDs, avoiding collisions from calculating IDs in application code.
- Updating a ticket's editable fields is performed as a single database transaction.
- The API validates required fields, status values, priority values, JSON content type, and request body size.
- The frontend escapes ticket text before inserting it into the table.

## Current scope and limitations

This is a learning and portfolio project demonstrating application development, CRUD workflows, database access, validation, and automated testing. It is designed for local demonstration and is not a production-ready service desk platform.

It currently does not include user authentication, role-based authorization, audit history, email notifications, or production deployment configuration. Do not expose the local server directly to the public internet.

## Future enhancements

- User authentication and role-based access.
- Ticket comments and activity history.
- SLA tracking and due dates.
- Technician workload reporting.
- Pagination and more advanced search.
- Deployment and CI automation.

## Author

Created as a software development portfolio project to demonstrate Java application development, REST-style APIs, SQL/JDBC, frontend integration, and automated testing.
