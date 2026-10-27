# MediLink – 10-Minute Presentation & Viva Demo Script

## 1. Demo Agenda (10-Minute Presentation)

| Time | Segment | Focus Area |
| :--- | :--- | :--- |
| **0:00 - 1:30** | Introduction & Problem Statement | Fragmentation in healthcare & pharmacy inventory |
| **1:30 - 3:30** | Patient Flow & AI Prescription Intelligence | Search, OCR upload, AI drug interaction check, Checkout |
| **3:30 - 5:30** | USP: Inter-Pharmacy Transfer Network | Out-of-stock resolution, nearby Haversine search, stock hold |
| **5:30 - 7:00** | Clinical Ecosystem (Doctor & Lab) | Doctor prescription writer, lab report upload & event notifications |
| **7:00 - 8:30** | Super Admin Console & Telemetry | User governance, PDF reports, system health, dynamic config |
| **8:30 - 10:00**| Architecture Defense & Q&A | Event-driven decoupled architecture, security, scaling |

---

## 2. Step-by-Step Live Demonstration Walkthrough

### Step 1: Patient Medicine Discovery & Cart
1. Open Patient Dashboard.
2. Search for "Amoxicillin 500mg".
3. Show nearby pharmacy pricing comparison and generic alternative recommendation.
4. Add to cart.

### Step 2: Prescription Intelligence (OCR + AI Safety Rules)
1. Upload sample prescription document.
2. Demonstrate instant OCR extraction text.
3. Show AI clinical safety engine output:
   - **Interaction Warning:** Flagged co-prescription with blood thinner.
   - **Status:** Marked `PENDING_REVIEW` for pharmacist validation.

### Step 3: Inter-Pharmacy Network Transfer (Platform USP)
1. Select an out-of-stock specialty medicine.
2. Click **Find Nearby Pharmacies**.
3. System executes Haversine distance search (< 10km) and finds neighboring pharmacy with stock.
4. Click **Request Inter-Pharmacy Transfer**.
5. System reserves inventory and dispatches transfer notification.

### Step 4: Doctor & Lab Workflows
1. Log in as Doctor -> View appointment schedule -> Write Digital Prescription.
2. Log in as Lab Tech -> Select booking -> Upload diagnostic PDF report -> Show instant Notification Center alert on Patient screen.

### Step 5: Super Admin Console & PDF Reports
1. Log in as Super Admin (`admin@medilink.com`).
2. Demonstrate **System Health Telemetry** (JVM Heap memory, CPU load, live threads).
3. Demonstrate **Dynamic Platform Config** (updating GST % or delivery charges on the fly).
4. Download **Executive Summary PDF** and **GST Compliance PDF**.

---

## 3. Viva Defense Technical Q&A Guide

### Q1: How does MediLink handle decoupled module communication?
> **Answer:** MediLink uses an event-driven architecture using `EventPublisher` and Spring's `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`. Service layers publish typed domain events (e.g. `OrderPlacedEvent`, `LabReportUploadedEvent`), which are processed AFTER database transactions commit. This guarantees no orphan notifications or premature side-effects if a transaction rolls back.

### Q2: How does the Inter-Pharmacy Transfer Network determine nearby stores?
> **Answer:** We implement the Haversine formula directly in Java (`HaversineUtil`) and repository queries to calculate spherical distance between the patient/origin pharmacy coordinates (latitude, longitude) and nearby stores within a 10km radius.

### Q3: How is security and token lifecycle managed?
> **Answer:** We enforce JWT Bearer authentication with short-lived 15-minute access tokens and 7-day refresh tokens stored in database with automatic rotation. Unauthenticated or expired requests trigger 401 handling in frontend `apiFetch`, which transparently attempts token renewal via `/api/v1/auth/refresh`.
