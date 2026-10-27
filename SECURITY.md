# MediLink Security Policy & Architecture

## 1. Security Architecture Summary

MediLink enforces enterprise-grade security practices across all layers:

- **Authentication:** Stateless JSON Web Tokens (JWT) with 15-minute access tokens and 7-day refresh tokens stored securely.
- **Password Protection:** BCrypt hashing (`strength = 10`) for all stored user passwords.
- **Authorization:** Role-Based Access Control (RBAC) enforced via `@EnableMethodSecurity` and `@PreAuthorize` across 9 roles (`PATIENT`, `DOCTOR`, `LAB_TECH`, `DELIVERY`, `PHARMACY_OWNER`, `SUPPLIER`, `ADMIN`, etc.).
- **Data Isolation:** Dynamic tenant isolation for pharmacy inventory, doctor appointments, and lab reports.
- **Audit Center:** All user authentication attempts, pharmacy verifications, and session revocations are recorded in `audit_logs`.

---

## 2. Reporting a Vulnerability

If you discover a potential security vulnerability within MediLink, please notify the security maintainers immediately:

- **Email:** `security@medilink.com`
- **Response SLA:** Vulnerability reports are acknowledged within 24 hours.
