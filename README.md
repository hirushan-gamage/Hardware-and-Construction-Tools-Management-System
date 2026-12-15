# Hardware and Construction Tools Management System

A web-based management system designed to support the daily operations of a hardware and construction tools business. The application brings inventory management, point-of-sale operations, purchasing, sales, deliveries, employee management and reporting into one centralized platform.

## Project Overview

The Hardware and Construction Tools Management System is designed to simplify business operations, improve inventory visibility and reduce manual work.

The system provides role-based access to operational features and uses a relational database to manage business information.

**Project status:** Developed and tested locally. Public deployment is not yet available.

## Main Features

### 1. User Authentication and Administration

- User registration and login.
- Role-based access control.
- User account management.
- Login activity records.
- Password reset functionality.

### 2. Inventory and Product Management

- Create, update and manage products.
- Organize products by category.
- Track product prices and stock quantities.
- Perform stock adjustments.
- Generate product identifiers.
- Display a product catalogue with search and filtering.

### 3. Point of Sale (POS)

- Add products to a shopping cart.
- Process customer purchases.
- Calculate transaction totals.
- Generate sales receipts.
- Update inventory after sales.

### 4. Sales and Refund Management

- View and manage sales transactions.
- Access individual sales details.
- Process customer refunds.
- Maintain refund records.

### 5. Purchase Order Management

- Create purchase orders.
- Manage purchase order items.
- Track purchase order statuses.
- Receive purchased stock into inventory.

### 6. Supplier Management

- Maintain supplier information.
- View supplier details.
- Manage supplier-related purchasing information.
- Access supplier reports and reorder information.

### 7. Delivery Management

- Create and manage deliveries.
- Update delivery statuses.
- View delivery details.
- Provide delivery tracking functionality.
- Send delivery-related email notifications.

### 8. Employee and Payroll Management

- Manage employee records.
- Record employee work information.
- Manage salary payments.
- Record damage deductions.
- View payroll information and reports.

### 9. Reports and Dashboard

- Dashboard overview.
- Sales reports.
- Stock reports.
- Supplier reports.
- Delivery reports.
- Payroll reports.

## Technology Stack

| Technology                  | Purpose                          |
| --------------------------- | -------------------------------- |
| Java 17                     | Backend programming language     |
| Spring Boot 3.2.5           | Backend application framework    |
| Spring MVC                  | Web request handling             |
| Spring Security             | Authentication and authorization |
| Spring Data JPA / Hibernate | Database persistence             |
| MySQL                       | Relational database              |
| Thymeleaf                   | Server-side HTML rendering       |
| HTML5 / CSS3                | Frontend structure and styling   |
| Maven                       | Build and dependency management  |

## Application Architecture

The application follows a layered Spring Boot architecture.

```mermaid
flowchart TD
    A[User / Browser] --> B[Thymeleaf Views]
    B --> C[Spring MVC Controllers]
    C --> D[Service Layer]
    D --> E[Repository Layer]
    E --> F[(MySQL Database)]
    G[Spring Security] -.-> C
    D --> H[Email Service]
    D --> I[File Storage Service]
```

### Main Application Layers

| Layer         | Responsibility                            |
| ------------- | ----------------------------------------- |
| Controller    | Handles HTTP requests and responses       |
| Service       | Implements business logic                 |
| Repository    | Handles database operations               |
| Model         | Represents application entities           |
| DTO           | Transfers data between application layers |
| Configuration | Defines security and application settings |
| Templates     | Contains Thymeleaf user interfaces        |

## Project Structure

```text
src/
├── main/
│   ├── java/com/hardwaremanagement/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   └── util/
│   │
│   └── resources/
│       ├── static/
│       │   ├── css/
│       │   └── images/
│       ├── templates/
│       └── application.properties
│
└── test/
```

## Screenshots

Screenshots will be added to demonstrate the main application interfaces.

Create a `docs/screenshots/` directory and add your actual screenshots using these filenames.

| Interface            | Screenshot            |
| -------------------- | --------------------- |
| Login                | `login.png`           |
| Dashboard            | `dashboard.png`       |
| Product Catalogue    | `catalog.png`         |
| Inventory Management | `inventory.png`       |
| Point of Sale        | `pos.png`             |
| Purchase Orders      | `purchase-orders.png` |
| Delivery Management  | `deliveries.png`      |
| Reports              | `reports.png`         |

After adding the images, you can display them here:

```markdown
![Dashboard](docs/screenshots/dashboard.png)

![Product Catalogue](docs/screenshots/catalog.png)

![Point of Sale](docs/screenshots/pos.png)
```

## Installation and Setup

Follow these instructions to run the application locally.

### Prerequisites

Install the following:

- Java Development Kit (JDK) 17 or later.
- MySQL Server.
- Git.
- A code editor such as IntelliJ IDEA or Visual Studio Code.

The project uses Maven Wrapper, so a separate Maven installation is not required.

### 1. Clone the Repository

```bash
git clone https://github.com/hirushan-gamage/Hardware-and-Construction-Tools-Management-System.git
```

### 2. Open the Project

Navigate to the project directory:

```bash
cd Hardware-and-Construction-Tools-Management-System
```

### 3. Create the MySQL Database

Open MySQL Workbench or your MySQL client and execute:

```sql
CREATE DATABASE hardware_db;
```

### 4. Configure Environment Variables

The application reads database and email configuration from environment variables.

In Windows PowerShell, configure:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/hardware_db"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
```

Optional email configuration:

```powershell
$env:MAIL_USERNAME = "your_email"
$env:MAIL_PASSWORD = "your_email_app_password"
```

Optional application settings:

```powershell
$env:DDL_AUTO = "update"
$env:APP_BASE_URL = "http://localhost:8080"
```

Do not commit real passwords, email credentials or other secrets to GitHub.

### 5. Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

### 6. Access the Application

Open your browser and visit:

```text
http://localhost:8080
```

Make sure MySQL is running and the required environment variables are configured before starting the application.

## Demo Information

**Live Demo:** Not currently available.

The application has been run locally. A publicly accessible hosted demonstration and dedicated demo accounts will be added after deployment and testing.

Do not use real business or personal information when demonstrating the application.

## Testing

The repository includes automated test source files under `src/test/`.

The application has also undergone limited manual workflow testing, including purchasing, stock receiving, POS checkout, refunds and delivery operations.

This does not represent complete test coverage or a production-readiness assessment.

## Future Improvements

- Deploy the application to a cloud hosting platform.
- Add a dedicated demonstration environment.
- Expand automated integration and security testing.
- Improve validation and error handling.
- Improve deployment and file-storage configuration.

## Contributors

This project originated as a collaborative academic project.

Add the original contributors and their respective contributions here, with their permission. Ensure that the project ownership and contributions are represented accurately.

## License

No open-source license has been specified yet. All rights are reserved by the respective project contributors unless a license is added.

---

**Repository:** [Hardware and Construction Tools Management System](https://github.com/hirushan-gamage/Hardware-and-Construction-Tools-Management-System)
