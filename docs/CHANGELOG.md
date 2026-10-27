# MediLink Changelog

All notable changes to the MediLink project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [v1.0.0] - 2026-07-25 - Final Stable Enterprise Release

### Added
- **Final Release Package (v1.0.0):** Expanded backend automated unit test suite (14 JUnit 5 / Mockito tests), Postman collection & environment configuration files ([postman/](file:///c:/Users/Win11/Desktop/MediLink/postman/)), security policy ([SECURITY.md](file:///c:/Users/Win11/Desktop/MediLink/SECURITY.md)), contribution guidelines ([CONTRIBUTING.md](file:///c:/Users/Win11/Desktop/MediLink/CONTRIBUTING.md)), and Code of Conduct.
- **Enterprise Authentication & Security (Phase 1):** JWT authentication, refresh token rotation, RBAC (9 roles), email OTP verification, password reset, security audit logging.
- **Pharmacy Management (Phase 2):** Pharmacy registration, license verification, operating hours, holiday calendar, Haversine formula nearby store search.
- **Medicine Discovery & Inventory Engine (Phase 3):** Global medicine catalog, batch tracking, expiry date management, low-stock threshold triggers, generic alternative recommendations, QR pickup holds.
- **Prescription Intelligence (Phase 4):** Prescription file upload, OCR text parsing engine, AI clinical safety rules (drug-drug interaction check, contraindication check, duplicate therapy check), pharmacist approval workflow.
- **Commerce & Order Lifecycle (Phase 5):** Cart, digital wallet, coupon codes, GST calculation (18%), flat delivery fees, COD/Online payments, 4-digit OTP delivery verification, real-time order tracking.
- **Supplier & Procurement ERP (Phase 6):** Purchase Order (PO) generation, stock receiving, wholesale supplier catalog, procurement management.
- **Inter-Pharmacy Transfer Network (Phase 7 - USP):** Automatic nearby pharmacy search when out-of-stock, 4-hour inventory reservation hold, transfer request confirmation flow.
- **Doctor Consultation Module (Phase 8):** Appointment slot booking, conflict detection, teleconsultation toggle, digital prescription writer.
- **Diagnostic Laboratories (Phase 9):** Lab test catalog, home sample collection scheduling, PDF report upload, event-driven notification listeners.
- **Enterprise Analytics (Phase 10):** Admin, Pharmacy Owner, and Supplier analytics dashboards with live Recharts integration, server-side JPQL aggregations, and 5-minute `@Cacheable` layer.
- **AI Healthcare Assistant (Phase 11):** Floating glassmorphic chat widget, Google Gemini AI integration, rule-based medical fallback engine.
- **Enterprise Features (Phase 12):** Slide-over Notification Center with unread badge counter, OpenPDF server-side document engine (Invoices, GST reports, Prescriptions, Analytics summaries), Wishlists, Reviews & Ratings, Session Revocation.
- **Super Admin Governance (Phase 13):** Global user governance (Ban/Unban, Verification, Role edit), dynamic platform configuration (`SystemConfig`), targeted broadcast announcements (`Announcement`), real-time JVM & diagnostic telemetry.
- **Database & Release Suite (Phase R1):** Production SQL schema (`schema.sql`), comprehensive 150+ medicine seed dataset (`seed_data.sql`), Spring Boot auto-initializer (`DataInitializer.java`), full documentation suite (`docs/`).

### Changed
- Migrated direct service-to-service calls to event-driven Domain Events (`OrderPlacedEvent`, `LabBookingCreatedEvent`, `LabReportUploadedEvent`, `TransferRequestedEvent`, `InventoryLowEvent`).
- Standardized all REST endpoints under versioned `/api/v1/` routes returning unified `ApiResponse<T>` response wrappers.
- Configured property-driven schedulers for inventory hold expiry, OTP expiration, unpaid order cleanup, and transfer timeout.

### Fixed
- Fixed TypeScript compilation warnings and unused variable imports across dashboard screens.
- Fixed JWT refresh token rotation handling on expired session 401 interceptors.
- Fixed OpenPDF document generation stream headers for inline download.
