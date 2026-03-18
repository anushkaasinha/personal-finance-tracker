# 💰 Personal Finance Tracker API

A RESTful backend API built with **Spring Boot** for tracking personal income, expenses, budgets, and monthly financial summaries. Designed with fintech-grade patterns aligned with JPMorgan's financial wellness mission.

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL (H2 for tests) |
| Build | Maven |
| Testing | JUnit 5 + Mockito |
| Patterns | Repository, Service Layer, DTO |

---

## 🚀 Features

- **JWT Authentication** — Stateless auth with Bearer tokens
- **Transaction CRUD** — Log income/expense with category, amount, date; paginated & filterable
- **Budget Management** — Set monthly budgets per category with automatic overspend detection
- **Monthly Summary** — Total income, expenses, savings, savings rate %, category breakdown, and budget alerts
- **Validation** — Request-level validation with clean JSON error responses
- **Test Coverage** — 80%+ with JUnit 5 and Mockito across all service layers

---

## ⚡ Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+

### 1. Clone the repo
```bash
git clone https://github.com/anushkaasinha/personal-finance-tracker.git
cd personal-finance-tracker
```

### 2. Configure database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=yourpassword
```

### 3. Run
```bash
mvn spring-boot:run
```

API runs at `http://localhost:8080`

### 4. Run tests
```bash
mvn test
```

---

## 📡 API Reference

### Auth

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and receive JWT |

**Register:**
```json
POST /api/auth/register
{
  "name": "Anushka Sinha",
  "email": "anushka@example.com",
  "password": "secret123"
}
```
**Response:**
```json
{
  "token": "eyJhbGci...",
  "email": "anushka@example.com",
  "name": "Anushka Sinha"
}
```

> All subsequent requests require: `Authorization: Bearer <token>`

---

### Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/transactions` | Create a transaction |
| GET | `/api/transactions` | List all (paginated, filterable) |
| GET | `/api/transactions/{id}` | Get by ID |
| PUT | `/api/transactions/{id}` | Update |
| DELETE | `/api/transactions/{id}` | Delete |

**Create transaction:**
```json
POST /api/transactions
{
  "type": "EXPENSE",
  "category": "Food",
  "amount": 500.00,
  "description": "Groceries",
  "date": "2025-06-15"
}
```

**Filter & paginate:**
```
GET /api/transactions?page=0&size=10&type=EXPENSE&category=Food
```

---

### Budgets

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/budgets` | Set/update budget for a category |
| GET | `/api/budgets?month=6&year=2025` | Get all budgets for a month |
| GET | `/api/budgets/{id}` | Get by ID (includes spent & remaining) |
| DELETE | `/api/budgets/{id}` | Delete budget |

**Set a budget:**
```json
POST /api/budgets
{
  "category": "Food",
  "limitAmount": 5000.00,
  "month": 6,
  "year": 2025
}
```

**Response includes live spend tracking:**
```json
{
  "id": 1,
  "category": "Food",
  "limitAmount": 5000.00,
  "spent": 3200.00,
  "remaining": 1800.00,
  "overspent": false,
  "month": 6,
  "year": 2025
}
```

---

### Monthly Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/summary?month=6&year=2025` | Full monthly financial report |

**Response:**
```json
{
  "month": 6,
  "year": 2025,
  "totalIncome": 50000.00,
  "totalExpenses": 18000.00,
  "savings": 32000.00,
  "savingsRate": 64.00,
  "expensesByCategory": {
    "Food": 8000.00,
    "Transport": 3000.00,
    "Rent": 7000.00
  },
  "budgetAlerts": [
    {
      "category": "Food",
      "limit": 5000.00,
      "spent": 8000.00,
      "overspent": true
    }
  ]
}
```

---

## 🗂 Project Structure

```
src/
├── main/java/com/anushka/finance/
│   ├── controller/        # REST endpoints
│   ├── service/           # Business logic
│   ├── repository/        # Data access (JPA)
│   ├── model/             # JPA entities
│   ├── dto/               # Request/Response objects
│   ├── security/          # JWT filter, UserDetailsService
│   ├── config/            # Spring Security config
│   └── exception/         # Custom exceptions + global handler
└── test/java/com/anushka/finance/
    ├── TransactionServiceTest.java
    ├── BudgetServiceTest.java
    ├── SummaryServiceTest.java
    └── AuthServiceTest.java
```

---

## 🔐 Security

- Passwords hashed with **BCrypt**
- JWT tokens expire after **24 hours** (configurable via `app.jwt.expiration-ms`)
- All endpoints except `/api/auth/**` require a valid Bearer token
- Each user can only access their own data (ownership enforced at service layer)

---

## 📄 License

MIT License — built by [Anushka Sinha](https://github.com/anushkaasinha)
