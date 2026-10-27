# MediLink – Smart Pharmacy & Digital Healthcare Ecosystem

![MediLink Platform](https://img.shields.io/badge/MediLink-v1.0.0--Final-blue.svg)
![Status](https://img.shields.io/badge/Status-Stable%20Release-brightgreen.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-v3.3.0-brightgreen.svg)
![React](https://img.shields.io/badge/React-v19.0.0-blue.svg)
![TypeScript](https://img.shields.io/badge/TypeScript-v6.0-blue.svg)
![Vite](https://img.shields.io/badge/Vite-v8.0-purple.svg)
![Tailwind CSS](https://img.shields.io/badge/Tailwind-v3.4-38bdf8.svg)
![License](https://img.shields.io/badge/License-MIT-green.svg)

MediLink is an enterprise-grade digital healthcare platform connecting Patients, Pharmacies, Doctors, Diagnostic Laboratories, Delivery Partners, Pharmacy Suppliers, and Super Administrators into a unified, event-driven ecosystem.

---

## 🚀 Key System Features

- 🔐 **Enterprise Security & Auth (Phase 1):** JWT authentication, refresh token rotation, RBAC, email OTP verification, password reset, security audit logging.
- 🏪 **Pharmacy Ecosystem (Phase 2):** Store registration, license verification, operating hours, holiday calendars, location-based Haversine distance search.
- 💊 **Smart Medicine Discovery & Inventory (Phase 3):** Global catalog, batch tracking, expiry alerts, low-stock threshold triggers, generic alternative discovery, QR pickup holds.
- 📋 **Prescription Intelligence (Phase 4):** OCR text extraction, AI clinical rule engine (drug interaction, allergy, duplicate detection), pharmacist approval flow.
- 🛒 **Commerce & Order Lifecycle (Phase 5):** Cart, wallet, coupon codes, GST calculation, flat delivery fees, COD/Online payments, OTP delivery verification, real-time tracking.
- 🏭 **Supplier & Procurement ERP (Phase 6):** Purchase order workflow, stock receiving, procurement management, supplier dashboards.
- 🔄 **Inter-Pharmacy Transfer Network (Phase 7 - USP):** Automatic nearby pharmacy search when out of stock, stock reservation hold, transfer request acceptance & fulfillment.
- 🩺 **Doctor Consultation (Phase 8):** Appointment slot booking, conflict detection, digital prescription writer, teleconsultation toggle.
- 🧪 **Diagnostic Laboratories (Phase 9):** Lab test catalog, home sample collection, report upload, automated result notification listeners.
- 📊 **Enterprise Analytics (Phase 10):** Admin, Owner, Supplier dashboards with live Recharts, JPQL server-side aggregations, 5-minute `@Cacheable` layer.
- 🤖 **AI Healthcare Assistant (Phase 11):** Floating glassmorphic widget, Gemini AI integration, rule-based medical fallback mode.
- 🔔 **Enterprise Features (Phase 12):** Slide-over Notification Center, OpenPDF document engine (Invoices, GST reports, Prescriptions, Analytics summaries), Wishlists, Reviews & Ratings, Session Revocation.
- ⚙️ **Super Admin Governance (Phase 13):** Global user management (Ban/Verify/Roles), dynamic platform settings, targeted broadcast announcements, real-time JVM & system health telemetry.

---

## 🛠️ Technology Stack

| Layer | Technology |
| :--- | :--- |
| **Frontend Core** | React 19, TypeScript 6.0, Vite 8, React Router v6 |
| **UI & Styling** | Tailwind CSS v3.4, Framer Motion, Lucide Icons, Recharts |
| **Backend Core** | Java 17, Spring Boot 3.3.0, Spring Security, Spring Data JPA |
| **Document Engine**| OpenPDF 1.3.39 (Server-side PDF generation) |
| **AI Integration** | Google Gemini API (with deterministic medical fallback) |
| **Database** | PostgreSQL / H2 Database |
| **Architecture** | Feature-Based Modular Monolith, Domain-Driven Event Publisher (`@TransactionalEventListener(AFTER_COMMIT)`) |

---

## 📚 Technical Documentation Suite

All system documentation, architecture diagrams, database schemas, and user manuals are available in the [`docs/`](./docs) directory:

- 📖 [**Software Requirements Specification (SRS)**](./docs/SRS.md) – Functional & non-functional requirements across all 13 modules.
- 📐 [**Software Design Document (SDD)**](./docs/SDD.md) – System architecture, package design, and Mermaid sequence diagrams.
- 🎨 [**UI Inventory & Layout Specification**](./docs/UI_INVENTORY.md) – Complete 19-section UI blueprint, pages per role, sitemap, tables, charts, forms, and modal catalogs.
- 💎 [**UI/UX Design System Specification**](./docs/UI_DESIGN_SYSTEM.md) – Complete 30-section visual language, design tokens, color palette, typography, component specs, and screen guidelines.
- 🚀 [**Frontend UI Build Roadmap**](./docs/UI_BUILD_PLAN.md) – 17-step frontend implementation sequence, component dependency graph, folder architecture, and responsive rules.
- 📊 [**Frontend Build Progress Tracker**](./docs/UI_PROGRESS.md) – Real-time progress tracking checklist for design tokens, primitives, layouts, widgets, auth pages, and dashboards.
- 🗄️ [**Database Schema & ER Diagram**](./docs/DATABASE_SCHEMA.md) – Entity Relationship Diagram and table definitions.
- 🔌 [**API Reference Guide**](./docs/API_REFERENCE.md) – Complete REST API catalog for all `/api/v1/` endpoints.
- 🛠️ [**Deployment & Installation Guide**](./docs/DEPLOYMENT_GUIDE.md) – Setup instructions, environment configuration, and Docker deployment.
- 👤 [**User Manual**](./docs/USER_MANUAL.md) – Operational guides for Patients, Doctors, Labs, Delivery Partners, Pharmacy Owners, and Suppliers.
- 👑 [**Super Admin Manual**](./docs/ADMIN_MANUAL.md) – Administrator guide for platform governance and diagnostic telemetry.
- 🎬 [**Presentation & Demo Script**](./docs/DEMO_SCRIPT.md) – 10-minute structured presentation script and defense Q&A guide.

---

## ⚙️ Quick Start

### 1. Backend Setup
```bash
cd backend
mvn clean compile
mvn spring-boot:run
```
*Backend runs on `http://localhost:8080`*

### 2. Frontend Setup
```bash
cd frontend
npm install
npm run dev
```
*Frontend runs on `http://localhost:5173`*

---

## 🤖 AI Pair-Programming & Developer Onboarding Guide

When instructing an AI assistant to implement features or debug MediLink, adhere strictly to these architectural patterns:

### 1. Backend Architecture (`backend/`)
- **Framework**: Spring Boot 3.3.0 on Java 17.
- **Security & RBAC**: Stateless JWT auth with role hierarchy: `ROLE_PATIENT`, `ROLE_DOCTOR`, `ROLE_PHARMACY_OWNER`, `ROLE_LAB_ADMIN`, `ROLE_DELIVERY_PARTNER`, `ROLE_SUPPLIER`, `ROLE_SUPER_ADMIN`.
- **Event-Driven Architecture**: Use Spring's `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` for cross-domain side effects (e.g., when an order is created, trigger pharmacy stock reservation, dispatch push notifications, and record audit log entries).
- **Service Layer Pattern**: Keep controllers thin. All transactional boundaries belong on `@Service` classes with explicit `@Transactional(readOnly = true)` defaults and `@Transactional` on write mutations.
- **DTOs & Mappers**: Never expose JPA entities directly in HTTP responses; use explicit DTO classes located under `dto/`.

### 2. Frontend Architecture (`frontend/`)
- **Core Framework**: React 19 with TypeScript 6.0 and Vite 8.
- **Styling System**: Tailwind CSS v3.4 with custom medical palette (`#0284C7` sky blue, `#059669` emerald green, `#4F46E5` indigo).
- **Navigation & Routing**: React Router v6 with `ProtectedRoute` wrappers validating user roles against JWT payload.
- **Component Decomposition**:
  - `src/components/common/`: UI primitives (Buttons, Inputs, Badges, Modals).
  - `src/components/layout/`: Responsive Sidebar, Header, Notification Drawer.
  - `src/pages/`: Role-specific dashboards and operational views.
  - `src/services/api/`: Axios client with interceptors for automatic JWT refresh and unified error toasts.

### 3. Step-by-Step AI Extension Blueprint
- **Adding a new REST Endpoint**:
  1. Define Entity in `backend/.../model/` with JPA audit fields (`createdAt`, `updatedAt`).
  2. Create repository extending `JpaRepository<Entity, Long>`.
  3. Implement business logic inside a `@Service` class.
  4. Expose clean endpoints in a `@RestController` under `/api/v1/...`.
  5. Add corresponding TypeScript types and Axios calls in `frontend/src/services/`.
  6. Connect UI state in the corresponding React view using custom hooks.

---

## 🎯 Unfinished Features & Active Roadmap

- [ ] **Live Telehealth Consultation**: WebRTC video room integration for Doctor-Patient virtual visits.
- [ ] **Prescription OCR Pipeline**: Enhanced Tesseract / Cloud Vision text parser for handwritten doctor prescriptions.
- [ ] **Automated Stock Transfer Network**: Auto-match nearest stocked pharmacy when local inventory drops below threshold.
- [ ] **Real-time Delivery Telemetry**: WebSocket location tracking for delivery drivers on Leaflet/Mapbox.

---

## 📄 License

This project is licensed under the MIT License.
