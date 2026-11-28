# Digital Banking System (Learning Project)

A full-stack **demo banking application** built with Spring Boot, Spring Security, JWT, React, and MySQL.

## Features
- Customer registration and login using JWT
- Password hashing with BCrypt
- Protected customer dashboard
- View account balance and recent transactions
- Transfer demo funds between the signed-in customer's own demo accounts
- Transaction history persisted in MySQL

> **Important:** This is an educational portfolio project. It is not production banking software and must not be connected to real funds, real bank accounts, or payment rails. It does not implement regulatory, fraud, KYC/AML, audit, operational, or high-availability controls required by a real bank.

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 20+
- MySQL 8+

## 1. Create the database
Run in MySQL Workbench:
```sql
CREATE DATABASE digital_banking_db;
```

## 2. Configure backend
Edit `backend/src/main/resources/application.properties` and set your MySQL username/password.
The default is `root` / `your_mysql_password`.

## 3. Run backend
```bash
cd backend
mvn spring-boot:run
```
Backend: `http://localhost:8080`

## 4. Run frontend
Open a second terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend: `http://localhost:5173`

## API overview
| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | No | Create a customer and demo account |
| POST | `/api/auth/login` | No | Login and receive JWT |
| GET | `/api/account/me` | Yes | Get account and balance |
| GET | `/api/transactions` | Yes | List current customer's transactions |
| POST | `/api/transactions/transfer` | Yes | Make a demo transfer |

All protected requests use:
`Authorization: Bearer <token>`

## Notes
- Hibernate creates/updates tables using `ddl-auto=update` for local learning. Use versioned migrations (Flyway/Liquibase) for serious projects.
- JWT secret is a local development placeholder. Replace it with a long random secret stored outside source control.
- Demo account number is generated randomly. Transfers are only between accounts owned by the same customer.
- Do not commit real credentials, secrets, customer data, or production database dumps.
