# CampaignIQ — AI-Powered Marketing Operations Platform

CampaignIQ is a Spring Boot-based REST API application designed to manage marketing campaigns, budgets, campaign statuses, and user access through role-based security.

## Tech Stack

- **Backend:** Java 25, Spring Boot 4.1.2
- **Database:** MariaDB
- **ORM:** Spring Data JPA, Hibernate
- **Security:** Spring Security, HTTP Basic Authentication, BCrypt
- **API Documentation:** Swagger / OpenAPI
- **Build Tool:** Maven
- **Testing:** JUnit, Spring Boot Test, MockMvc
- **IDE:** Eclipse

## Features

### 1. Campaign Management
- Create campaigns.
- Retrieve campaign details.
- Update and delete campaigns.
- Manage campaign budgets and dates.
- Track campaign statuses.

### 2. Search, Filter and Pagination
- Search campaigns by name.
- Filter campaigns by status.
- Pagination and sorting.
- Case-insensitive campaign search.

### 3. Authentication and Authorization
- User registration.
- Database-backed authentication.
- Password encryption using BCrypt.
- Role-based access control (USER and ADMIN).
- HTTP Basic Authentication.

### 4. Campaign Ownership
- Every campaign is associated with its creator.
- USER can access only their own campaigns.
- ADMIN can view all users' campaigns.
- Unauthorized campaign access is restricted.

### 5. Dashboard API
Provides campaign statistics:
- Total campaigns.
- Active campaigns.
- Paused campaigns.
- Completed campaigns.
- Cancelled campaigns.
- Total campaign budget.

Dashboard statistics are calculated according to the authenticated user's role.

### 6. Exception Handling and Validation
- Request validation.
- Global exception handling.
- Meaningful API error responses.
- Input validation for campaign details.

### 7. API Documentation
Swagger UI provides interactive API documentation and API testing.

## Database Configuration

Create a MariaDB database:

```sql
CREATE DATABASE campaigniq_db;
```

Configure `src/main/resources/application.properties`:

```properties
spring.application.name=campaigniq

spring.datasource.url=jdbc:mariadb://localhost:3306/campaigniq_db
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=org.mariadb.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.error.include-message=always
```

Update the database username and password according to your local MariaDB configuration.

## Run the Application

1. Start MariaDB using XAMPP or your database service.
2. Open the project in Eclipse or a terminal.
3. Run the following command:

```bash
mvnw.cmd spring-boot:run
```

Application URL:

`http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/campaigns` | Create campaign |
| GET | `/api/campaigns` | Retrieve campaigns |
| GET | `/api/campaigns/{id}` | Retrieve campaign by ID |
| PUT | `/api/campaigns/{id}` | Update campaign (ADMIN) |
| DELETE | `/api/campaigns/{id}` | Delete campaign (ADMIN) |
| GET | `/api/dashboard` | Get dashboard statistics |

Additional campaign search, filtering and pagination operations are available through the campaign API.

## User Roles

| Feature | USER | ADMIN |
|---|---|---|
| Create campaign | Yes | Yes |
| View own campaigns | Yes | Yes |
| View all campaigns | No | Yes |
| Update campaigns | No | Yes |
| Delete campaigns | No | Yes |
| View dashboard | Own statistics | All statistics |

Public registration creates USER accounts. ADMIN accounts must be provisioned separately.

## Swagger Documentation

After starting the application, open:

`http://localhost:8080/swagger-ui/index.html`

Use the Authorize option to authenticate with your application credentials.

## Run Tests

Execute the full test suite:

```bash
mvnw.cmd clean test
```

Latest verified test result:

- Total tests: 79
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: SUCCESS

## Project Structure

```text
src
 ├── main
 │   ├── java/com/campaigniq
 │   │   ├── config
 │   │   ├── controller
 │   │   ├── dto
 │   │   ├── entity
 │   │   ├── exception
 │   │   ├── repository
 │   │   ├── security
 │   │   ├── service
 │   │   └── specification
 │   └── resources
 │       └── application.properties
 │
 └── test
     ├── java/com/campaigniq
     └── resources
         └── application-test.properties
```

## Future Enhancements

- Frontend dashboard integration.
- Campaign performance analytics.
- AI-powered campaign recommendations.
- Marketing insights and reporting.
- Advanced dashboard visualizations.

---

**CampaignIQ — Simplifying Marketing Campaign Operations.**