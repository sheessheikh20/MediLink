# MediLink – Frontend Build Roadmap & Implementation Plan

This document defines the official engineering roadmap, component library stack, UI state catalog, role navigation maps, component responsive rules, and implementation sequence for constructing the entire **MediLink v1.0.0** frontend interface based on `UI_INVENTORY.md`, `UI_DESIGN_SYSTEM.md`, and `UI_PROGRESS.md`.

---

## 1. Technical Component Library Stack

MediLink standardizes on an enterprise React stack designed for performance, accessibility, and minimal custom boilerplate:

- **Styling:** Tailwind CSS v3.4 + CSS Design Tokens (`:root` variables)
- **Primitive Components Patterns:** Radix UI / shadcn/ui unstyled accessible primitives
- **Icons:** Lucide Icons (`lucide-react`)
- **Animations & Motion:** Framer Motion (`framer-motion`)
- **Forms & Validation:** React Hook Form + Zod validation schemas (`@hookform/resolvers/zod`)
- **State Management & Data Fetching:** TanStack Query (React Query)
- **Data Tables:** TanStack Table (`@tanstack/react-table`)
- **Data Visualization:** Recharts (`recharts`)

---

## 2. Refined 17-Step Implementation Sequence

We build **Authentication Pages** (`Login`, `Register`, `OTP`, `ForgotPassword`) and the **Landing Page** *prior* to Role Dashboards. This establishes routing, layout shells, session state, and navigation patterns that every authenticated dashboard reuses.

1. **Theme Foundation:** Fonts (`Inter`, `Outfit`, `JetBrains Mono`), CSS variables, Tailwind theme mapping.
2. **Primitive Components:** `Button`, `Input`, `Select`, `Badge`, `Card`, `Modal`, `Drawer`, `Toast`.
3. **Dashboard Layout Shell:** `SidebarNav`, `TopNavbar`, `PageHeader`, `DashboardLayout`.
4. **Generic Data Widgets:** `DataTable`, `RechartsWrappers`, `StatKpiCard`, `OrderTrackerStepper`.
5. **Authentication Pages:** Login (`/login`), Register (`/register`), OTP (`/verify-email`), Forgot Password (`/forgot-password`).
6. **Landing Page:** Marketing hero banner, nearby pharmacy locator preview, AI preview widget.
7. **Patient Dashboard:** Medicine Search, Cart & Wallet, Prescription AI OCR Scanner, Appointments, Lab Bookings.
8. **Pharmacy Owner Dashboard:** Inventory ERP Table, Prescription Approvals, Stock Transfer Queue, Supplier POs, Analytics.
9. **Doctor Dashboard:** Consultation Calendar, Patient Queue, Digital E-Prescription Writer.
10. **Diagnostic Lab Dashboard:** Test Catalog, Home Collection Queue, PDF Report Upload.
11. **Wholesale Supplier Dashboard:** Wholesale Products, Pharmacy Purchase Orders.
12. **Delivery Partner Dashboard:** Assigned Delivery Queue, 4-Digit Customer OTP Keypad.
13. **Super Admin Console:** Platform KPIs, Store Approvals, User Governance, Dynamic Config, Telemetry Monitor, Audits.
14. **Mobile Responsiveness Audit:** Verify layout adaptivity across `375px`, `768px`, `1024px`, `1440px`.
15. **Framer Motion Animations:** Page transitions, drawer slide-overs, modal scales, card hover states.
16. **WCAG 2.1 AA Accessibility:** Contrast validation, keyboard focus rings, ARIA landmark tags.
17. **Final UI Polish & Verification:** Skeleton shimmer loaders, empty state audits, session revocation checks.

---

## 3. UI State Catalog

Every dashboard view and data widget explicitly defines 8 distinct UI states:

| UI State | Behavior & Visual Presentation |
| :--- | :--- |
| **1. Normal (Success)** | Primary data loaded and displayed cleanly in cards, tables, or grids. |
| **2. Loading (Async)** | Animated pulse shimmer skeletons (`StatKpiCard` skeleton, 5-row table shimmer). |
| **3. Empty Data** | Centered muted 48px icon container + descriptive helper text + primary CTA button. |
| **4. Error (API Failure)** | Red alert banner with retry trigger ("Failed to load records. [Retry]"). |
| **5. No Search Results** | Search icon illustration + "No medicines or pharmacies match your search query." |
| **6. Unauthorized (403)** | Lock icon overlay + "Access Denied: You do not have permission for this section." |
| **7. Offline / Disconnected**| Top amber banner ("Network connection lost. Retrying..."). |
| **8. Expired Session** | Top-right glassmorphic toast ("Session expired. Please log in again.") redirecting to `/login`. |

---

## 4. Role Navigation Maps

### 4.1 Patient Navigation Journey
```
Landing (/)
   │
 Login (/login)
   │
 Role Detection -> Patient Dashboard (/patient/dashboard)
                       │
       ┌───────────────┼───────────────┬───────────────┐
       ▼               ▼               ▼               ▼
Medicine Search   Prescription AI   Doctor Booking  Lab Test Booking
       │               │               │               │
  Add to Cart     OCR Screening   Select Slot     Home Sample
       │               │               │               │
  Cart Checkout   Pharmacist Hold Confirm Booking Confirm Booking
       │               │               │               │
Payment & OTP    Approval Status Appointment List Report PDF View
       │
Order Tracking
```

### 4.2 Pharmacy Owner Navigation Journey
```
Login (/login) -> Role Detection -> Owner Dashboard (/owner/dashboard)
                                         │
       ┌─────────────────┬───────────────┼───────────────┐
       ▼                 ▼               ▼               ▼
Inventory ERP     Prescription OCR  Inter-Transfer   Supplier POs
       │                 │               │               │
Add Stock Batch   Review Warnings Accept Hold     Create PO
       │                 │               │               │
Low Stock Alert   Approve / Reject Fulfill Stock  Receive Inventory
```

---

## 5. Component Responsive Layout Rules

### 5.1 Medicine & Doctor Card Grid
- **Desktop (`>=1024px`):** 4 Columns (`grid-cols-4`, `gap-6`).
- **Tablet (`768px - 1023px`):** 2 Columns (`grid-cols-2`, `gap-4`).
- **Mobile (`<768px`):** 1 Column (`grid-cols-1`, `gap-3`).

### 5.2 Dashboard Sidebar (`SidebarNav`)
- **Desktop (`>=1024px`):** Full expanded sidebar (`width: 250px`).
- **Tablet (`768px - 1023px`):** Collapsed icon-only sidebar (`width: 72px`).
- **Mobile (`<768px`):** Hidden sidebar, accessible via top navbar hamburger menu drawer.

### 5.3 Data Tables (`DataTable`)
- **Desktop:** All columns visible with inline action buttons.
- **Tablet:** Secondary columns hidden (`hidden md:table-cell`).
- **Mobile:** Horizontal scroll container (`overflow-x-auto`) or mobile card list view.

---

## 6. Component Dependency Graph

```
[ CSS Design Tokens & Fonts (Phase 1) ]
                  │
                  ▼
[ Primitives: Button, Input, Badge, Card, Avatar (Phase 2) ]
                  │
        ┌─────────┴─────────┐
        ▼                   ▼
[ Modal & Drawer ]    [ StatKpiCard & DataTable (Phase 4) ]
        │                   │
        ├───────────────────┘
        ▼
[ Shared Widgets: NotificationDrawer, AiChatWidget, AnnouncementBanner ]
        │
        ▼
[ Layout Shell: SidebarNav, TopNavbar, DashboardLayout (Phase 3) ]
        │
        ▼
[ Authentication & Public Pages: Login, Register, Landing (Phase 5 & 6) ]
        │
        ▼
[ Role Dashboards (Phase 7 - 13) ]
```

---

## 7. Recommended Frontend Folder Architecture

```text
frontend/src/
├── assets/             # Logos, static icons, illustrations
├── components/
│   ├── ui/             # Primitives (Button, Input, Badge, Card, Modal, Select, Toast)
│   ├── layout/         # Shell (DashboardLayout, SidebarNav, TopNavbar, PageHeader)
│   ├── widgets/        # Specialized (NotificationDrawer, AnnouncementBanner, AiChatWidget)
│   ├── cards/          # Domain Cards (MedicineCard, DoctorCard, LabCard, InventoryCard)
│   └── tables/         # Data Tables (DataTable, PaginationBar, TableFilters)
├── pages/
│   ├── auth/           # Login, Register, VerifyEmail, ForgotPassword
│   ├── dashboards/     # Patient, Owner, Doctor, Lab, Supplier, Delivery, Admin
│   ├── public/         # Landing, Unauthorized (403), NotFound (404)
│   └── reports/        # Embedded PDF Viewers
├── context/            # AuthContext, NotificationContext, ThemeContext
├── api/                # Axios / fetch client, endpoint services
├── hooks/              # Custom React hooks (useAuth, useNotifications, useDebounce)
├── types/              # TypeScript interfaces and type definitions
└── theme/              # Design tokens and Tailwind config mappings
```

---

## 8. Final Implementation Checklist

- [ ] Phase 1: Fonts, CSS design tokens, and Tailwind theme configured.
- [ ] Phase 2: Core primitive components built (`Button`, `Input`, `Badge`, `Card`, `Modal`).
- [ ] Phase 3: Layout shell completed (`SidebarNav`, `TopNavbar`, `DashboardLayout`).
- [ ] Phase 4: Shared widgets completed (`NotificationDrawer`, `AnnouncementBanner`, `AiChatWidget`).
- [ ] Phase 5: Authentication pages & Landing Page completed (`Login`, `Register`, `OTP`, `Landing`).
- [ ] Phase 6: Role dashboards completed (`Patient`, `Owner`, `Doctor`, `Lab`, `Supplier`, `Delivery`, `Admin`).
- [ ] Phase 7: Mobile responsiveness, Framer Motion transitions, and WCAG accessibility verified.
