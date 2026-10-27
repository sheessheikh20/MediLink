# MediLink – Software Design Document (SDD)

## 1. High-Level Architecture Overview

MediLink follows a **Feature-Based Modular Monolith** architecture designed for enterprise scalability, event-driven decoupled communication, and strict layer separation.

```mermaid
graph TD
    Client[React 19 + TypeScript + Vite SPA] -->|HTTP / REST API / JSON| Security[Spring Security & JWT Filter]
    Security --> Controller[REST Controllers /api/v1/]
    Controller --> Service[Business Logic Services]
    Service --> EventPub[SpringEventPublisher]
    Service --> Repo[Spring Data JPA Repositories]
    EventPub -->|Publish Domain Events| EventListener[Async Transactional Event Listeners]
    EventListener --> NotificationService[Notification Center]
    Repo --> DB[(PostgreSQL Database)]
```

---

## 2. Sequence Diagrams

### 2.1 Authentication & Token Renewal Sequence

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant React as Frontend SPA
    participant AuthCtrl as AuthController
    participant JWT as JwtUtil
    participant DB as PostgreSQL

    User->>React: Enter Credentials (Email + Password)
    React->>AuthCtrl: POST /api/v1/auth/login
    AuthCtrl->>DB: Verify User Credentials & Status
    DB-->>AuthCtrl: User Object Valid & Active
    AuthCtrl->>JWT: Generate Access Token (15m) & Refresh Token (7d)
    JWT-->>AuthCtrl: Token Pair
    AuthCtrl-->>React: 200 OK (AccessToken + RefreshToken)
    React->>React: Save Tokens in localStorage
```

### 2.2 Order Checkout, Payment & Delivery Lifecycle

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    participant Cart as React Frontend
    participant OrderCtrl as OrderController
    participant OrderSvc as OrderService
    participant EventPub as SpringEventPublisher
    participant DB as PostgreSQL

    Patient->>Cart: Submit Cart Checkout
    Cart->>OrderCtrl: POST /api/v1/orders/checkout
    OrderCtrl->>OrderSvc: Process Order & Wallet Deduction
    OrderSvc->>DB: Persist Order (Status: PENDING)
    OrderSvc->>EventPub: publishEvent(OrderPlacedEvent)
    EventPub->>DB: Save Notification (AFTER_COMMIT)
    OrderSvc-->>Cart: 200 OK (Order Object + Delivery OTP)
```

### 2.3 Inter-Pharmacy Stock Transfer Sequence (USP)

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    participant SPA as React Frontend
    participant TransferSvc as TransferService
    participant InventoryRepo as InventoryRepository
    participant DB as PostgreSQL

    Patient->>SPA: Select Out-of-Stock Medicine
    SPA->>TransferSvc: POST /api/v1/transfers/request
    TransferSvc->>InventoryRepo: Search Nearby Pharmacies (Haversine < 10km)
    InventoryRepo-->>TransferSvc: Fulfillment Pharmacy Found
    TransferSvc->>DB: Create Transfer Request & Reserve Stock (Hold 4 hrs)
    TransferSvc-->>SPA: 200 OK (Transfer Pending Owner Confirmation)
```

### 2.4 Diagnostic Lab Booking & Event Notification

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    participant SPA as React Frontend
    participant LabSvc as LabService
    participant EventPub as SpringEventPublisher
    participant DB as PostgreSQL

    Patient->>SPA: Book Diagnostic Lab Test
    SPA->>LabSvc: POST /api/v1/labs/bookings
    LabSvc->>DB: Save Lab Booking (Status: PENDING)
    LabSvc->>EventPub: publishEvent(LabBookingCreatedEvent)
    EventPub->>DB: Create User Notification Alert
    LabSvc-->>SPA: 200 OK (Booking Confirmed)
```

---

## 3. Package & Module Structure

```text
com.medilink
├── core/
│   ├── config/ (SecurityConfig, JwtFilter, OpenApiConfig)
│   ├── events/ (DomainEvent, EventPublisher, NotificationEventListener)
│   ├── scheduler/ (SchedulerService for reservation/OTP expiry)
│   └── util/ (JwtUtil, HaversineUtil)
├── controller/ (OrderController, PharmacyController, NotificationController, etc.)
├── service/ (OrderService, PdfExportService, SystemConfigService, etc.)
├── repository/ (OrderRepository, UserRepository, InventoryRepository, etc.)
├── model/ (Order, User, Inventory, Notification, SystemConfig, etc.)
└── modules/
    ├── ai/ (AiAssistantController, AiAssistantService)
    ├── analytics/ (AnalyticsController, AnalyticsService)
    ├── doctor/ (AppointmentController, DoctorService)
    └── laboratory/ (LabController, LabService)
```
