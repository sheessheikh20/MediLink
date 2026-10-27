# MediLink – Super Admin Console Manual

## 1. Overview
The Super Admin Console (`AdminDashboard.tsx`) provides high-level platform governance, real-time diagnostic monitoring, dynamic configuration management, and audit log inspection.

---

## 2. Super Admin Console Modules

### 2.1 Analytics & KPI Monitor
- **Real-Time KPIs:** Platform Gross Revenue, Total Active Users, Verified Pharmacies, Completed Orders.
- **Visual Analytics:** Interactive Recharts charts for monthly revenue growth, order volume trends, and user registration velocity.
- **Executive Exports:** Click **Executive Summary PDF** to download OpenPDF report.

### 2.2 Pharmacy License Verification
- Review pending pharmacy registration submissions.
- Verify state drug license numbers and physical locations.
- Click **Verify & Approve** to activate store on the platform.

### 2.3 User Governance Center
- View full system user catalog across all roles (`PATIENT`, `DOCTOR`, `LAB_TECH`, `DELIVERY`, `PHARMACY_OWNER`, `SUPPLIER`, `ADMIN`).
- **Suspend / Ban:** Click **Suspend / Ban** to lock out compromised or non-compliant user accounts instantly.
- **Verification Override:** Manually toggle user email verification status.

### 2.4 Dynamic System Configuration
- Edit platform-wide operational settings without restarting application:
  - `GST_RATE_PERCENT` (Default: 18.0%)
  - `DELIVERY_CHARGE_DEFAULT` (Default: $5.00)
  - `RESERVATION_TIMEOUT_MINUTES` (Default: 30 mins)
  - `OTP_EXPIRY_MINUTES` (Default: 10 mins)
  - `LOW_STOCK_THRESHOLD` (Default: 15 units)
  - `TRANSFER_EXPIRY_HOURS` (Default: 4 hours)

### 2.5 Broadcast Announcements
- Create platform-wide announcements targeted by role (`ALL`, `PATIENT`, `DOCTOR`, `PHARMACY_OWNER`).
- Notice Types: `INFO`, `WARNING`, `MEDICINE RECALL`, `MAINTENANCE`.
- Announcements display at top of header banner across client screens.

### 2.6 System Diagnostic Telemetry
- Monitor real-time JVM Heap memory usage (Used MB, Max MB, Heap % usage).
- Active thread telemetry (Live, Peak, Daemon counts).
- OS CPU load average and system uptime.
- AI Assistant latency (avg ms) and fallback rate.

### 2.7 Security Audit Center
- Stream live security audit logs (User logons, IP addresses, user agents, pharmacy verifications).
- Revoke active JWT refresh tokens remotely.
