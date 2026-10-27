# MediLink – Complete UI/UX Design System & Design Tokens Specification

This document defines the single source of truth for the visual language, design system, component standards, token specifications, layout rules, and screen-by-screen visual guidelines for **MediLink v1.0.0**.

---

## 1. Design Philosophy

MediLink breaks away from generic, sterile healthcare websites. The visual language blends the dark-mode elegance of **Vercel** and **Linear**, the crisp data hierarchy of **Stripe Dashboard**, the soft glassmorphic depth of **Apple Health**, and the minimal precision of **Microsoft Fluent**.

- **Modern & Premium:** High contrast, curated color palettes, subtle glassmorphism (`backdrop-blur-md`), and micro-interactions.
- **Enterprise & Reliable:** Dense, legible typography with strict visual alignment for clinical records and financial transactions.
- **Minimal & Distraction-Free:** Generous whitespace, subtle 1px slate borders, floating elevated cards, and dark-mode default accents.

---

## 2. Brand Identity

- **Personality:** Intelligent, clinical precision, forward-looking, enterprise-secure.
- **Tone:** Professional, reassuring, direct, efficient.
- **Core Pillars:**
  1. *Healthcare Trust:* Calm blues, emerald greens, and high contrast legibility.
  2. *AI & Innovation:* Glassmorphic ambient glows, purple/indigo accents for AI features.
  3. *SaaS Excellence:* Sleek dark sidebars, crisp data tables, and dynamic Recharts analytics.

---

## 3. Color System (HEX Specification)

| Token Name | HEX Code | Purpose / Usage |
| :--- | :--- | :--- |
| **Primary (Brand Blue)** | `#2563EB` | Primary buttons, active tabs, brand accents |
| **Primary Hover** | `#1D4ED8` | Primary hover state |
| **Secondary (Indigo)** | `#4F46E5` | Secondary highlights, AI badge outlines |
| **Accent (Cyan)** | `#06B6D4` | Data visualization highlights, active steppers |
| **AI Feature Accent** | `#8B5CF6` | AI widget floating glow, AI chat header |
| **Success Green** | `#10B981` | Verification badges, delivered status, revenue stats |
| **Success Surface** | `#D1FAE5` | Success alert background |
| **Danger Red** | `#EF4444` | Expired stock, ban status, error alerts |
| **Danger Surface** | `#FEE2E2` | Error alert background |
| **Warning Amber** | `#F59E0B` | Low stock alert, pending approval, review star |
| **Warning Surface** | `#FEF3C7` | Warning alert background |
| **Info Slate** | `#3B82F6` | Informational announcements, prescription status |
| **Dark Slate (Background)** | `#0F172A` | Global application dark background |
| **Surface Dark (Card)** | `#1E293B` | Card surfaces, modal background |
| **Surface Dark Hover** | `#334155` | Hovered card surface |
| **Light Gray (Surface)** | `#F8FAFC` | Light mode page background |
| **Light Card Surface** | `#FFFFFF` | Light mode card background |
| **Border Dark** | `#334155` | 1px card and table borders (Dark mode) |
| **Border Light** | `#E2E8F0` | 1px card and table borders (Light mode) |
| **Text Primary (Dark)** | `#F8FAFC` | High-contrast body & heading text (Dark) |
| **Text Secondary (Dark)** | `#94A3B8` | Muted captions & secondary metadata (Dark) |
| **Text Primary (Light)** | `#0F172A` | High-contrast text (Light mode) |
| **Text Secondary (Light)** | `#64748B` | Secondary text (Light mode) |

---

## 4. Typography

- **Primary Sans Font:** `Inter` (Google Fonts) – Interface body, tables, forms, buttons.
- **Secondary Display Font:** `Outfit` (Google Fonts) – Executive headings, numerical KPI counters, landing hero title.
- **Monospace Font:** `JetBrains Mono` / `Fira Code` – Batch numbers, license numbers, OTP codes, transaction IDs.

### Heading & Body Scale

| Scale | Size | Line Height | Weight | Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Display Hero** | `48px (3rem)` | `1.1` | `800 Bold` | Landing page hero headline |
| **H1 (Page Title)** | `32px (2rem)` | `1.2` | `700 Bold` | Main dashboard title |
| **H2 (Section Header)** | `24px (1.5rem)` | `1.3` | `600 SemiBold` | Section titles, modal headers |
| **H3 (Card Title)** | `18px (1.125rem)`| `1.4` | `600 SemiBold` | KPI card header, table title |
| **H4 (Subheader)** | `16px (1rem)` | `1.4` | `500 Medium` | Form section titles, widget header |
| **Body Standard** | `14px (0.875rem)`| `1.5` | `400 Regular` | Body text, table cells, form labels |
| **Body Small** | `12px (0.75rem)` | `1.5` | `400 Regular` | Secondary metadata, timestamps |
| **Caption / Badge** | `11px (0.6875rem)`| `1.4` | `600 SemiBold` | Badges, status tags, pill labels |

---

## 5. Spacing System & Grid

MediLink follows an 8-point spatial grid system:

- `4px` (`space-1`): Micro gaps (Badge padding, icon-text gap).
- `8px` (`space-2`): Small gaps (Button internal padding, form row gap).
- `12px` (`space-3`): Medium gap (Input field internal padding).
- `16px` (`space-4`): Standard padding (Card internal padding, list item gap).
- `24px` (`space-6`): Container spacing (Grid gap between cards, section margins).
- `32px` (`space-8`): Large section padding (Dashboard row spacing).
- `48px` (`space-12`): Header to content gap.
- `64px` (`space-16`): Page top/bottom hero padding.

### Grid Layouts
- **Max Container Width:** `1440px` (Desktop Dashboard Grid).
- **Dashboard Columns:** 12-column CSS Grid (`gap-6`).
- **KPI Stat Row:** 4 columns on Desktop (`grid-cols-4`), 2 columns on Tablet (`grid-cols-2`), 1 column on Mobile (`grid-cols-1`).

---

## 6. Border Radius Matrix

- **Buttons:** `8px` (`rounded-lg`)
- **Inputs & Selects:** `8px` (`rounded-lg`)
- **Cards & Data Tables:** `16px` (`rounded-2xl`)
- **Modals & Drawers:** `20px` (`rounded-3xl`)
- **Badges & Status Tags:** `9999px` (`rounded-full`)
- **Avatars:** `9999px` (`rounded-full`)

---

## 7. Shadow System & Elevation

- **Shadow SM:** `0 1px 2px 0 rgba(0, 0, 0, 0.05)` (Buttons, Input focus).
- **Shadow MD:** `0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)` (Dropdowns, Tooltips).
- **Shadow LG:** `0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05)` (Cards, Stat widgets).
- **Shadow XL:** `0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)` (Modals, Slide-over Drawers).
- **Glassmorphic Glow:** `0 8px 32px 0 rgba(37, 99, 235, 0.15)` with `backdrop-filter: blur(12px)`.

---

## 8. Iconography Standards (Lucide Icons)

- **Library:** `lucide-react`
- **Standard Sizes:**
  - Micro / Inline: `14px` (`w-3.5 h-3.5`)
  - Standard Button / Input: `18px` (`w-4.5 h-4.5`)
  - Card Header / Nav: `20px` (`w-5 h-5`)
  - Hero / KPI Icon: `24px` (`w-6 h-6`)
- **Rules:** Icons MUST share color tone with adjacent text or brand accent. Stroke width set to `1.75px` for consistent modern stroke legibility.

---

## 9. Motion System (Framer Motion Specs)

- **Duration:**
  - Micro-interactions (Button click, hover): `150ms`
  - Page Transitions / Drawer Open: `250ms`
  - Modal Backdrop / Expanders: `300ms`
- **Easing Curve:** `cubic-bezier(0.16, 1, 0.3, 1)` (Apple/Vercel smooth ease-out).
- **Transitions:**
  - *Page Fade:* `opacity: 0 -> 1`, `y: 8px -> 0px`.
  - *Drawer Slide:* `x: 100% -> 0%`.
  - *Modal Scale:* `scale: 0.95 -> 1`, `opacity: 0 -> 1`.
  - *Card Hover:* `y: 0px -> -4px` with shadow expansion.

---

## 10. Universal Dashboard Layout Blueprint

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ TOPNAVBAR (Height: 64px, Sticky, Glassmorphic Backdrop Blur)                 │
│ [Logo] [Search Bar]               [Announcement Badge] [Notifications] [User]│
├──────────────┬──────────────────────────────────────────────────────────────┤
│ SIDEBAR      │ MAIN CONTENT WORKSPACE (Padding: 24px, Max-Width: 1440px)    │
│ (Width:250px)│ ┌──────────────────────────────────────────────────────────┐ │
│ Collapsible  │ │ Page Header (Title + Quick Action Buttons)               │ │
│ - Overview   │ ├──────────────────────────────────────────────────────────┤ │
│ - Modules    │ │ 4-Column KPI Stat Cards Matrix                           │ │
│ - ERP        │ ├────────────────────────────┬─────────────────────────────┤ │
│ - Analytics  │ │ 2-Column Chart Panel      │ Secondary Analytics         │ │
│ - Settings   │ ├────────────────────────────┴─────────────────────────────┤ │
│              │ │ Data Table Section (Search, Filters, Pagination)          │ │
│              │ └──────────────────────────────────────────────────────────┘ │
│ [Role Badge] │ FLOATING AI WIDGET (Bottom Right 24px Fixed)                │
└──────────────┴──────────────────────────────────────────────────────────────┘
```

---

## 11. Sidebar Design Specification

- **Width:** `250px` (Expanded), `72px` (Collapsed).
- **Background:** Dark Slate (`#0F172A`) with 1px right border (`#1E293B`).
- **Items:** Icon (20px) + Label (14px) + Optional Counter Badge.
- **Active State:** Solid primary fill (`bg-blue-600`), white text, left active bar (`w-1 bg-white`).
- **Hover State:** Subtle background hover (`bg-slate-800/60`).
- **Role Switcher:** Bottom profile footer showing active user role pill (e.g. `DOCTOR`, `SUPER_ADMIN`).

---

## 12. Top Navigation Specification

- **Height:** `64px`, sticky position (`top-0 z-40`), glassmorphic background (`bg-slate-900/80 backdrop-blur-md`).
- **Search Bar:** Global search input (`w-80`), shortcut hint badge (`Ctrl + K`).
- **Notifications Button:** Bell icon with red unread counter badge (`bg-red-500 text-xs w-5 h-5 rounded-full`). Triggers slide-over `NotificationDrawer`.
- **User Profile Pill:** User Avatar, User Name, Role Pill, and Chevron Dropdown (Profile, Settings, Logout).

---

## 13. KPI Stat Cards Specification

- **Dimensions:** Flex item, 4-column layout on desktop.
- **Design:** Elevated card (`bg-slate-800 border border-slate-700/60 rounded-2xl p-5`).
- **Structure:**
  - *Top Row:* KPI Title (Muted secondary text) + Icon in glowing circular avatar (`bg-blue-500/10 text-blue-400 p-2.5 rounded-xl`).
  - *Middle Row:* Large Numeric Stat Value (`text-2xl font-bold font-display text-white`).
  - *Bottom Row:* Trend Indicator Pill (`+12.5% vs last month` in green/red pill) + Time period label.
- **Hover:** Subtle `-3px` Y-translate transition with border glow.

---

## 14. Data Tables Specification

- **Style:** Clean enterprise table with 1px slate borders and rounded container (`rounded-2xl border border-slate-700/60 overflow-hidden`).
- **Header:** Sticky table header (`bg-slate-900/90 text-xs uppercase tracking-wider text-slate-400 p-4 border-b border-slate-700`).
- **Rows:** Alternating subtle rows (`hover:bg-slate-800/50 transition-colors`). Row padding `py-3.5 px-4`.
- **Status Badges:** Embedded status pills (e.g., `DELIVERED` green, `PENDING` amber, `CANCELLED` red).
- **Footer Pagination:** Left text ("Showing 1 to 10 of 120 entries"), right pagination controls (`Previous`, `Page 1 of 12`, `Next`).

---

## 15. Analytics Charts Specification (Recharts)

- **Style:** Dark mode background integration, smooth curved lines (`type="monotone"`), gradient area fills.
- **Tooltip:** Glassmorphic tooltip box (`bg-slate-900/95 border border-slate-700 shadow-xl rounded-xl p-3`).
- **Grid Lines:** Muted dashed grid lines (`stroke="#334155" strokeDasharray="3 3"`).
- **Color Palette:**
  - Series 1 (Revenue / Sales): Primary Blue (`#2563EB`) -> Cyan (`#06B6D4`) gradient.
  - Series 2 (Orders / Volume): Emerald Green (`#10B981`).
  - Series 3 (Low Stock Alerts): Amber (`#F59E0B`).

---

## 16. Forms & Input Elements Specification

- **Input Fields:** Height `42px`, dark background (`bg-slate-900 border border-slate-700 rounded-lg text-white px-3.5`).
- **Focus State:** 2px ring focus (`focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none`).
- **Label:** `text-sm font-medium text-slate-300 mb-1.5 block`.
- **Error State:** Border red (`border-red-500 focus:ring-red-500`), error helper text (`text-xs text-red-400 mt-1`).
- **Toggle Switches:** `w-11 h-6 bg-slate-700 peer-checked:bg-blue-600 rounded-full transition-colors`.

---

## 17. Component Cards Catalog

1. **Medicine Card:** Photo thumbnail, brand/generic name, category badge, stock status tag, selling price ($), "Add to Cart" primary button.
2. **Doctor Card:** Doctor avatar, specialty badge, rating stars (4.9 ★), clinic address, consultation fee, "Book Slot" button.
3. **Diagnostic Lab Card:** Test package title, sample type badge (Blood/Urine), turnaround time tag, price, "Book Home Collection" button.
4. **Order Card:** Order ID, order date, items list preview, total amount ($), status stepper badge, "Track Order" button.
5. **Inventory Batch Card:** Batch number, medicine name, remaining stock gauge bar, purchase/selling price, expiry date warning tag.

---

## 18. Buttons Matrix

| Button Type | Background | Text Color | Border | Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Primary** | `bg-blue-600 hover:bg-blue-700` | `text-white` | None | Primary page actions, Submit, Checkout |
| **Secondary** | `bg-slate-700 hover:bg-slate-600` | `text-slate-100` | None | Secondary options, Cancel, Filter |
| **Outline** | `bg-transparent hover:bg-slate-800` | `text-slate-200` | `1px border-slate-600` | Export PDF, Secondary triggers |
| **Ghost** | `bg-transparent hover:bg-slate-800/60` | `text-slate-400` | None | Icon buttons, pagination |
| **Danger** | `bg-red-600 hover:bg-red-700` | `text-white` | None | Ban user, Delete stock, Reject request |
| **Success** | `bg-emerald-600 hover:bg-emerald-700` | `text-white` | None | Accept transfer, Approve prescription |

---

## 19. Status Badges Specification

- **Success / Verified / Delivered:** `bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 px-2.5 py-1 rounded-full text-xs font-semibold`.
- **Pending / In Review / Hold:** `bg-amber-500/10 text-amber-400 border border-amber-500/20 px-2.5 py-1 rounded-full text-xs font-semibold`.
- **Danger / Expired / Banned / Cancelled:** `bg-red-500/10 text-red-400 border border-red-500/20 px-2.5 py-1 rounded-full text-xs font-semibold`.
- **Info / Announcement:** `bg-blue-500/10 text-blue-400 border border-blue-500/20 px-2.5 py-1 rounded-full text-xs font-semibold`.

---

## 20. Empty States Specification

- **Graphic:** Centered muted 48px icon inside circular container (`bg-slate-800 p-4 rounded-full text-slate-500`).
- **Heading:** `text-lg font-semibold text-slate-200 mt-3 mb-1`.
- **Subtext:** `text-sm text-slate-400 max-w-sm mb-4`.
- **Action Button:** Primary button trigger to perform initial action.

---

## 21. Skeleton & Loading States Specification

- **Pulse Shimmer:** Background pulse animation (`bg-slate-800 animate-pulse rounded-lg`).
- **Card Skeleton:** 1x Header box (24px), 2x Text line bars (14px), 1x Button placeholder.
- **Table Skeleton:** 5 rows of 4 columns shimmer bars.

---

## 22. Toast Notifications Specification

- **Position:** Top-Right corner (`fixed top-5 right-5 z-50`).
- **Design:** Glassmorphic card (`bg-slate-900/95 border border-slate-700 shadow-2xl rounded-xl p-4 flex items-center space-x-3 w-80`).
- **Types:** Success (Green check icon), Error (Red warning icon), Info (Blue info icon).

---

## 23. Modals Specification

- **Backdrop:** Dark backdrop overlay (`fixed inset-0 bg-slate-950/80 backdrop-blur-sm z-50 flex items-center justify-center p-4`).
- **Container:** Elevated dark card (`bg-slate-900 border border-slate-700 rounded-3xl shadow-2xl w-full max-w-xl overflow-hidden`).
- **Header:** Title + Close X button (`p-6 border-b border-slate-800 flex justify-between items-center`).
- **Footer:** Cancel + Submit action buttons (`p-6 border-t border-slate-800 bg-slate-950/50 flex justify-end space-x-3`).

---

## 24. Drawers Specification

- **Notification Center Drawer:** Slide-over right (`w-96 bg-slate-900 border-l border-slate-800 h-full fixed top-0 right-0 z-50`).
- **AI Assistant Drawer:** Floating widget container (`w-96 h-[560px] bg-slate-900/95 border border-slate-700/80 backdrop-blur-xl rounded-3xl shadow-2xl fixed bottom-6 right-6 z-50`).

---

## 25. Mobile Responsiveness Layout Rules

- **Breakpoint MD (`768px`):** Switch side-by-side grids to single column stack.
- **Breakpoint LG (`1024px`):** Collapse full sidebar to icon-only navigation bar.
- **Touch Targets:** Minimum 44px touch target height for mobile buttons and table row controls.

---

## 26. Accessibility (WCAG 2.1 AA Compliance)

- **Contrast Ratio:** Text contrast minimum `4.5:1` against background surfaces.
- **Keyboard Focus:** Visible blue outline ring (`focus-visible:ring-2 focus-visible:ring-blue-500`) on all interactive controls.
- **ARIA Attributes:** `aria-expanded`, `aria-controls`, `aria-label` tags on modals, drawers, and tabs.

---

## 27. CSS Design Tokens Specification

```css
:root {
  /* Color Tokens */
  --color-primary: #2563eb;
  --color-primary-hover: #1d4ed8;
  --color-secondary: #4f46e5;
  --color-accent: #06b6d4;
  --color-ai-accent: #8b5cf6;
  --color-success: #10b981;
  --color-danger: #ef4444;
  --color-warning: #f59e0b;
  --color-bg-dark: #0f172a;
  --color-surface-dark: #1e293b;
  --color-border-dark: #334155;
  --color-text-primary: #f8fafc;
  --color-text-secondary: #94a3b8;

  /* Typography Tokens */
  --font-primary: 'Inter', sans-serif;
  --font-display: 'Outfit', sans-serif;
  --font-mono: 'JetBrains Mono', monospace;

  /* Radius Tokens */
  --radius-btn: 8px;
  --radius-card: 16px;
  --radius-modal: 20px;
  --radius-pill: 9999px;

  /* Elevation Tokens */
  --shadow-card: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
  --shadow-modal: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  --shadow-glass: 0 8px 32px 0 rgba(37, 99, 235, 0.15);
}
```

---

## 28. Component Naming Conventions

- **Buttons:** `PrimaryButton`, `SecondaryButton`, `IconButton`, `DangerButton`.
- **Cards:** `StatKpiCard`, `MedicineCard`, `DoctorCard`, `InventoryCard`.
- **Layouts:** `DashboardLayout`, `TopNavbar`, `SidebarNav`, `PageHeader`.
- **Charts:** `RevenueBarChart`, `OrderVolumeLineChart`, `CategoryDonutChart`.
- **Forms:** `MedicineSearchForm`, `PrescriptionUploadForm`, `SystemConfigForm`.

---

## 29. Screen-by-Screen Visual Guidelines

### 29.1 Landing Page (`/`)
- Dark hero section with gradient radial lighting (`bg-gradient-to-b from-slate-900 to-slate-950`).
- Centered headline (`text-5xl font-display font-bold text-white`).
- Floating search bar widget with blue glowing border.
- 3-column feature cards with glassmorphic backdrop blur.

### 29.2 Login & Register Pages (`/login`, `/register`)
- Centered elevated card (`max-w-md w-full bg-slate-900 border border-slate-800 rounded-3xl p-8 shadow-2xl`).
- MediLink logo at top center with tagline.
- Full-width input fields with icons (Mail, Lock, User, Phone).
- Full-width primary button ("Sign In" / "Create Account").

### 29.3 Patient Dashboard (`/patient/dashboard`)
- Sticky top announcement banner (`bg-blue-600/20 text-blue-300 border-b border-blue-500/30`).
- 4-Column Stat Cards Row (`Active Orders`, `Prescriptions`, `Appointments`, `Wallet Balance`).
- Main Section: Tabbed view switcher (`Medicine Search`, `Prescription Scanner`, `Doctor Appointments`, `Lab Tests`, `Order History`).
- Floating AI Assistant widget button in bottom right corner.

### 29.4 Pharmacy Owner Dashboard (`/owner/dashboard`)
- 4-Column KPI Row (`Monthly GMV`, `Low Stock Alert Count`, `Pending Transfer Holds`, `Pending Prescription OCR`).
- 2-Column Analytics Panel (`Recharts Sales Bar Chart` + `Low Stock Velocity Gauge`).
- Inventory Batch Management Data Table with inline status indicators and batch editing modal triggers.

### 29.5 Doctor Consultation Dashboard (`/doctor/dashboard`)
- Today's appointment schedule header.
- 2-Column Grid: Patient Queue Table (Left 8 cols) + Selected Patient Medical Profile (Right 4 cols).
- Primary Action Trigger: "Write Digital E-Prescription" modal launcher.

### 29.6 Diagnostic Lab Dashboard (`/lab/dashboard`)
- Diagnostic Test Catalog Manager grid.
- Home Collection Dispatch Queue Table with sample status toggle badges.
- Modal Launcher: "Upload PDF Diagnostic Report".

### 29.7 Wholesale Supplier Dashboard (`/supplier/dashboard`)
- 3-Column Business KPI Stat Cards.
- Incoming Pharmacy Purchase Orders (PO Queue) Table with "Accept & Dispatch PO" status action buttons.

### 29.8 Delivery Partner Dashboard (`/delivery/dashboard`)
- Active Delivery Assignments List with pickup and delivery address cards.
- Customer Delivery Verification Button opening 4-digit OTP numeric keypad modal.

### 29.9 Super Admin Platform Console (`/admin/dashboard`)
- Top Telemetry Bar displaying real-time JVM Heap %, CPU Load, and Active Threads.
- 7-Tab Navigation Panel (`Analytics`, `Pharmacy Approvals`, `User Governance`, `System Config`, `Announcements`, `Telemetry`, `Audit Logs`).
- Full-width enterprise data tables with role modification and user ban controls.

---

## 30. Final Design Implementation Roadmap

- **Step 1: Global CSS Design Tokens & Base Theme**
  - Implement `index.css` with CSS variables, Google Fonts (`Inter`, `Outfit`), and global dark mode styles.
- **Step 2: Component Library Primitives**
  - Build `Button`, `Input`, `Select`, `Badge`, `Card`, `Modal`, `Table` reusable components.
- **Step 3: Core Layout Shell**
  - Build universal `DashboardLayout`, `SidebarNav`, and `TopNavbar`.
- **Step 4: Specialized Shared Widgets**
  - Build `NotificationDrawer`, `AnnouncementBanner`, `AiChatWidget`.
- **Step 5: Role Dashboard Redesigns**
  - Apply design system to Patient, Owner, Doctor, Lab, Supplier, Delivery, and Super Admin dashboards.
- **Step 6: Public Views & Landing Page**
  - Apply visual design language to Landing, Login, Register, and Error pages.
