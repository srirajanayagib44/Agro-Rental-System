# Agro Equipment Rental Management System

A comprehensive web application for managing agricultural equipment rentals, built with Spring Boot, Thymeleaf, and MySQL.

## Features

- **User Management**: Registration and authentication with role-based access (Farmer, Owner, Admin)
- **Equipment Management**: Add, list, and view equipment details
- **Booking System**: Reserve equipment for specific dates
- **Payment Processing**: Handle rental payments
- **Feedback System**: Users can rate and review equipment
- **Maintenance Records**: Track equipment maintenance history

## Tech Stack

- **Backend**: Spring Boot 3.2.0, Spring Data JPA, Spring Security
- **Frontend**: Thymeleaf, HTML, CSS, JavaScript
- **Database**: MySQL
- **Build Tool**: Maven

## Prerequisites

- Java JDK 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (VS Code, IntelliJ IDEA, or Eclipse)

## Installation and Setup

1. **Clone or Download the Project**
   - Place the `agro-rental-system` folder in your desired directory.

2. **Database Setup**
   - Install and start MySQL.
   - Create a database named `agro_rental`:
     ```sql
     CREATE DATABASE agro_rental;
     ```
   - Update `src/main/resources/application.properties` with your MySQL credentials:
     ```properties
     spring.datasource.username=your_username
     spring.datasource.password=your_password
     ```

3. **Build and Run**
   - Open a terminal in the `agro-rental-system` directory.
   - Run the application:
     ```bash
     mvn spring-boot:run
     ```
   - Access the application at `http://localhost:8080`

## Usage

1. **Register**: Create a new account with role selection.
2. **Login**: Authenticate with email and password.
3. **Dashboard**: View available equipment and navigate.
4. **Add Equipment**: Owners can add new equipment for rent.
5. **Book Equipment**: Select dates and reserve equipment.
6. **Make Payment**: Process payment for bookings.
7. **Submit Feedback**: Rate and review rented equipment.

## API Endpoints

- `GET /login` - Login page
- `POST /login` - Authenticate user
- `GET /register` - Registration page
- `POST /register` - Register new user
- `GET /dashboard` - User dashboard
- `GET /equipment/list` - List all equipment
- `GET /equipment/add` - Add equipment form
- `POST /equipment/add` - Create new equipment
- `GET /equipment/{id}` - Equipment details
- `GET /bookings/create/{equipmentId}` - Booking form
- `POST /bookings/create/{equipmentId}` - Create booking
- `GET /bookings/my` - User's bookings
- `GET /payments/process/{bookingId}` - Payment form
- `POST /payments/process/{bookingId}` - Process payment
- `GET /feedback/submit/{equipmentId}` - Feedback form
- `POST /feedback/submit/{equipmentId}` - Submit feedback

## Database Schema

### Entities

- **User**: id, name, email, password, role, ownedEquipment, bookings, feedbacks
- **Equipment**: id, name, type, rentPrice, available, owner, bookings, feedbacks, maintenanceRecords
- **Booking**: id, user, equipment, startDate, endDate, status, totalAmount
- **Payment**: id, booking, amount, status, date
- **Feedback**: id, user, equipment, rating, comment
- **MaintenanceRecord**: id, equipment, details, date

### Relationships

- User 1:N Equipment (ownership)
- User 1:N Booking
- User 1:N Feedback
- Equipment 1:N Booking
- Equipment 1:N Feedback
- Equipment 1:N MaintenanceRecord
- Booking 1:1 Payment

### ER Diagram

```
+----------------+       +-----------------+       +-----------------+
|     User       |       |   Equipment     |       |   Maintenance   |
|                |       |                 |       |   Record        |
| - id (PK)      |1------N| - id (PK)       |1------N| - id (PK)       |
| - name         |       | - name          |       | - details       |
| - email        |       | - type          |       | - date          |
| - password     |       | - rentPrice     |       |                 |
| - role         |       | - available     |       |                 |
|                |       | - owner_id (FK) |       | - equipment_id  |
+----------------+       +-----------------+       |   (FK)          |
        |1                   |1                      +-----------------+
        |                    |1
        |                    |
        |                    |1
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |
        |                    |

## Security

- Passwords are encrypted using BCrypt.
- Role-based access control for different user types.
- CSRF protection enabled.

## Deployment

### Local Deployment

1. Build the JAR file:
   ```bash
   mvn clean package
   ```
2. Run the JAR:
   ```bash
   java -jar target/agro-rental-system-0.0.1-SNAPSHOT.jar
   ```

### Cloud Deployment (Optional)

- **Heroku**: Create a Heroku app, add MySQL add-on, deploy JAR.
- **AWS**: Use Elastic Beanstalk or EC2 with RDS MySQL.
- **Docker**: Containerize the application for easy deployment.

## Contributing

1. Fork the repository.
2. Create a feature branch.
3. Commit changes.
4. Push to the branch.
5. Create a Pull Request.

## License

This project is licensed under the MIT License.
