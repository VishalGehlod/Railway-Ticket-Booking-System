# Railway Ticket Booking System

A microservices-based Railway Ticket Booking System developed using Java and Spring Boot. The application allows users to search trains, book tickets, manage bookings, and cancel reservations. It also provides secure authentication and role-based authorization.

## Project Architecture

## Architecture Diagram

```mermaid
flowchart TD
    U["User / Browser"]

    U --> B["Booking Service<br/>Spring Boot - Port 8081"]

    B -->|"OpenFeign / REST API"| T["Train Service<br/>Spring Boot - Port 8080"]

    B --> DB1[("Booking MySQL Database<br/>railway_booking_db")]

    T --> DB2[("Train MySQL Database<br/>railway_booking")]

    B --> S["Spring Security + JWT"]
    B --> E["Email Notification Service"]
```


This project consists of two independent Spring Boot microservices:

### 1. Train Service
- Manages train information.
- Provides train search functionality.
- Manages train schedules and available seats.
- Handles seat reservation and release.
- Runs on port `8080`.

### 2. Booking Service
- Handles ticket booking operations.
- Generates booking details and PNR.
- Allows users to view their bookings.
- Supports ticket cancellation.
- Communicates with Train Service using OpenFeign.
- Runs on port `8081`.

## Technologies Used

- **Language:** Java 17
- **Backend:** Spring Boot, Spring MVC
- **Architecture:** Microservices
- **Database:** MySQL
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security, JWT
- **Inter-service Communication:** OpenFeign
- **Frontend:** Thymeleaf, HTML, CSS, Bootstrap
- **API Testing:** Postman
- **API Documentation:** Swagger / OpenAPI
- **Email Service:** Spring Boot Mail, Gmail SMTP
- **Build Tool:** Maven

## Key Features

- User registration and login.
- JWT-based authentication.
- Role-based authorization (USER and ADMIN).
- Admin can manage trains and schedules.
- Search trains by source, destination and journey date.
- Check available seats.
- Book railway tickets.
- Generate unique PNR for bookings.
- View booking history.
- Cancel tickets.
- Automatically release seats after cancellation.
- Email notifications for welcome, booking confirmation and cancellation.
- Secure booking access so users can access only their own bookings.

## API Documentation

Swagger UI is available for exploring and testing REST APIs.

- Train Service: `http://localhost:8080/swagger-ui/index.html`
- Booking Service: `http://localhost:8081/swagger-ui/index.html`

## Database Configuration

The application uses two MySQL databases:

- Train Service: `railway_booking`
- Booking Service: `railway_booking_db`

Configure database credentials and email credentials using environment variables:

- `DB_PASSWORD`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `JWT_SECRET`

Do not commit actual passwords, email app passwords or JWT secrets to GitHub.

## How to Run the Project

### Prerequisites

- Java 17
- MySQL 8.0+
- Maven
- IDE such as Spring Tool Suite or IntelliJ IDEA

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/VishalGehlod/Railway-Ticket-Booking-System.git
   ```

2. Create the required MySQL databases.

3. Configure the required environment variables for both services.

4. Import both projects into your IDE as Maven projects.

5. Start the Train Service on port `8080`.

6. Start the Booking Service on port `8081`.

7. Open Swagger UI to explore and test the APIs.

## Author

**Vishal Gehlod**

- GitHub: [VishalGehlod](https://github.com/VishalGehlod)
- LinkedIn: [Vishal Gehlod](https://linkedin.com/in/vishal-gehlod)