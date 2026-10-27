# MediLink – Complete UI Inventory & Application Structure Document

This document provides a comprehensive blueprint of every user interface, layout component, modal, drawer, navigation tree, form, chart, and table in **MediLink v1.0.0**. It serves as the authoritative UI inventory for design systems, component libraries, and frontend architecture.

---

## 1. Total Number of Pages

MediLink comprises **13 Main Application Views & Dashboards**:

| # | Page Name | Route / Path | Access Role |
| :-: | :--- | :--- | :--- |
| 1 | **Landing Page** | `/` | Public (Guest) |
| 2 | **Login Page** | `/login` | Public (Guest) |
| 3 | **Registration Page** | `/register` | Public (Guest) |
| 4 | **Email OTP Verification Page** | `/verify-email` | Public / Pending Verification |
| 5 | **Forgot & Reset Password Page** | `/forgot-password` | Public |
| 6 | **Patient Dashboard & Health Hub** | `/patient/dashboard` | `PATIENT` |
| 7 | **Pharmacy Owner Dashboard & ERP** | `/owner/dashboard` | `OWNER` |
| 8 | **Doctor Consultation Dashboard** | `/doctor/dashboard` | `DOCTOR` |
| 9 | **Diagnostic Laboratory Dashboard**| `/lab/dashboard` | `LAB_TECHNICIAN` |
| 10| **Wholesale Supplier ERP Dashboard**| `/supplier/dashboard` | `SUPPLIER` |
| 11| **Delivery Partner Logistics Dashboard**| `/delivery/dashboard` | `DELIVERY_PARTNER` |
| 12| **Super Admin Platform Console** | `/admin/dashboard` | `ADMIN`, `SUPER_ADMIN` |
| 13| **Unauthorized Access Page (403)** | `/unauthorized` | All Users |

**Total Unique Page Views:** 13

---

## 2. Pages Per Role

### Guest / Public User (Unauthenticated)
1. Landing Page (`/`)
2. Login Page (`/login`)
3. Registration Page (`/register`)
4. Email OTP Verification Page (`/verify-email`)
5. Forgot / Reset Password Page (`/forgot-password`)
6. Unauthorized Error View (`/unauthorized`)

### Patient (`ROLE_PATIENT`)
1. Patient Dashboard & Commerce Hub (`/patient/dashboard`)
   - *Tabs/Views:* Medicine Search, Cart & Wallet, Prescription AI OCR, Doctor Appointments, Lab Bookings, Inter-Pharmacy Transfers, Order Tracking, Wishlist & Reviews, Settings.

### Pharmacy Owner (`ROLE_OWNER`)
1. Pharmacy Owner Dashboard & ERP (`/owner/dashboard`)
   - *Tabs/Views:* Overview KPIs, Inventory Management, Inter-Pharmacy Stock Transfer Network, Prescription Approvals, Supplier Purchase Orders (PO), Store Settings & Business Hours.

### Doctor (`ROLE_DOCTOR`)
1. Doctor Consultation Dashboard (`/doctor/dashboard`)
   - *Tabs/Views:* Schedule & Appointments, E-Prescription Writer, Patient Medical History.

### Diagnostic Laboratory (`ROLE_LAB_TECHNICIAN`)
1. Laboratory Dashboard (`/lab/dashboard`)
   - *Tabs/Views:* Diagnostic Test Catalog, Home Collection Schedule, Report PDF Upload.

### Wholesale Supplier (`ROLE_SUPPLIER`)
1. Supplier ERP Dashboard (`/supplier/dashboard`)
   - *Tabs/Views:* Product Catalog, Purchase Orders (PO Queue), Dispatch & Invoicing.

### Delivery Partner (`ROLE_DELIVERY_PARTNER`)
1. Logistics & Delivery Dashboard (`/delivery/dashboard`)
   - *Tabs/Views:* Active Deliveries, Navigation & Route Info, OTP Customer Verification.

### Super Administrator (`ROLE_ADMIN`, `ROLE_SUPER_ADMIN`)
1. Super Admin Platform Console (`/admin/dashboard`)
   - *Tabs/Views:* Platform Analytics, Pharmacy Approvals, User Governance, Dynamic System Config, Broadcast Announcements, Diagnostic Telemetry, Security Audit Logs.

---

## 3. Page Descriptions

### 3.1 Landing Page (`/`)
- **Purpose:** Public marketing homepage showcasing platform capabilities, pharmacy locator preview, teleconsultation benefits, and AI assistant demo.
- **Access:** Public (All users).
- **Main Actions:** Navigate to Login/Register, search nearby pharmacies, launch preview AI chat, view featured medicines.
- **APIs Used:** `GET /pharmacies/nearby`, `GET /api/v1/medicines`.
- **Entities Involved:** `Pharmacy`, `Medicine`.

### 3.2 Login Page (`/login`)
- **Purpose:** User authentication portal supporting email/password credential submission and role-based redirect.
- **Access:** Unauthenticated users.
- **Main Actions:** Submit credentials, toggle "Remember Me", navigate to Forgot Password or Registration.
- **APIs Used:** `POST /api/v1/auth/login`.
- **Entities Involved:** `User`, `RefreshToken`, `AuditLog`.

### 3.3 Registration Page (`/register`)
- **Purpose:** Multi-role onboarding portal for Patients, Pharmacy Owners, Doctors, Labs, Suppliers, and Delivery Partners.
- **Access:** Unauthenticated users.
- **Main Actions:** Select role, input contact details, input professional license details (for Owners/Doctors/Labs), submit for OTP verification.
- **APIs Used:** `POST /api/v1/auth/register`.
- **Entities Involved:** `User`, `Pharmacy`, `VerificationOtp`.

### 3.4 Email OTP Verification Page (`/verify-email`)
- **Purpose:** 6-digit email OTP verification screen to activate user accounts.
- **Access:** Users with pending verification.
- **Main Actions:** Input 6-digit OTP code, trigger resend OTP timer.
- **APIs Used:** `POST /api/v1/auth/verify-otp`, `POST /api/v1/auth/resend-otp`.
- **Entities Involved:** `User`, `VerificationOtp`.

### 3.5 Forgot & Reset Password Page (`/forgot-password`)
- **Purpose:** Account recovery portal for resetting lost credentials via email OTP.
- **Access:** Public.
- **Main Actions:** Request password reset OTP, enter OTP, submit new password with strength validation.
- **APIs Used:** `POST /api/v1/auth/forgot-password`, `POST /api/v1/auth/reset-password`.
- **Entities Involved:** `User`, `VerificationOtp`, `AuditLog`.

### 3.6 Patient Dashboard (`/patient/dashboard`)
- **Purpose:** Central health and commerce hub for patients to search medicines, place orders, consult doctors, book lab tests, and track health history.
- **Access:** `ROLE_PATIENT`.
- **Main Actions:** Search medicines, add to cart, upload prescription for AI screening, pay via wallet/COD, book doctor appointments, view lab reports, submit reviews.
- **APIs Used:** `/api/v1/medicines`, `/api/v1/orders/checkout`, `/api/v1/prescriptions/upload`, `/api/v1/doctor/appointments/book`, `/api/v1/labs/bookings`, `/api/v1/wallet/balance`, `/api/v1/reports/invoice/{id}`.
- **Entities Involved:** `User`, `Medicine`, `Order`, `OrderItem`, `Prescription`, `Appointment`, `LabBooking`, `UserWallet`, `Review`, `Wishlist`.

### 3.7 Pharmacy Owner Dashboard (`/owner/dashboard`)
- **Purpose:** Comprehensive pharmacy ERP for managing inventory batches, approving prescriptions, processing inter-pharmacy transfers, and ordering supplier stock.
- **Access:** `ROLE_OWNER`.
- **Main Actions:** Add inventory stock batches, set price/expiry, review prescription OCR uploads, accept/reject inter-pharmacy transfer holds, create supplier POs, view sales analytics.
- **APIs Used:** `/api/v1/inventory`, `/api/v1/transfers/my-pharmacy`, `/api/v1/prescriptions/{id}/approve`, `/api/v1/suppliers/orders`, `/api/v1/reports/inventory/{id}`.
- **Entities Involved:** `Pharmacy`, `Inventory`, `MedicineTransferRequest`, `Prescription`, `PurchaseOrder`, `AuditLog`.

### 3.8 Doctor Consultation Dashboard (`/doctor/dashboard`)
- **Purpose:** Clinical workspace for doctors to manage appointment queues, conduct consultations, and issue digital prescriptions.
- **Access:** `ROLE_DOCTOR`.
- **Main Actions:** View daily appointment schedule, update appointment status (In-Progress / Completed), write digital prescriptions, attach medical notes.
- **APIs Used:** `/api/v1/doctor/appointments`, `/api/v1/doctor/prescriptions`, `/api/v1/reports/prescription/{id}`.
- **Entities Involved:** `User`, `Appointment`, `Prescription`, `PrescriptionItem`.

### 3.9 Diagnostic Laboratory Dashboard (`/lab/dashboard`)
- **Purpose:** Laboratory management console for updating test offerings, dispatching home sample collectors, and uploading PDF lab reports.
- **Access:** `ROLE_LAB_TECHNICIAN`.
- **Main Actions:** Manage lab test catalog, assign sample collection status, upload PDF diagnostic report files.
- **APIs Used:** `/api/v1/labs/bookings`, `/api/v1/labs/reports/upload`.
- **Entities Involved:** `Lab`, `LabTest`, `LabBooking`, `LabReport`, `Notification`.

### 3.10 Wholesale Supplier ERP Dashboard (`/supplier/dashboard`)
- **Purpose:** Wholesale inventory and procurement portal for suppliers to manage B2B catalogs and fulfill pharmacy purchase orders.
- **Access:** `ROLE_SUPPLIER`.
- **Main Actions:** Add wholesale products, review incoming pharmacy purchase orders, accept POs, update dispatch tracking.
- **APIs Used:** `/api/v1/suppliers/products`, `/api/v1/suppliers/orders`.
- **Entities Involved:** `Supplier`, `SupplierProduct`, `PurchaseOrder`, `PurchaseOrderItem`.

### 3.11 Delivery Partner Logistics Dashboard (`/delivery/dashboard`)
- **Purpose:** On-demand delivery dispatch console for driver navigation, order pickup confirmation, and OTP customer handover.
- **Access:** `ROLE_DELIVERY_PARTNER`.
- **Main Actions:** View assigned delivery queue, view customer address/map coordinates, verify customer 4-digit OTP upon delivery.
- **APIs Used:** `/api/v1/orders/delivery-queue`, `/api/v1/orders/{id}/verify-delivery`.
- **Entities Involved:** `Order`, `User`, `Pharmacy`.

### 3.12 Super Admin Platform Console (`/admin/dashboard`)
- **Purpose:** Executive platform governance dashboard for user administration, system configuration, broadcast announcements, health telemetry, and security audits.
- **Access:** `ROLE_ADMIN`, `ROLE_SUPER_ADMIN`.
- **Main Actions:** Ban/unban users, verify pharmacy licenses, edit dynamic configs (GST %, delivery fees), publish broadcast announcements, monitor JVM telemetry, export executive PDF reports.
- **APIs Used:** `/api/v1/admin/platform/kpis`, `/api/v1/admin/users`, `/api/v1/admin/config`, `/api/v1/admin/system/health`, `/api/v1/admin/audit/logs`, `/api/v1/reports/analytics`.
- **Entities Involved:** `User`, `Pharmacy`, `SystemConfig`, `Announcement`, `AuditLog`.

### 3.13 Unauthorized Access View (`/unauthorized`)
- **Purpose:** 403 error page displayed when a user attempts to access a route restricted to other roles.
- **Access:** Authenticated users navigating to restricted routes.
- **Main Actions:** Return to designated dashboard or log out.
- **APIs Used:** None.
- **Entities Involved:** None.

---

## 4. Sections Inside Every Page

### 4.1 Landing Page
- Header Navbar (Logo, Nav Links, Login/Register buttons)
- Hero Banner (Call-to-Action, Search Input, Quick Category Pills)
- Nearby Pharmacies Locator Section (Haversine Distance Filter & Map Preview)
- Prescription AI Feature Highlights (OCR, Drug Interaction Scanner)
- Teleconsultation & Lab Testing Showcase
- Live Platform Statistics Counter
- Testimonials & Trust Badges Section
- Footer (System Links, Support Email, Copyright)

### 4.2 Patient Dashboard
- Broadcast Announcement Banner (Top)
- Dashboard Header (User Greeting, Quick Wallet Balance, Cart Badge, Notification Trigger)
- Quick Stats Matrix (Active Orders, Booked Appointments, Pending Prescriptions, Wallet Balance)
- Medicine Search & Discovery Engine (Search Bar, Category Filters, Price Comparison Grid)
- Prescription Upload & AI Screening Scanner Section
- Doctor Teleconsultation Booking Module (Specialty Filters, Doctor Cards, Slot Picker)
- Diagnostic Lab Booking Module (Lab Test Cards, Home Sample Toggle)
- Inter-Pharmacy Stock Transfer Finder (Nearby Store Inventory Search)
- Order History & Live Tracking Section (Status Stepper, Delivery OTP Display)
- Digital Wallet & Transaction History Ledger
- Wishlist & Favourite Pharmacies Manager
- Customer Reviews & Ratings Modal

### 4.3 Pharmacy Owner Dashboard
- Announcement Banner
- Owner Header (Store License Status, Low Stock Alert Badge, Notification Trigger)
- Executive Sales & Inventory KPI Cards (Monthly Revenue, Low Stock Count, Pending Transfers, Pending Prescriptions)
- Revenue & Order Volume Analytics Charts (Recharts Bar & Line Charts)
- Inventory Management Table (Batch Number, Selling Price, Cost Price, Expiry Date, Stock Gauge, Actions)
- Inter-Pharmacy Transfer Requests Queue (Accept / Hold / Dispatch Controls)
- Uploaded Prescription Approval Center (OCR Extracted Text View, Clinical Safety Warning Alerts, Approve/Reject Actions)
- Supplier Procurement Module (Create Purchase Order, Wholesale Catalog Grid)
- Store Settings & Operating Hours Configurator

### 4.4 Doctor Consultation Dashboard
- Doctor Header (Specialty Badge, Active Status Toggle, Notification Trigger)
- Consultation Stats Cards (Today's Appointments, Completed Consultations, Pending Prescriptions)
- Appointment Calendar & Slot Schedule Grid
- Patient Queue Table (Patient Name, Time Slot, Mode [In-Person / Video], Status, Actions)
- Digital E-Prescription Writer Modal (Medicine Auto-complete, Strength, Dosage Frequency, Duration, Clinical Notes)

### 4.5 Diagnostic Laboratory Dashboard
- Lab Header (Lab Verification Badge, Pending Reports Count)
- Diagnostic Overview Cards (Pending Home Collections, Completed Reports, Available Tests)
- Diagnostic Test Catalog Manager (Test Name, Price, Fasting Required Toggle, Sample Type)
- Patient Test Bookings Table (Patient Details, Test Package, Sample Collection Address, Collector Status)
- Report PDF Uploader Modal (Drag-and-Drop PDF Upload, Diagnostic Summary Input)

### 4.6 Wholesale Supplier ERP Dashboard
- Supplier Header (Company Name, Active Purchase Orders Counter)
- Business KPI Cards (Total PO Revenue, Pending Fulfillments, Active Retailer Network)
- Wholesale Product Catalog Table (Product Name, Unit Price, Minimum Order Quantity, Bulk Discount)
- Incoming Pharmacy Purchase Orders Queue (PO Number, Pharmacy Details, Total Cost, Status Controls)

### 4.7 Delivery Partner Logistics Dashboard
- Delivery Agent Header (Online/Offline Toggle, Active Deliveries Counter)
- Daily Logistics Summary Cards (Completed Deliveries, Total Earnings, Pending Pickups)
- Active Delivery Assignments List (Order ID, Pickup Pharmacy Address, Customer Delivery Address, Distance)
- Customer Handover & OTP Verification Modal (4-Digit OTP Input, Payment Status Toggle)

### 4.8 Super Admin Platform Console
- Super Admin Top Header (System Health Telemetry Indicator, Global Alerts)
- Platform KPI Metrics Matrix (Total Users, Total Pharmacies, Gross Platform GMV, AI Requests)
- Platform Analytics Charts (Monthly User Growth, GMV Breakdown, Top Medicines)
- Pharmacy License Approval Table (License Number, Owner Info, Address Coordinates, Verify/Reject Actions)
- User Governance & Account Management Table (Name, Role, Status, Ban/Unban Toggle, Verification Override, Role Editor)
- Dynamic System Configuration Form (GST %, Flat Delivery Fee, Reservation Timeout, Low Stock Threshold)
- Broadcast Announcement Publisher Form (Title, Content, Severity Level, Target Role)
- System Diagnostic Telemetry Panel (JVM Heap Memory %, Active Threads, CPU Load, AI Token Usage)
- Security Audit Log Stream Table (Timestamp, User, Action, IP Address, Device Info)

---

## 5. Components Required (Reusable UI Component Library)

### Core UI Primitives
- **Button:** Primary, Secondary, Danger, Success, Ghost, Loading State.
- **Input / TextField:** Text, Number, Password (with toggle), Email, Search (with icon), DatePicker.
- **Select / Dropdown:** Single Select, Searchable Multi-Select, Role Filter.
- **Card:** Standard Container, Stat KPI Card, Glassmorphic Card, Bordered Card.
- **Badge:** Status Indicator (Success, Warning, Danger, Info), Role Pill, Prescription Required Tag.
- **Avatar:** User Profile Picture, Doctor Avatar, Lab Logo.
- **Modal / Dialog:** Standard Centered Dialog, Confirmation Alert Dialog, Scrollable Detail Modal.
- **Drawer:** Slide-Over Right Notification Center, Mobile Sidebar Drawer.
- **Tabs:** Horizontal Line Tabs, Pill Tabs.
- **Table / DataGrid:** Sortable Headers, Filter Rows, Pagination Bar, Bulk Select.
- **Toast Notifications:** Floating Alert Toast (Success, Error, Warning, Info).
- **Spinner / Loader:** Circular Spinner, Skeleton Shimmer Loader, Progress Bar.

### Specialized Domain Components
- **NotificationDrawer:** Slide-over notification panel with unread badge counter and mark-as-read triggers.
- **AnnouncementBanner:** Top sticky notification bar for platform broadcast notices.
- **AiChatWidget:** Floating glassmorphic AI assistant chat drawer supporting General Health and Medicine Info modes.
- **MedicineCard:** Grid item displaying medicine photo, generic name, dosage, price, stock indicator, and Add to Cart button.
- **DoctorCard:** Card displaying doctor specialty, rating, experience, consultation fee, and Slot Picker.
- **LabTestCard:** Card showing lab test parameters, sample collection type, turnaround time, and Book Test trigger.
- **OrderTrackerStepper:** Horizontal 5-step progress bar (`PENDING` -> `CONFIRMED` -> `PREPARING` -> `OUT_FOR_DELIVERY` -> `DELIVERED`).
- **PdfReportViewer:** Embedded PDF preview modal for OpenPDF Tax Invoices, Prescriptions, and Lab Reports.

---

## 6. Navigation Flow

```
[ Unauthenticated User ]
       │
       ├── Landing Page (/)
       │      ├── Search Nearby Pharmacies
       │      └── AI Preview Chat
       ├── Login (/login)
       └── Register (/register)
              └── Verify OTP (/verify-email)
                       │
             [ Authentication Check ]
                       │
     ┌─────────────────┼─────────────────┬─────────────────┬─────────────────┐
     ▼                 ▼                 ▼                 ▼                 ▼
[ Patient ]       [ Owner ]         [ Doctor ]         [ Lab ]          [ Admin ]
     │                 │                 │                 │                 │
     ├─ Dashboard      ├─ Dashboard      ├─ Dashboard      ├─ Dashboard      ├─ Dashboard
     ├─ Medicine Search├─ Inventory ERP  ├─ Schedule       ├─ Test Catalog   ├─ Platform KPIs
     ├─ Cart/Checkout  ├─ Inter-Transfer ├─ Patient Queue  ├─ Collections    ├─ User Control
     ├─ Prescriptions  ├─ Prescriptions  ├─ Write E-Script ├─ Report Upload  ├─ Store Approvals
     ├─ Appointments   ├─ Supplier POs   └─ Medical Notes  └─ Notifications  ├─ Dynamic Config
     ├─ Lab Bookings   ├─ Store Settings                                     ├─ Announcements
     ├─ Wallet/Orders  └─ Analytics                                          ├─ Telemetry
     └─ Reviews/Likes                                                        └─ Audit Stream
```

---

## 7. Dashboard Structure

All MediLink Dashboards follow a unified 3-zone layout:

```
┌──────────────────────────────────────────────────────────────────────────┐
│ Top Navbar: Logo | Active Announcement Banner | Search | Notifications | User Profile │
├──────────────┬───────────────────────────────────────────────────────────┤
│ Sidebar      │ Main Content Workspace Area                               │
│ Navigation   │  ├── Quick KPI Stat Cards (4 Columns)                     │
│  - Overview  │  ├── Interactive Analytics Charts (2 Columns)              │
│  - Modules   │  ├── Primary Data Table / Grid Section                    │
│  - Analytics │  └── Secondary Action Panels                              │
│  - Settings  ├───────────────────────────────────────────────────────────┤
│  - Logout    │ Floating Component Zone: [ AI Assistant Widget ]           │
└──────────────┴───────────────────────────────────────────────────────────┘
```

---

## 8. CRUD Screens Catalog

1. **Medicines Management:** Create, Read, Update, Search, Filter by Category, Delete (Admin/Owner).
2. **Pharmacy Inventory Management:** Add Stock Batch, Update Quantity, Change Selling Price, Update Expiry Date, Delete Expired Batch (Owner).
3. **Orders Management:** Place Order, Cancel Order, Update Status (`PENDING` -> `DELIVERED`), Verify OTP (Patient/Delivery/Owner).
4. **Prescription Management:** Upload File, Trigger OCR Screening, Review Interaction Warnings, Approve/Reject (Patient/Owner).
5. **Inter-Pharmacy Stock Transfers:** Request Transfer, Hold Stock, Accept Request, Fulfill Transfer (Owner/Patient).
6. **Doctor Appointments:** Schedule Slots, Book Slot, Cancel Appointment, Update Consultation Notes (Doctor/Patient).
7. **Lab Tests & Bookings:** Create Test Offering, Book Sample Collection, Upload Report PDF (Lab/Patient).
8. **Wholesale Supplier Orders:** Create PO, Add Wholesale Products, Update PO Fulfillment Status (Owner/Supplier).
9. **User Accounts Management:** Search Users, Change Role, Suspend/Ban User, Verify Email Override, Reset Password Override (Super Admin).
10. **System Configurations:** Edit GST %, Flat Delivery Fee, Expiry Timeouts, Low Stock Thresholds (Super Admin).
11. **Broadcast Announcements:** Create Announcement, Edit Content, Set Active Target Role, Delete Announcement (Super Admin).
12. **Customer Reviews & Wishlists:** Submit Review, Bookmark Pharmacy, Save Medicine to Wishlist (Patient).

---

## 9. Data Tables Inventory

### 9.1 Inventory Management Table
- **Columns:** Batch #, Medicine Name, Generic Name, Stock Quantity, Purchase Price ($), Selling Price ($), Expiry Date, Status Gauge, Actions.
- **Actions:** Edit Batch, Add Quantity, Delete Batch.
- **Filters:** Low Stock Filter, Expired Filter, Medicine Category.
- **Sorting:** Quantity (Asc/Desc), Expiry Date (Asc/Desc), Selling Price.
- **Pagination:** 10 items per page.

### 9.2 Order History Table
- **Columns:** Order ID, Date, Pharmacy Name, Items Count, Total Amount ($), GST Amount ($), Payment Method, Payment Status, Delivery Status, Actions.
- **Actions:** View Details, Track Delivery, Download Invoice PDF, Cancel Order.
- **Filters:** Order Status (`DELIVERED`, `PENDING`, `CANCELLED`), Date Range.
- **Sorting:** Order Date (Newest first), Total Amount.
- **Pagination:** 10 items per page.

### 9.3 User Governance Table
- **Columns:** User ID, Name, Email, Phone Number, Role, Verification Status, Account Status (Active/Banned), Registration Date, Actions.
- **Actions:** Toggle Ban/Unban, Verify Account, Change Role, Reset Password.
- **Filters:** Role Filter (`PATIENT`, `DOCTOR`, `OWNER`, etc.), Status Filter (`BANNED`, `UNVERIFIED`).
- **Sorting:** Registration Date, User Name.
- **Pagination:** 15 items per page.

### 9.4 Security Audit Logs Stream Table
- **Columns:** Log ID, Timestamp, User Email, Action Type, IP Address, Device / User-Agent Info, Details.
- **Actions:** View Full Inspection JSON.
- **Filters:** Action Filter (`USER_LOGIN`, `PHARMACY_VERIFIED`, `CONFIG_UPDATE`), Date Range.
- **Sorting:** Timestamp (Newest first).
- **Pagination:** 20 items per page.

---

## 10. Analytics Charts Catalog

| Chart Title | Component Type | X-Axis | Y-Axis | Target Dashboard |
| :--- | :--- | :--- | :--- | :--- |
| **Monthly Revenue Growth** | Recharts Area Chart | Month (Jan - Dec) | Gross Sales ($) | Owner, Admin |
| **Order Volume Trends** | Recharts Bar Chart | Day of Week | Total Orders Count | Owner, Admin |
| **Medicine Category Demand** | Recharts Donut / Pie Chart | Categories | % Share | Owner, Admin |
| **Low Stock Velocity** | Recharts Horizontal Bar | Medicine Name | Remaining Quantity | Owner |
| **User Registration Velocity** | Recharts Line Chart | Date / Week | New Users Count | Admin |
| **Diagnostic Lab Test Types** | Recharts Pie Chart | Test Names | Bookings Count | Lab, Admin |
| **JVM Heap Memory Telemetry** | Recharts Gauge / Area Chart | Time (Seconds) | Heap Used (MB) | Admin (Telemetry) |

---

## 11. Key Input Forms & Validations

### 11.1 Patient Order Checkout Form
- **Fields:** Delivery Address, Delivery Phone, Payment Method (Wallet, Card, COD), Coupon Code.
- **Validations:** Address required (>10 chars), Phone valid format, Wallet balance check if Wallet chosen.
- **API Endpoint:** `POST /api/v1/orders/checkout`.

### 11.2 E-Prescription Writer Form
- **Fields:** Patient ID, Medicine Name (Autosuggest), Dosage Strength, Frequency (e.g. 1-0-1), Duration (Days), Clinical Instructions.
- **Validations:** Patient required, Medicine required, Duration > 0.
- **API Endpoint:** `POST /api/v1/doctor/prescriptions`.

### 11.3 System Configuration Form
- **Fields:** GST Rate %, Default Delivery Charge ($), Reservation Timeout (Mins), OTP Expiry (Mins), Low Stock Threshold.
- **Validations:** GST between 0–30%, Delivery Charge >= 0, Timeouts > 0.
- **API Endpoint:** `PUT /api/v1/admin/config/{key}`.

---

## 12. Modals & Dialogs Catalog

1. **Prescription OCR Screening Modal:** Shows uploaded file preview alongside extracted OCR text and AI drug interaction alert warnings.
2. **Delivery OTP Verification Modal:** Displays 4-digit numeric keypad input for delivery partners to enter customer OTP.
3. **Digital Prescription Viewer Modal:** Displays formatted OpenPDF digital prescription with download button.
4. **PDF Invoice Viewer Modal:** Embeds generated OpenPDF tax invoice for instant printing/downloading.
5. **Create Purchase Order Modal:** Form to select supplier, choose wholesale products, enter quantities, and send PO.
6. **User Account Role Editor Modal:** Super Admin modal to change user role and trigger account status override.
7. **Create Broadcast Announcement Modal:** Super Admin form to compose platform-wide announcement banners.
8. **Customer Review Submission Modal:** Star rating selector (1–5 stars) and review text area for rating pharmacies/medicines.

---

## 13. Drawers Catalog

1. **Slide-Over Notification Center Drawer:** Slides in from right screen edge. Displays real-time notification items categorized by `INFO`, `ALERT`, `ORDER`, `PRESCRIPTION` with "Mark All as Read" action.
2. **Glassmorphic AI Healthcare Assistant Drawer:** Floating chat widget in bottom right. Expands into interactive AI conversation panel supporting General Health and Medicine Info modes.
3. **Mobile Navigation Drawer:** Responsive slide-over menu for mobile screens displaying user navigation links and profile controls.

---

## 14. Event Notifications Catalog

| Event Code | Trigger Condition | Recipient Role | Notification Message |
| :--- | :--- | :--- | :--- |
| `ORDER_PLACED` | Order checkout completed | `PATIENT`, `OWNER` | "Order #101 placed successfully for $49.99." |
| `ORDER_DELIVERED` | Delivery partner verifies OTP | `PATIENT` | "Your package has been delivered by Mike." |
| `PRESCRIPTION_APPROVED`| Pharmacist approves uploaded prescription | `PATIENT` | "Prescription approved for order fulfillment." |
| `INVENTORY_LOW` | Stock falls below threshold | `OWNER` | "Alert: Paracetamol 500mg stock is below 15 units." |
| `LAB_REPORT_READY` | Lab tech uploads report PDF | `PATIENT` | "Your Blood Test diagnostic report is ready to view." |
| `TRANSFER_REQUESTED` | Inter-pharmacy stock hold requested | `OWNER` | "Nearby store requested stock hold for Amoxicillin." |
| `USER_BANNED` | Admin suspends user account | Target User | "Your account has been suspended by platform admin." |

---

## 15. Empty States Catalog

- **Empty Cart View:** Illustrative graphic with "Your cart is empty. Search medicines to add items." button.
- **Empty Orders History:** "No orders placed yet. Explore nearby pharmacies."
- **Empty Inventory Table:** "No inventory batches found. Click 'Add Stock Batch' to populate inventory."
- **Empty Notifications Drawer:** "You're all caught up! No unread notifications."
- **Empty Lab Reports View:** "No diagnostic lab reports available."
- **Empty Search Results:** "No medicines or pharmacies found matching your search criteria."

---

## 16. Loading & Skeleton States

- **Dashboard KPI Cards Skeleton:** Animated pulse shimmer boxes for revenue, orders, and user counters.
- **Medicine Search Grid Skeleton:** 6-card shimmer grid indicating loading medicine photo, text line, and price button.
- **Data Table Row Skeletons:** 5-row table shimmer lines during backend API data fetching.
- **Analytics Chart Loader:** Centered spinner overlay while fetching JPQL server aggregations.

---

## 17. Error Screens & Feedback Views

- **403 Forbidden Access Page (`/unauthorized`):** "Access Denied: You do not have permission to view this section."
- **404 Not Found View:** "Page Not Found: The requested URL does not exist."
- **500 Server Error Banner:** "Backend Connection Timeout: Please check server status."
- **JWT Expired Session Toast:** "Session Expired: Please log in again to continue."
- **Network Error Alert:** "Unable to reach MediLink API servers. Retrying..."

---

## 18. Mobile Responsiveness Rules

| Screen Size | Breakpoint | Responsive Layout Adaptations |
| :--- | :--- | :--- |
| **Desktop** | `>= 1024px` | Full 3-column layout, visible sidebar navigation, side-by-side analytics charts. |
| **Tablet** | `768px - 1023px` | Collapsible icon-only sidebar, 2-column KPI grid, stacked charts. |
| **Mobile** | `< 768px` | Hidden sidebar (accessible via hamburger menu drawer), 1-column card stack, full-width modals, bottom floating AI widget button. |

---

## 19. Final UI Sitemap Tree

```text
MediLink Platform (v1.0.0)
│
├── 🌐 Public Landing Page (/)
│     ├── Login (/login)
│     ├── Register (/register)
│     ├── Verify Email OTP (/verify-email)
│     └── Forgot Password (/forgot-password)
│
├── 👤 Patient Workspace (/patient/dashboard)
│     ├── Medicine Discovery & Search
│     ├── Cart & Checkout
│     ├── Prescription AI Scanner
│     ├── Doctor Teleconsultations
│     ├── Diagnostic Lab Bookings
│     ├── Inter-Pharmacy Stock Transfer Finder
│     ├── Order Tracking & History
│     ├── Digital Wallet & Transactions
│     └── Wishlists & Reviews
│
├── 🏪 Pharmacy Owner Workspace (/owner/dashboard)
│     ├── Inventory Batch ERP
│     ├── Prescription Approval Center
│     ├── Inter-Pharmacy Transfer Network
│     ├── Wholesale Supplier Procurement (POs)
│     └── Sales Analytics Charts
│
├── 🩺 Doctor Workspace (/doctor/dashboard)
│     ├── Consultation Calendar
│     ├── Patient Appointment Queue
│     └── Digital E-Prescription Writer
│
├── 🧪 Laboratory Workspace (/lab/dashboard)
│     ├── Diagnostic Test Catalog
│     ├── Home Collection Schedule
│     └── Report PDF Uploader
│
├── 🏭 Wholesale Supplier Workspace (/supplier/dashboard)
│     ├── Wholesale Product Catalog
│     └── Retailer Purchase Orders Queue
│
├── 🚚 Delivery Logistics Workspace (/delivery/dashboard)
│     ├── Assigned Delivery Assignments
│     └── Customer OTP Verification Keypad
│
└── 👑 Super Admin Platform Console (/admin/dashboard)
      ├── Platform Overview KPIs & Analytics
      ├── Pharmacy License Approval Center
      ├── User Governance & Role Management
      ├── Dynamic Platform Settings Config
      ├── Broadcast Announcement Publisher
      ├── Real-Time System Telemetry Monitor
      └── Security Audit Log Stream
```
