# 🚀 Product AI Service

A full-stack web application built with **Kotlin**, **Spring Boot**, **Thymeleaf** for server-side rendering, and **PostgreSQL** as the database.  
This project demonstrates a clean architecture with REST APIs, web views, and database integration.

---

## 📌 Features
- ✅ Built with **Kotlin** and **Spring Boot**
- ✅ **Thymeleaf** templating for dynamic HTML pages
- ✅ **PostgreSQL** database integration
- ✅ CRUD operations with **Spring JDBC Client**
- ✅ REST + Web interface support

---

## 🛠️ Tech Stack
- **Language:** Kotlin (JVM)
- **Framework:** Spring Boot (Web, JPA, Validation, Security)
- **Template Engine:** Thymeleaf
- **Database:** PostgreSQL
- **Build Tool:** Gradle (Kotlin DSL)

---

## ⚙️ Project Structure
```
src
├── main
│ ├── kotlin/com/example
│ │ ├── controller # Web + API controllers
│ │ ├── entity # Entities (models)
│ │ ├── repository # Database repositories
│ │ ├── service # Business logic
│ │ └── Application.kt
│ └── resources
│ ├── templates # Thymeleaf templates (HTML)
│ ├── static # CSS/JS/images
│ └── application.properties
└── test
└── kotlin/com/example
```

---

## 🚀 Getting Started

### 1️⃣ Prerequisites
- JDK 21+  
- Gradle 8+  
- PostgreSQL installed & running  

---

## 📖 Product API Endpoints

| Method | Endpoint                        | Description                  | View/Response                |
|--------|---------------------------------|------------------------------|-------------------------------|
| GET    | `/products`                     | Show products index page     | `products/index` (Thymeleaf) |
| GET    | `/products/table`               | Fetch product list (fragment)| `products/_table :: table`   |
| POST   | `/products`                     | Add a new product            | `products/_table :: table`   |
| GET    | `/products/search`              | Show search page             | `products/search`            |
| GET    | `/products/search/results?query=...` | Search products by title | `products/_table :: table`   |
| DELETE | `/products/{id}`                | Delete product by ID         | `products/_table :: table`   |
| GET    | `/products/{id}/edit`           | Show edit form for product   | `products/edit`              |
| POST   | `/products/{id}/edit`           | Update product details       | Redirect → `/products`       |

---

## 🗄️ Database Schema

### `products` Table
```sql
CREATE TABLE public.products (
  id BIGINT PRIMARY KEY NOT NULL DEFAULT nextval('products_id_seq'::regclass),
  title TEXT NOT NULL,
  vendor TEXT,
  product_type VARCHAR(255),
  created_at TIMESTAMPTZ,
  updated_at TIMESTAMPTZ
);

-- Index for faster search by title
CREATE INDEX idx_products_title ON products USING btree (title);
```
---


## 👨‍💻 Development Notes
- Use **Thymeleaf** for server-side rendering of dynamic HTML pages.  
- Expose **REST APIs** for integration with frontend or mobile clients.  
- Use **Spring JDBC Client** for database operations.  
- Configure **environment variables** for database credentials in production.  
- Structure code in **Model + View + Controller** layers for maintainability.  
- Use **Gradle Kotlin DSL** for building and managing dependencies.  

