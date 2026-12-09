<div align="center">

# 🍔 GoodFood — Java Full-Stack Food Delivery Platform

**A production-deployed, full-stack food delivery application built with Java 17, Spring Boot 3.3, PostgreSQL (Supabase), React 18, TypeScript, and Tailwind CSS.**

[[https://img.shields.io/badge/Live_App-Vercel-000000?style=for-the-badge&logo=vercel&logoColor=white]](https://fooddelivery-java.vercel.app)
[[https://img.shields.io/badge/Backend_API-Render-46E3B7?style=for-the-badge&logo=render&logoColor=black]](https://fooddeliveryproject.onrender.com/api/health)
[[https://img.shields.io/badge/API_Docs-Swagger_UI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black]](https://fooddeliveryproject.onrender.com/swagger-ui.html)
[[https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white]](https://openjdk.org/)
[[https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white]](https://spring.io/projects/spring-boot)
[[https://img.shields.io/badge/PostgreSQL-Supabase-4169E1?style=for-the-badge&logo=postgresql&logoColor=white]](https://supabase.com/)
[[https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react&logoColor=black]](https://react.dev/)
[[https://img.shields.io/badge/TypeScript-5-3178C6?style=for-the-badge&logo=typescript&logoColor=white]](https://www.typescriptlang.org/)

</div>

---

## 🌐 Live Deployment Links

| Service | Platform | URL |
| :--- | :--- | :--- |
| **Frontend Web App** | Vercel | [https://fooddelivery-java.vercel.app](https://fooddelivery-java.vercel.app) |
| **Backend REST API** | Render (Docker) | [https://fooddeliveryproject.onrender.com](https://fooddeliveryproject.onrender.com) |
| **Interactive API Docs** | Swagger / OpenAPI | [https://fooddeliveryproject.onrender.com/swagger-ui.html](https://fooddeliveryproject.onrender.com/swagger-ui.html) |
| **API Health Check** | Render | [https://fooddeliveryproject.onrender.com/api/health](https://fooddeliveryproject.onrender.com/api/health) |
| **Legacy Resume Link (301)** | Netlify Redirect | [https://fooddeliveryproje.netlify.app/](https://fooddeliveryproje.netlify.app/) |

> **Note:** The backend runs on Render's free tier and may take ~30–50 seconds to wake up on the first request. The frontend automatically pings `/api/health` and retries cold-start requests seamlessly.

---

## 🔑 Demo Credentials

Use the quick-login buttons on the Sign-In page or enter these seeded accounts manually:

| Role | Email | Password | Capabilities |
| :--- | :--- | :--- | :--- |
| **Customer** | `customer@demo.com` | `demo123` | Browse dishes, manage cart, apply coupons, checkout (COD), track orders |
| **Admin** | `admin@demo.com` | `admin123` | Full menu & restaurant CRUD, update order stages, view SQL revenue analytics |

---

## 🏗️ System Design & Architecture

```mermaid
flowchart TB
    User(["👤 User Browser"])
    Netlify["🔀 Netlify Edge\n301 Redirect\nfooddeliveryproje.netlify.app"]
    Vercel["⚛️ Vercel CDN\nReact 18 + TypeScript + Tailwind\nfooddelivery-java.vercel.app"]
    Google["🔐 Google OAuth 2.0\nIdentity Verification"]

    subgraph Render["🐳 Render Cloud (Docker Container · 512MB RAM)"]
        Security["🛡️ Spring Security\nStateless JWT + BCrypt"]
        Controllers["🌐 REST Controllers\nAuth · Menu · Cart · Order · Admin"]
        Services["⚙️ Service Layer\n@Transactional Checkout · Coupons · OTP"]
        JPA["🗄️ Spring Data JPA / Hibernate\nHikariCP Connection Pool"]
    end

    Supabase[("🐘 Supabase PostgreSQL\nSession Pooler (IPv4)\n11 Normalized Tables")]

    User -->|"Legacy URL"| Netlify
    Netlify -->|"HTTP 301"| Vercel
    User -->|"HTTPS"| Vercel
    Vercel <-->|"Google Sign-In Token"| Google
    Vercel <-->|"REST JSON + Bearer JWT"| Security
    Security --> Controllers --> Services --> JPA
    JPA <-->|"JDBC SSL (Port 5432)"| Supabase
```

---

## 🔄 End-to-End Application Flow

### Customer Order & Admin Fulfillment Lifecycle

```mermaid
sequenceDiagram
    actor C as 👤 Customer
    participant FE as ⚛️ React Frontend
    participant API as ☕ Spring Boot API
    participant DB as 🐘 PostgreSQL (Supabase)
    actor A as 🛠️ Admin

    Note over FE,API: App loads -> Frontend pings GET /api/health to wake Render
    C->>FE: Sign in (Email / OTP / Google OAuth)
    FE->>API: POST /api/auth/login (or /otp, /google)
    API->>DB: Verify credentials / upsert user
    API-->>FE: Return JWT + User Profile

    C->>FE: Search & filter dishes -> Add to Cart
    FE->>API: POST /api/cart/items (Bearer JWT)
    API->>DB: Upsert cart_items (supports multi-restaurant cart)

    C->>FE: Apply coupon ("FIRST50" / "SAVE20") & Place COD Order
    FE->>API: POST /api/orders/checkout (@Transactional)
    API->>DB: Validate coupon + delivery fee (Free >= ₹500, else ₹40)
    API->>DB: Insert orders, order_items, payments (PENDING) & clear cart_items
    API-->>FE: Order Confirmed (PLACED)

    A->>FE: Open Admin Dashboard -> Advance Order Status
    FE->>API: PATCH /api/admin/orders/{id}/status
    API->>DB: PLACED -> CONFIRMED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED
    Note over API,DB: On DELIVERED, COD payment auto-updates to PAID
```

---

## ✨ Key Features

- **Multi-Mode Authentication:** Email & password with BCrypt hashing, Phone + 6-digit OTP verification (`DemoOtpSender` configurable via `OTP_DEMO_MODE`), and Google Sign-In (`POST /api/auth/google`), secured with stateless JWT (`jjwt 0.12.x`).
- **Unified Dish Discovery & Persistent Cart:** Search, category filtering, and sorting across dishes stored in PostgreSQL, with a database-backed cart supporting items across restaurants.
- **Server-Validated Checkout (`@Transactional`):** Prevents client-side price tampering by computing subtotals, coupon discounts (`FIRST50`, `SAVE20`), and delivery fees (Free on orders `>= ₹500`, otherwise `₹40`) entirely on the server.
- **5-Stage Live Order Tracking:** Tracks orders through `PLACED` → `CONFIRMED` → `PREPARING` → `OUT_FOR_DELIVERY` → `DELIVERED`, automatically marking Cash-on-Delivery payments as `PAID` upon delivery.
- **Admin Dashboard & SQL Analytics:** Role-protected (`ROLE_ADMIN`) endpoints for menu CRUD, order status management, and real-time revenue/order aggregation using PostgreSQL `SUM` and `GROUP BY` queries.
- **Production Hardening:** Multi-stage Docker build tuned for 512 MB RAM (`-XX:+UseSerialGC -Xms128m -Xmx384m`), HikariCP keepalive tuning for serverless PostgreSQL, inline SVG image fallback, and Swagger OpenAPI documentation.

---

## 🗄️ Database Schema (11 PostgreSQL Tables)

| Table | Purpose |
| :--- | :--- |
| `users` | Customer & admin accounts, BCrypt password hashes, roles, OAuth provider IDs |
| `otp_verifications` | 6-digit phone OTP codes with expiration timestamps and verification status |
| `addresses` | Saved user delivery addresses linked to `users` |
| `restaurants` | Restaurant metadata, ratings, and active status |
| `categories` | Dish categories (e.g., Biryani, Pizza, Burgers, Desserts, Beverages) |
| `menu_items` | Dish details, prices, veg/non-veg flags, and images linked to `restaurants` & `categories` |
| `cart_items` | Persistent user cart rows referencing `users` and `menu_items` |
| `coupons` | Promo codes (`FIRST50`, `SAVE20`), discount rules, minimum order thresholds, and expiry |
| `orders` | Order header, server-calculated totals, delivery address snapshot, and 5-stage status |
| `order_items` | Line-item snapshots of ordered dishes and quantities at checkout time |
| `payments` | Payment method (`COD`), transaction status (`PENDING` / `PAID`), and timestamps |

---

## 📁 Project Structure

```text
FoodDeliveryProject/
├── backend/                              # Java 17 + Spring Boot 3.3 REST API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/fooddelivery/
│   │   │   │   ├── config/               # SecurityConfig, CorsConfig, OpenApiConfig, DataSeeder
│   │   │   │   ├── controller/           # Auth, Menu, Cart, Address, Coupon, Order, Admin, Health
│   │   │   │   ├── dto/                  # Request & Response records/DTOs
│   │   │   │   ├── entity/               # 11 JPA Entities mapped to PostgreSQL
│   │   │   │   ├── exception/            # GlobalExceptionHandler & custom API exceptions
│   │   │   │   ├── repository/           # Spring Data JPA repositories & SQL aggregations
│   │   │   │   ├── security/             # JwtService, JwtAuthenticationFilter, UserDetailsService
│   │   │   │   └── service/              # Business logic, @Transactional checkout, DemoOtpSender
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                         # JUnit 5 + MockMvc + H2 (PostgreSQL mode) tests
│   ├── Dockerfile                        # Multi-stage Maven + Eclipse Temurin 17 JRE build
│   └── pom.xml
├── frontend/                             # React 18 + TypeScript + Tailwind CSS + Vite
│   ├── src/
│   │   ├── api/                          # Axios/Fetch API client with JWT & cold-start retry
│   │   ├── components/                   # Navbar, DishCard, CartDrawer, AuthModal, OrderTracker, Admin
│   │   ├── context/                      # AuthContext & CartContext
│   │   ├── pages/                        # Home, Checkout, Orders, Profile, AdminDashboard
│   │   ├── types/                        # Shared TypeScript interfaces
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── index.html
│   ├── package.json
│   ├── tailwind.config.js
│   └── vite.config.ts
├── netlify-redirect/                     # Static 301 fallback page for legacy resume URL
│   └── index.html
├── netlify.toml                          # Netlify HTTP 301 redirect rules -> Vercel
└── README.md
```

---

## 🛠️ Tech Stack

- **Backend:** Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA (Hibernate), Spring Security, JJWT (`0.12.x`), Springdoc OpenAPI, Maven
- **Frontend:** React 18, TypeScript, Tailwind CSS 3, Vite 5, Lucide Icons, Google Identity Services
- **Database:** PostgreSQL (Supabase Session Pooler in production), H2 in-memory (`MODE=PostgreSQL`) for automated tests
- **Infrastructure & CI/CD:** Docker, Render (Backend), Vercel (Frontend), Supabase (Database), Netlify (Legacy URL 301 Redirect)

---

## 🚀 Local Development Setup

### 1. Prerequisites
- **Java 17+** & **Maven 3.9+**
- **Node.js 18+** & **npm**
- **PostgreSQL 15+** (local or Supabase)

### 2. Backend Setup (`backend/`)

Create environment variables (or export them in your shell):

```bash
export DB_URL="jdbc:postgresql://localhost:5432/fooddelivery"
export DB_USERNAME="postgres"
export DB_PASSWORD="your_postgres_password"
export JWT_SECRET="your_256_bit_base64_or_long_random_secret_key"
export FRONTEND_URL="http://localhost:5173"
export GOOGLE_CLIENT_ID="your_google_oauth_client_id"
export OTP_DEMO_MODE="true"
```

Run tests and start the Spring Boot server:

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

Backend runs at `http://localhost:8080` (Swagger UI at `http://localhost:8080/swagger-ui.html`).

### 3. Frontend Setup (`frontend/`)

Create `frontend/.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8080
VITE_GOOGLE_CLIENT_ID=your_google_oauth_client_id
```

Install dependencies and run the Vite dev server:

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

---

## 📡 Core API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/health` | Public | Service health check (`{"status":"UP"}`) |
| `POST` | `/api/auth/register` | Public | Register new customer account |
| `POST` | `/api/auth/login` | Public | Authenticate with email & password |
| `POST` | `/api/auth/otp/send` | Public | Generate 6-digit phone OTP |
| `POST` | `/api/auth/otp/verify` | Public | Verify OTP and issue JWT |
| `POST` | `/api/auth/google` | Public | Authenticate via Google ID token |
| `GET` | `/api/menu` | Public | Search, filter by category, and sort dishes |
| `GET` | `/api/cart` | Customer | Fetch user's persistent cart |
| `POST` | `/api/cart/items` | Customer | Add or update item quantity in cart |
| `POST` | `/api/coupons/validate` | Customer | Validate promo code (`FIRST50`, `SAVE20`) |
| `POST` | `/api/orders/checkout` | Customer | Place COD order inside `@Transactional` boundary |
| `GET` | `/api/orders` | Customer | Get customer order history & 5-stage status |
| `GET` | `/api/admin/analytics` | Admin | SQL `SUM` / `GROUP BY` revenue & order metrics |
| `PATCH` | `/api/admin/orders/{id}/status` | Admin | Advance order lifecycle stage |

---

## 👨‍💻 Author

**Sanket Suresh Basaragaon**  
Java Full-Stack Developer · Bengaluru, India  
[[https://img.shields.io/badge/GitHub-sanketsuresh-181717?style=flat-square&logo=github]](https://github.com/sanketsuresh)
