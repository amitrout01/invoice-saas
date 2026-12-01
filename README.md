# Invoice SaaS – Full-Stack GST Billing, Inventory & Khata Platform (Web + Mobile)

A production-ready, multi-tenant **GST Billing, Inventory Management, Party Ledger (Khata), and Accounting SaaS platform** built for Indian retail shops and SMBs, with real-time sync between a **Spring Boot Web Portal** and a **React Native (Expo) Mobile App**.

---

## Key Highlights (What Makes It Better)

- **Unified Web + Mobile Experience:** Real-time synchronization between the Spring Boot Web Dashboard and the React Native Android/iOS app via secured REST APIs.
- **Built-in Camera Barcode Scanner:** Scan product barcodes directly from the phone camera while adding inventory items or creating fast counter bills.
- **OTP-Based Mobile Auth & Enterprise Security:** Stateless JWT authentication (`expo-secure-store` on mobile, HTTP-only sessions on web), SMS OTP login/signup, role-based access control (`ADMIN` / `USER`), and request trace-ID logging.
- **End-to-End Business Accounting:**
  - **Sales & Billing:** GST / Non-GST Invoices, Quotations, Delivery Challans, and Credit Notes (Sales Returns).
  - **Automatic Inventory Deduction:** Real-time stock updates, SKU/Barcode tracking, cost vs. selling price margins, and low-stock alerts.
  - **Party Khata & Smart Payments:** Customer & Supplier ledgers, Payment In (`जमा`) & Payment Out (`निकासी`), and automatic pending invoice settlement.
  - **Branded PDF & WhatsApp Sharing:** Generate GST-compliant invoice PDFs with custom company logo, authorized signature, bank/UPI details, and instant WhatsApp sharing.
  - **Business Reports & Permanent Audit Trail:** Profit & Loss, Sales/Purchase/Expense reports, and a persistent database audit log (`system_audit_logs`) for compliance and traceability.

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Backend** | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate, Caffeine Cache |
| **Database** | MySQL 8 |
| **Web Frontend** | Thymeleaf, HTML5, CSS3, Vanilla JavaScript |
| **Mobile App** | React Native, Expo (SDK 57), React Navigation, Expo Camera, Expo Secure Store, Axios |
| **PDF & Integrations** | OpenPDF / iText PDF Generation, TextBee SMS Gateway (OTP) |
| **Observability** | SLF4J + Logback (Rolling File Logs), MDC Trace IDs, Database Audit Logs |

---

## Project Structure

```text
invoice-saas/
├── pom.xml                                # Spring Boot Maven configuration
├── src/
│   └── main/
│       ├── java/com/ambika/invoiceSaas/
│       │   ├── config/                    # SecurityConfig, RequestResponseLoggingFilter
│       │   ├── controller/                # REST & MVC Controllers (Invoices, Products, Parties, Payments, Reports, Audit)
│       │   ├── entity/                    # JPA Entities (Invoice, Product, Customer, Supplier, Payment, AuditLog, etc.)
│       │   ├── repository/                # Spring Data JPA Repositories
│       │   ├── security/                  # JWT Filter, JwtService, CustomUserDetailsService
│       │   └── service/                   # Business Logic, PDF Generation, OTP/SMS, Audit Services
│       └── resources/
│           ├── application.properties     # Base config (env-var driven, zero hardcoded secrets)
│           ├── application-prod.yml       # Production profile config
│           ├── application-local.properties.example
│           ├── logback-spring.xml         # Structured console & rolling file logging
│           └── templates/                 # Web UI Thymeleaf views
└── mobile/                                # React Native (Expo) Mobile Application
    ├── App.js                             # Navigation root (Auth Stack + Bottom Tabs)
    ├── package.json
    ├── .env.example
    └── src/
        ├── constants/                     # Theme & color palette
        ├── context/                       # SecureStore-backed AuthContext
        ├── services/                      # Axios API client with JWT interceptor
        └── screens/
            ├── auth/                      # Login (OTP) & Signup screens
            └── main/                      # Dashboard, Create Invoice, Parties, Inventory, Payments, Company Profile
```

---

## Local Setup Guide

### Prerequisites
- **Java 21** & **Maven 3.9+**
- **MySQL 8**
- **Node.js 20+** & **Expo Go** (for mobile testing)

### 1. Backend & Web Portal Setup
1. Create a MySQL database:
   ```sql
   CREATE DATABASE invoice_saas;
   ```
2. Copy the example local config and add your credentials:
   ```bash
   cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
4. Open the Web Portal at `http://localhost:8080`.

### 2. Mobile App Setup (Expo)
1. Navigate to the `mobile` directory and install dependencies:
   ```bash
   cd mobile
   npm install
   ```
2. Copy `.env.example` to `.env` and set your backend URL (use your machine's local Wi-Fi IP for physical devices):
   ```bash
   cp .env.example .env
   ```
3. Start the Expo dev server:
   ```bash
   npx expo start -c
   ```
4. Scan the QR code using **Expo Go** on Android/iOS.

---

## Security Best Practices Implemented
- Zero secrets or credentials committed to version control (`application-local.properties` and `mobile/.env` are gitignored).
- Environment-variable driven production configuration (`application-prod.yml`).
- Hardware-backed JWT storage on mobile (`expo-secure-store`) and HTTP-only session cookies on web.
- Comprehensive server-side audit logging (`system_audit_logs`) with per-request trace IDs.
