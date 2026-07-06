# 🚗 Goa Car Rental — Premium Fleet Management System

A full-stack car rental operations platform combining intuitive customer booking portals, real-time fleet inventory management, and comprehensive financial tracking via an admin dashboard.

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Backend-6DB33F)
![Java](https://img.shields.io/badge/Java%2017+-Core-007396)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Frontend-005F0F)
![File DB](https://img.shields.io/badge/Flat%20Files-Database-F7931E)

## 📋 Table of Contents
- [Overview](#-overview)
- [Key Features](#-key-features)
- [User Roles & Permissions](#-user-roles--permissions)
- [Architecture & Persistence](#-architecture--persistence)
- [Technology Stack](#-technology-stack)
- [Project Structure](#-project-structure)
- [Setup Instructions](#-setup-instructions)

## 🎯 Overview

Goa Car Rental is a Database Management System (DBMS) project that streamlines vehicle rental operations through two role-specific dashboards: **Admin** and **Customer**. The platform unifies live fleet status, a secure checkout and booking matrix, dynamic revenue calculation, and a clean, modern UI ("Red Broadcast" design system).

### Core Concept
- **Customers** can browse the available fleet, filter by transmission type, check transparent daily rates, and reserve vehicles using a secure checkout portal.
- **Administrators** get full visibility: a live Gantt chart timeline of active bookings, KPI metrics for fleet utilization, revenue targets, and quick-access inventory management to add, remove, or toggle maintenance statuses on cars.

## ✨ Key Features

### 🔐 Authentication & Security
- Role-based login (Admin / Customer) driven by Spring Security.
- Custom `FileBasedUserDetailsService` handles authentication directly from flat-file records.
- Seamless toggle between sign-in and account creation on the gateway portal.

### 📊 Live Admin Dashboard
- **KPI Metrics:** Top-level indicators for Fleet Utilization Rate, Active Overdue Alerts, and Monthly Earnings vs. Targets.
- **Gantt Chart Timeline:** Visual booking matrix displaying car availability across a 30-day calendar cycle. Red indicators highlight overdue vehicles.
- **Financial Ledger:** Real-time calculation of gross revenue, processing fees, held deposits, and net payouts per booking.
- **CSV/PDF Export:** Instantly generate PDF invoices for individual bookings or export the entire financial ledger to CSV.

### 🚘 Customer Portal & Booking
- **Smart Filtering:** Horizontal chip bar to quickly filter vehicles by transmission (Automatic / Manual).
- **Modern Grid UI:** Fleet displayed in a 16:9 thumbnail "Video Grid" style with clear metadata.
- **Secure Checkout:** Integrated Flatpickr calendar prevents double-booking by disabling unavailable dates.
- **Dynamic Pricing:** Automatically calculates total payable amounts, including a built-in 20% Peak Season Surcharge (for December/January bookings) and refundable security deposits.

### 🛠️ Fleet Inventory Management (CRUD)
- Quick-add forms for introducing new fleet vehicles.
- One-click "Toggle Status" to instantly move a car in and out of the shop for maintenance.
- Real-time sync across customer-facing portals when an admin updates vehicle status.

## 👥 User Roles & Permissions

| Role | Dashboard Access | Key Actions |
|---|---|---|
| **Admin** | Admin Control Panel | Add/remove cars, toggle maintenance, export financial ledgers, view Gantt timeline |
| **Customer** | Customer Dashboard, Checkout | Browse fleet, filter cars, reserve dates, calculate pricing |

## 🧠 Architecture & Persistence

Unlike traditional SQL setups, Goa Car Rental relies on a lightweight **Flat-File Database Architecture**.

- **Zero Setup:** No external database servers to install or configure.
- **Data Stores:** State is persisted continuously across several `.txt` files (`carlist.txt`, `customerAccount.txt`, `rentalStatusList.txt`).
- **FileHandler Utility:** A static utility class abstracts complex `BufferedReader`/`PrintWriter` I/O operations, ensuring data integrity during concurrent read/writes.

## 💻 Technology Stack

| Layer | Technology |
|---|---|
| **Backend** | Java, Spring Boot (Spring MVC, Spring Security) |
| **Database** | Flat-File System (`.txt` files) |
| **Frontend** | HTML5, Vanilla CSS, Thymeleaf Templating |
| **Libraries** | OpenPDF (Invoice Generation), Flatpickr (Date selection) |
| **Styling** | "Red Broadcast" Design System (Flat, light-mode, minimalist) |

## 📁 Project Structure

```
CarRentalSystem_OOPS/
├── pom.xml                                   # Maven dependencies
├── carlist.txt / rentalStatusList.txt        # Flat-file databases
├── src/main/java/com/goarental/
│   ├── MainApplication.java                  # Spring Boot entry point
│   ├── AdminController.java                  # Admin routing & logic
│   ├── CustomerController.java               # Customer routing & logic
│   ├── FileHandler.java                      # File I/O abstraction layer
│   ├── Car.java / RentalRecord.java          # OOP Domain Models
│   └── security/
│       └── SecurityConfig.java               # Spring Security configuration
└── src/main/resources/templates/
    ├── login.html                            # Authentication gateway
    ├── admin-dashboard.html                  # Admin control panel
    ├── customer-dashboard.html               # Fleet browsing UI
    └── booking-checkout.html                 # Reservation portal
```

## ⚙️ Setup Instructions

### Prerequisites
- Java Development Kit (JDK) 17 or higher
- Maven 3.6+

### Getting Started

1. **Clone the repository:**
```bash
git clone https://github.com/codewithgunn/CarRentalSystem_OOPS.git
cd CarRentalSystem_OOPS
```

2. **Run the application:**
```bash
mvn clean spring-boot:run
```

3. **Access the Application:**
- Open your browser and navigate to: `http://localhost:8080`

### Default Accounts
*(These can be found in `customerAccount.txt` or created via the Register portal)*
- **Admin:** Login with standard configured admin credentials (if predefined in your Spring Security configuration).
- **Customer:** Create a new account from the login screen or use an existing one.
