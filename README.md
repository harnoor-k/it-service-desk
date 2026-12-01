# IT Service Desk Management System

A Java-based web application for managing IT support tickets. I built this project to practise software development and demonstrate how a service desk application can handle ticket creation, assignment, status tracking, database storage, and updates.

## Application Preview

![IT Service Desk Dashboard](images/dashboard.png)


The application has a Java backend, SQLite database, and a browser-based dashboard.

**GitHub Repository:** https://github.com/harnoor-k/it-service-desk

## Features

- Create, view, update, and delete support tickets.
- Assign tickets to technicians.
- Track ticket status: Open, In Progress, Resolved, and Closed.
- Set ticket priority: Low, Medium, High, and Critical.
- Filter tickets by status and priority.
- Search tickets by ID or title.
- View dashboard statistics for ticket activity.
- Store ticket records in SQLite so they persist after restarting the application.
- Validate incoming requests on the server.
- Update ticket information using database transactions.
- Run automated tests with JUnit 5.

## Technologies Used

| Area | Technology |
|---|---|
| Backend | Java 21 |
| HTTP Server | Java built-in HttpServer |
| Frontend | HTML, CSS, JavaScript |
| Database | SQLite |
| Database Connectivity | JDBC |
| JSON Processing | Gson |
| Build Tool | Maven |
| Testing | JUnit 5 |

## Project Structure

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

## Application Architecture

The application is organized into a few main components:

- **WebServer:** Handles HTTP requests, API endpoints, responses, and serving the frontend.
- **TicketManager:** Handles ticket operations and business logic.
- **DatabaseConnection:** Manages SQLite database access and transactions.
- **Ticket:** Represents an individual support ticket.
- **Frontend:** Provides the dashboard and communicates with the backend through API requests.

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java JDK 21
- Apache Maven
- Git
- A modern web browser

Verify Java and Maven are installed:

```bash
java -version
mvn -version
```

### 1. Clone the repository

```bash
git clone https://github.com/harnoor-k/it-service-desk.git
```

Move into the project directory:

```bash
cd it-service-desk
```

### 2. Run the tests

```bash
mvn clean test
```

### 3. Start the application

```bash
mvn clean compile exec:java "-Dexec.mainClass=com.itservicedesk.WebServer"
```

### 4. Open the dashboard

Once the server has started, open:

http://localhost:8080

The application creates its SQLite database file (`service_desk.db`) in the project working directory. The database is excluded from Git so that local ticket data is not published with the source code.

## API Endpoints

The backend provides the following endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check API availability |
| GET | `/api/tickets` | Retrieve all tickets |
| POST | `/api/tickets` | Create a ticket |
| PUT | `/api/tickets/{id}` | Update ticket details |
| DELETE | `/api/tickets/{id}` | Delete a ticket |

### Example: Create a Ticket

**Request**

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

### Example: Update a Ticket

**Request**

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

## Implementation Details

Some of the areas I focused on while building the application:

- Using JDBC prepared statements to interact with the SQLite database.
- Allowing SQLite to generate ticket IDs.
- Using database transactions when updating ticket information.
- Validating incoming API requests and ticket fields.
- Handling HTTP responses and errors.
- Connecting the Java backend to a frontend built with HTML, CSS, and JavaScript.
- Writing automated tests using JUnit 5.

## Current Limitations

This project is intended for learning and portfolio demonstration. It is not designed to be deployed as a production service desk platform.

Some features that are not currently implemented include:

- User authentication and role-based access.
- Ticket comments and activity history.
- Service-level agreement (SLA) tracking.
- Email notifications.
- Production deployment configuration.

The application is intended to run locally and should not be exposed directly to the public internet.

## Future Improvements

Some features I would like to explore in future versions:

- User login and role-based permissions.
- Ticket comments and audit history.
- SLA deadlines and tracking.
- Technician workload reporting.
- More advanced search and filtering.
- Automated deployment and continuous integration.

## About This Project

I created this project as part of my software development portfolio to build on my background in software engineering and IT technical support.

Working on it gave me practical experience connecting a Java backend to a database and frontend, implementing ticket management workflows, handling API requests, and writing automated tests.

**Author:** Harnoor Kaur

**GitHub:** https://github.com/harnoor-k/