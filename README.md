# 🚀 Agadir Business Manager

<div align="center">

### Smart Business Management for Moroccan SMEs

A modern, secure and scalable multi-tenant SaaS platform designed to simplify business operations and accelerate the digital transformation of Moroccan businesses.

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18.3-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5.7-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Tailwind](https://img.shields.io/badge/Tailwind_CSS-3.4-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)

[Features](#-key-features) • [Architecture](#-system-architecture) • [Installation](#-getting-started) • [Roadmap](#-development-roadmap)

</div>

---

## 📌 Overview

**Agadir Business Manager** is a full-stack business management platform built specifically for small and medium-sized enterprises (SMEs) in Morocco.

The platform aims to centralize and simplify daily business operations through a single, intuitive interface.

It is designed for:

- 🛒 Grocery stores and retail businesses
- 👕 Clothing and fashion shops
- 🔧 Automotive parts stores
- 📦 Wholesalers and distributors
- 🏪 Small and medium-sized enterprises

The application follows a **multi-tenant SaaS architecture**, allowing multiple businesses to use the same platform while keeping their data securely isolated.

## ✨ Key Features

### 🔐 Authentication & Authorization

- Secure user registration and login.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control (RBAC).
- Super Admin initialization.
- Tenant-based access management.

### 🏢 Multi-Tenant Architecture

- Multiple businesses on a single platform.
- Strict tenant data isolation.
- Tenant-aware database operations.
- Secure tenant identification through JWT.
- Scalable architecture for future business growth.

### 📦 Business Management (Planned / In Development)

- Product and category management.
- Inventory and stock tracking.
- Customer and supplier management.
- Purchase and sales management.
- Point of Sale (POS).
- Invoice generation and PDF export.
- Financial reports and analytics.

### 🎨 Modern User Experience

- Responsive dashboard.
- Modern interface with Tailwind CSS.
- Dark mode support.
- Reusable UI components.
- Form validation and error handling.

## 🛠️ Technology Stack

### Backend

| Technology        | Purpose                          |
| ----------------- | -------------------------------- |
| Java 21           | Programming language             |
| Spring Boot 3.4.1 | Backend framework                |
| Spring Security   | Authentication and authorization |
| Spring Data JPA   | Database persistence             |
| Hibernate         | ORM                              |
| PostgreSQL        | Relational database              |
| JWT               | Stateless authentication         |
| BCrypt            | Password hashing                 |
| MapStruct         | DTO mapping                      |
| OpenAPI / Swagger | API documentation                |
| JUnit 5 & Mockito | Testing                          |

### Frontend

| Technology      | Purpose                    |
| --------------- | -------------------------- |
| React 18        | UI library                 |
| TypeScript      | Type safety                |
| Vite            | Development and build tool |
| Tailwind CSS    | Styling                    |
| Zustand         | Global state management    |
| TanStack Query  | Server state management    |
| React Hook Form | Form management            |
| Zod             | Schema validation          |
| Recharts        | Data visualization         |
| Lucide React    | Icons                      |

### DevOps & Tools

- Docker & Docker Compose
- Git & GitHub
- GitHub Actions (planned)
- Maven
- Postman

## 🏗️ System Architecture

The backend follows a clean layered architecture to ensure maintainability, scalability and separation of concerns.

```text
                    CLIENT
                       |
                       v
              React + TypeScript
                       |
                       v
                 REST API
                       |
                       v
              Spring Security
                       |
                       v
                JWT Filter
                       |
                       v
                TenantContext
                       |
                       v
                  Controller
                       |
                       v
                   Service
                       |
                       v
                 Repository
                       |
                       v
                  Hibernate
                       |
                       v
                  PostgreSQL
```

### Backend Architecture

```text
backend/
├── src/main/java/com/businessmanager/
│   ├── config/
│   ├── controller/
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── entity/
│   ├── exception/
│   ├── mapper/
│   ├── repository/
│   ├── security/
│   ├── service/
│   │   └── impl/
│   ├── tenant/
│   └── BusinessManagerApplication.java
│
└── src/main/resources/
    ├── application.yml
    └── application-dev.yml
```

### Frontend Architecture

```text
frontend/
├── src/
│   ├── assets/
│   ├── components/
│   ├── features/
│   ├── hooks/
│   ├── layouts/
│   ├── lib/
│   ├── pages/
│   ├── services/
│   ├── stores/
│   ├── types/
│   ├── App.tsx
│   └── main.tsx
│
├── public/
├── package.json
└── vite.config.ts
```

## 🔒 Security & Multi-Tenancy

Security and data isolation are fundamental principles of this project.

The platform implements the following security mechanisms:

1. **JWT Authentication:** Each authenticated request is validated using a signed JWT.
2. **Tenant Isolation:** The tenant identifier is extracted from the authenticated security context, not trusted from frontend input.
3. **TenantContext:** A request-scoped ThreadLocal context identifies the current tenant.
4. **Role-Based Access Control:** Permissions are managed according to user roles.
5. **Password Security:** Passwords are hashed using BCrypt.
6. **Environment Configuration:** Sensitive credentials are supplied through environment variables.

> Security principle: A user must never be able to access another business's data by manipulating frontend requests.

## 🚀 Getting Started

Follow these instructions to run the project locally.

### Prerequisites

Make sure you have installed:

- Java 21+
- Maven 3.9+
- Node.js 18+
- npm
- PostgreSQL 16+
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/hafayouness/agadir-business-manager.git

cd agadir-business-manager
```

### 2. Backend Configuration

Navigate to the backend directory:

```bash
cd backend
```

Configure your database and application properties.

Example environment variables:

```env
DB_URL=jdbc:postgresql://localhost:5432/agadir_business_manager
DB_USERNAME=postgres
DB_PASSWORD=your_database_password

JWT_SECRET=your_secure_secret_key

ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=your_secure_admin_password
```

Make sure these variable names match the placeholders configured in your Spring Boot application.

Create the PostgreSQL database:

```sql
CREATE DATABASE agadir_business_manager;
```

Start the backend:

```bash
mvn spring-boot:run
```

Backend default address:

```text
http://localhost:8080
```

### 3. Frontend Configuration

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Create a `.env` file:

```env
VITE_API_URL=http://localhost:8080/api
```

Start the development server:

```bash
npm run dev
```

Frontend default address:

```text
http://localhost:5173
```

### 4. API Documentation

If OpenAPI / Swagger is configured, access the API documentation at:

```text
http://localhost:8080/swagger-ui/index.html
```

## 🧪 Testing

Backend tests:

```bash
cd backend
mvn test
```

Frontend checks:

```bash
cd frontend
npm run build
```

## 🐳 Docker Support

Docker Compose configuration is included for containerized development.

Start services (when the Docker configuration is complete):

```bash
docker compose up -d --build
```

Stop services:

```bash
docker compose down
```

## 📈 Development Roadmap

The project is being developed incrementally.

- [x] Phase 1 — Project setup and core architecture
- [x] Phase 2 — Authentication and authorization
- [x] Phase 3 — Initial multi-tenant infrastructure
- [ ] Phase 4 — Database entities and relationships
- [ ] Phase 5 — Product and category management
- [ ] Phase 6 — Inventory and stock management
- [ ] Phase 7 — Customer and supplier management
- [ ] Phase 8 — Sales, purchases and POS
- [ ] Phase 9 — Invoicing and PDF generation
- [ ] Phase 10 — Dashboard analytics and reporting
- [ ] Phase 11 — Automated testing and CI/CD
- [ ] Phase 12 — Production deployment

_Roadmap status reflects the current development plan and should be updated as features are completed._

## 🎯 Project Vision

The long-term vision of Agadir Business Manager is to provide Moroccan SMEs with an affordable, centralized and scalable digital management solution.

By combining modern technologies with a multi-tenant SaaS architecture, the platform aims to make business management simpler, more efficient and more accessible.

## 🤝 Contributing

Contributions, suggestions and feedback are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Commit your changes.
4. Push your branch.
5. Open a Pull Request.

## 👨‍💻 Author

**Youness Hafa**

Full-Stack Web & Mobile Developer

- GitHub: [@hafayouness](https://github.com/hafayouness)
- LinkedIn: [Youness Hafa](https://www.linkedin.com/in/youness-hafa-551881396/)

## 📄 License

This project is currently under development.

A license will be specified before public distribution.

---

<div align="center">

**Built with ❤️ in Morocco 🇲🇦**

_Empowering Moroccan businesses through technology._

</div>
