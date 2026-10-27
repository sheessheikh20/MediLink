# MediLink – Software Requirements Specification (SRS)

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) document defines the complete functional and non-functional requirements for **MediLink**, an integrated healthcare and smart pharmacy management ecosystem.

### 1.2 Scope
MediLink unifies seven distinct stakeholder groups into a single digital platform:
1. **Patients:** Medicine discovery, appointment booking, lab testing, order tracking, wallet, AI assistant.
2. **Pharmacy Owners:** Inventory control, sales analytics, prescription review, inter-pharmacy transfers.
3. **Doctors:** Consultation schedule, patient appointment management, digital prescription writer.
4. **Diagnostic Laboratories:** Test catalog management, home collection scheduling, report uploading.
5. **Delivery Partners:** Order dispatch queue, route navigation, OTP-based delivery verification.
6. **Suppliers:** ERP purchase orders, wholesale catalog management, stock dispatching.
7. **Super Administrators:** Platform KPI monitoring, user governance, dynamic system settings, security audits.

---

## 2. Functional Requirements by Module

### Module 1: Enterprise Authentication & Security
- **FR-1.1:** System shall authenticate users via email and password returning JWT access tokens (15-min lifespan) and refresh tokens (7-day lifespan).
- **FR-1.2:** System shall support Role-Based Access Control (RBAC) across `ROLE_PATIENT`, `ROLE_DOCTOR`, `ROLE_LAB_TECH`, `ROLE_DELIVERY`, `ROLE_PHARMACY_OWNER`, `ROLE_SUPPLIER`, and `ROLE_ADMIN`.
- **FR-1.3:** System shall require 6-digit email OTP verification upon initial user registration.
- **FR-1.4:** System shall record security audit logs for all login attempts, password resets, and session revocations.

### Module 2: Pharmacy Management
- **FR-2.1:** Pharmacy owners can submit pharmacy details, license numbers, physical addresses, and operating hours.
- **FR-2.2:** System shall calculate real-time distance between user location and pharmacies using the Haversine formula.
- **FR-2.3:** Super Admins can verify or reject pending pharmacy applications.

### Module 3: Medicine Discovery & Inventory
- **FR-3.1:** System shall maintain a global catalog of OTC and prescription-required medicines.
- **FR-3.2:** Pharmacies can track inventory batches, cost prices, selling prices, quantities, and expiration dates.
- **FR-3.3:** System shall automatically trigger `InventoryLowEvent` when stock falls below the configurable threshold.

### Module 4: Prescription Intelligence
- **FR-4.1:** Patients can upload prescription document images (PNG, JPG, PDF).
- **FR-4.2:** System shall parse extracted text using OCR and run automated clinical safety rules (drug interaction, duplicate therapy, allergy warnings).
- **FR-4.3:** Pharmacists must review and approve or reject uploaded prescriptions prior to medicine fulfillment.

### Module 5: Orders, Wallet & Delivery
- **FR-5.1:** System shall support shopping cart, coupon discount applications, GST calculation (default 18%), and delivery fees.
- **FR-5.2:** Patients can pay via digital wallet balance, card, or cash on delivery (COD).
- **FR-5.3:** Delivery completion requires 4-digit customer OTP verification.

### Module 6: Supplier & Procurement ERP
- **FR-6.1:** Pharmacy owners can generate Purchase Orders (PO) to registered suppliers.
- **FR-6.2:** Suppliers can accept POs, update dispatch status, and automatically increment pharmacy inventory upon receipt.

### Module 7: Inter-Pharmacy Network (USP)
- **FR-7.1:** When a medicine is unavailable at a selected pharmacy, the system shall search nearby pharmacies within a 10km radius.
- **FR-7.2:** System shall generate an inter-pharmacy stock transfer request, holding stock for up to 4 hours.

### Module 8: Doctor Consultation
- **FR-8.1:** Patients can view doctor schedules, book appointment slots, and toggle between in-person and teleconsultation.
- **FR-8.2:** Doctors can manage appointments and generate digital prescriptions.

### Module 9: Laboratory Diagnostics
- **FR-9.1:** Patients can book lab tests and request home sample collection.
- **FR-9.2:** Lab technicians can upload PDF lab reports, triggering instant notification alerts to patients.

### Module 10: Enterprise Analytics
- **FR-10.1:** System shall aggregate monthly revenue, order volume, user growth, and top-selling medicines.
- **FR-10.2:** Analytics endpoints shall cache results for 5 minutes (`@Cacheable`).

### Module 11: AI Healthcare Assistant
- **FR-11.1:** System shall provide a floating AI chat widget supporting General Health and Medicine Information modes.
- **FR-11.2:** System shall append mandatory medical disclaimers to all AI responses.

### Module 12: Enterprise Features
- **FR-12.1:** System shall provide a slide-over Notification Center with unread counter badges.
- **FR-12.2:** System shall generate PDF invoices, GST compliance reports, inventory status reports, and prescription summaries using OpenPDF.

### Module 13: Super Admin & Platform Management
- **FR-13.1:** Admins can manage user accounts (suspend, ban, verify, update roles, reset passwords).
- **FR-13.2:** Admins can edit dynamic platform configuration settings (GST rate, delivery charges, timeouts).
- **FR-13.3:** System shall display real-time telemetry (JVM heap, CPU load, active threads, DB connections).

---

## 3. Non-Functional Requirements (NFRs)

### 3.1 Performance
- **NFR-1.1:** API response time shall be under 200ms for 95% of requests under standard load.
- **NFR-1.2:** Analytics aggregation queries shall respond within 500ms using `@Cacheable`.

### 3.2 Security
- **NFR-2.1:** Passwords shall be encrypted using BCrypt (`strength = 10`).
- **NFR-2.2:** All sensitive endpoints shall enforce JWT Bearer Token authorization.

### 3.3 Reliability & Availability
- **NFR-3.1:** System target availability is 99.9% uptime.
- **NFR-3.2:** Database transactions shall conform strictly to ACID properties.
