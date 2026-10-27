# MediLink – REST API Reference Guide

All API endpoints are versioned under the `/api/v1/` prefix and return a standard `ApiResponse<T>` wrapper object:

```json
{
  "status": 200,
  "message": "Operation completed successfully",
  "data": { ... }
}
```

---

## 1. Authentication & User Endpoints (`/api/v1/auth`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register new user account |
| `POST` | `/api/v1/auth/login` | Public | Authenticate user & return JWT tokens |
| `POST` | `/api/v1/auth/verify-otp` | Public | Validate 6-digit email OTP |
| `POST` | `/api/v1/auth/refresh` | Public | Refresh expired JWT access token |
| `POST` | `/api/v1/auth/forgot-password` | Public | Request password reset OTP |
| `POST` | `/api/v1/auth/reset-password` | Public | Reset password with OTP |
| `GET` | `/api/v1/auth/me` | Authenticated | Retrieve current user profile |

---

## 2. Pharmacy Management Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/pharmacies/register` | Pharmacy Owner | Register a new pharmacy |
| `GET` | `/pharmacies/nearby` | Public | Haversine distance search for nearby pharmacies |
| `GET` | `/pharmacies/unverified` | Admin | List pending pharmacy approvals |
| `POST` | `/pharmacies/{id}/verify` | Admin | Approve pharmacy license |

---

## 3. Medicine & Inventory Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/medicines` | Public | Search medicine catalog |
| `GET` | `/api/v1/medicines/category/{cat}` | Public | Filter medicines by category |
| `GET` | `/api/v1/inventory/pharmacy/{id}` | Public / Owner | Retrieve pharmacy inventory items |
| `POST` | `/api/v1/inventory` | Pharmacy Owner | Add or update inventory stock batch |

---

## 4. Prescription Intelligence Endpoints (`/api/v1/prescriptions`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/prescriptions/upload` | Patient | Upload prescription for OCR & AI analysis |
| `GET` | `/api/v1/prescriptions/patient` | Patient | Get patient's prescription history |
| `PUT` | `/api/v1/prescriptions/{id}/approve` | Pharmacy Owner | Approve prescription for fulfillment |

---

## 5. Orders, Wallet & Delivery Endpoints (`/api/v1/orders`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/orders/checkout` | Patient | Checkout cart and create order |
| `GET` | `/api/v1/orders/my-orders` | Patient | Get patient order history |
| `PUT` | `/api/v1/orders/{id}/verify-delivery` | Delivery Partner | Complete delivery with customer OTP |
| `GET` | `/api/v1/wallet/balance` | Patient | Get current digital wallet balance |

---

## 6. Inter-Pharmacy Stock Transfer Endpoints (`/api/v1/transfers`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/transfers/request` | Patient / Owner | Initiate inter-pharmacy transfer |
| `PUT` | `/api/v1/transfers/{id}/accept` | Fulfillment Owner | Accept stock transfer request |
| `GET` | `/api/v1/transfers/my-pharmacy` | Pharmacy Owner | List transfer requests |

---

## 7. Doctor Consultation Endpoints (`/api/v1/doctor`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/doctor/appointments` | Doctor | Get doctor appointment schedule |
| `POST` | `/api/v1/doctor/appointments/book` | Patient | Book consultation slot |
| `POST` | `/api/v1/doctor/prescriptions` | Doctor | Write digital prescription |

---

## 8. Diagnostic Laboratory Endpoints (`/api/v1/labs`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/labs` | Public | List diagnostic labs and tests |
| `POST` | `/api/v1/labs/bookings` | Patient | Book lab test |
| `POST` | `/api/v1/labs/reports/upload` | Lab Technician | Upload diagnostic PDF report |

---

## 9. Notification Center Endpoints (`/api/v1/notifications`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/notifications` | Authenticated | Fetch user notification stream |
| `GET` | `/api/v1/notifications/unread-count` | Authenticated | Get unread badge counter |
| `PUT` | `/api/v1/notifications/mark-all-read` | Authenticated | Mark all notifications as read |
| `PUT` | `/api/v1/notifications/{id}/read` | Authenticated | Mark single notification read |

---

## 10. OpenPDF Document Export Endpoints (`/api/v1/reports`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/reports/invoice/{orderId}` | Patient / Admin | Download Tax Invoice PDF |
| `GET` | `/api/v1/reports/inventory/{pharmacyId}`| Pharmacy Owner | Download Inventory Report PDF |
| `GET` | `/api/v1/reports/prescription/{id}` | Patient / Doctor | Download Digital Prescription PDF |
| `GET` | `/api/v1/reports/gst` | Admin / Owner | Download GST Compliance PDF |
| `GET` | `/api/v1/reports/analytics` | Admin | Download Executive Summary PDF |

---

## 11. Super Admin & Platform Endpoints (`/api/v1/admin`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/admin/platform/kpis` | Admin | Retrieve platform overall KPIs |
| `GET` | `/api/v1/admin/users` | Admin | List all system users |
| `PUT` | `/api/v1/admin/users/{id}/ban` | Admin | Suspend or ban user account |
| `GET` | `/api/v1/admin/config` | Admin | List dynamic platform settings |
| `PUT` | `/api/v1/admin/config/{key}` | Admin | Update dynamic config setting |
| `GET` | `/api/v1/admin/system/health` | Admin | Real-time JVM & telemetry metrics |
| `GET` | `/api/v1/admin/audit/logs` | Admin | Stream security audit logs |
