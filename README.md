# Automated Billing System

## Project Overview

The Automated Billing System is a web-based application developed to simplify billing operations, manage customers and products, generate invoices, track payments, and generate sales reports.

This project was developed as Task 4 of the CodTech IT Solutions Internship.

## Features

- Secure Admin and Staff login
- Role-based access control
- Customer management
- Product and stock management
- Invoice generation with multiple products
- Automatic GST and discount calculation
- Automatic stock updates
- Partial and full payment recording
- Payment history and outstanding balance tracking
- Invoice search and filtering
- Print and Save Invoice as PDF
- Date-wise sales reports
- Dashboard with business statistics
- Staff account management
- Input validation and error handling

## Technologies Used

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Thymeleaf
- HTML, CSS and JavaScript
- MySQL
- Maven
- Eclipse IDE
- Git and GitHub

## Database

Database Name: `automated_billing_db`

Tables:

- users
- customers
- products
- invoices
- invoice_items
- payments

## How to Run

1. Clone the repository.
2. Import the project as a Maven project in Eclipse.
3. Create the MySQL database named `automated_billing_db`.
4. Configure the database username in `application.properties`.
5. Set the following environment variables:
   - DB_PASSWORD
   - ADMIN_EMAIL
   - ADMIN_PASSWORD
6. Run `AutomatedBillingSystemApplication.java`.
7. Open `http://localhost:8081/login` in your browser.

## Note

The application records payment details and tracks payment status. It does not process real online payments through a payment gateway.

## Developed By

Vaishnavi Bharate
Intern ID: CIS903

B.Sc. Computer Science Student

## Internship

CodTech IT Solutions – Task 4: Automated Billing System
