# MediLink – Database Schema & ER Diagram

## 1. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ APPOINTMENTS : books
    USERS ||--o{ LAB_BOOKINGS : schedules
    USERS ||--o{ REVIEWS : submits
    USERS ||--o{ WISHLISTS : saves
    USERS ||--o{ FAVOURITE_PHARMACIES : bookmarks
    USERS ||--o{ AUDIT_LOGS : generates

    PHARMACIES ||--o{ INVENTORIES : maintains
    PHARMACIES ||--o{ ORDERS : fulfills
    PHARMACIES ||--o{ MEDICINE_TRANSFERS : requests

    MEDICINES ||--o{ INVENTORIES : tracked_in
    MEDICINES ||--o{ ORDER_ITEMS : contains
    MEDICINES ||--o{ WISHLISTS : saved_in

    ORDERS ||--o{ ORDER_ITEMS : includes
    PRESCRIPTIONS ||--o{ PRESCRIPTION_ITEMS : contains

    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        varchar phone_number
        varchar role
        boolean is_verified
        boolean is_banned
        timestamp created_at
    }

    PHARMACIES {
        bigint id PK
        bigint owner_id FK
        varchar name
        varchar license_number UK
        varchar address
        double latitude
        double longitude
        boolean is_verified
    }

    MEDICINES {
        bigint id PK
        varchar name
        varchar generic_name
        varchar brand_name
        varchar category
        boolean is_prescription_required
    }

    INVENTORIES {
        bigint id PK
        bigint pharmacy_id FK
        bigint medicine_id FK
        varchar batch_number
        integer quantity
        decimal selling_price
        date expiry_date
    }

    ORDERS {
        bigint id PK
        bigint patient_id FK
        bigint pharmacy_id FK
        varchar status
        decimal total_price
        decimal gst_amount
        decimal delivery_charge
        decimal discount_amount
        varchar payment_method
        varchar payment_status
        varchar delivery_otp
        timestamp created_at
    }

    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        varchar title
        text message
        varchar type
        boolean is_read
        timestamp created_at
    }

    SYSTEM_CONFIGS {
        bigint id PK
        varchar config_key UK
        varchar config_value
        varchar description
        timestamp updated_at
    }

    ANNOUNCEMENTS {
        bigint id PK
        varchar title
        text content
        varchar type
        varchar target_role
        boolean is_active
        timestamp created_at
    }
```

---

## 2. Core Tables Dictionary

### Table: `users`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, AUTO_INCREMENT | Unique user identifier |
| `name` | VARCHAR(100) | NOT NULL | User full name |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | User email address |
| `password_hash` | VARCHAR(255) | NOT NULL | BCrypt encrypted password |
| `phone_number` | VARCHAR(20) | NOT NULL | Contact telephone |
| `role` | VARCHAR(30) | NOT NULL | User role (PATIENT, DOCTOR, etc.) |
| `is_verified` | BOOLEAN | DEFAULT FALSE | OTP verification flag |
| `is_banned` | BOOLEAN | DEFAULT FALSE | Account ban status |
| `created_at` | TIMESTAMP | NOT NULL | Record creation timestamp |

### Table: `pharmacies`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, AUTO_INCREMENT | Unique pharmacy identifier |
| `owner_id` | BIGINT | FK -> users(id) | Pharmacy owner user ID |
| `name` | VARCHAR(150) | NOT NULL | Commercial pharmacy name |
| `license_number` | VARCHAR(100) | NOT NULL, UNIQUE | State drug license number |
| `latitude` | DOUBLE | NOT NULL | Geographic latitude coordinate |
| `longitude` | DOUBLE | NOT NULL | Geographic longitude coordinate |
| `is_verified` | BOOLEAN | DEFAULT FALSE | Admin verification flag |

### Table: `system_configs`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, AUTO_INCREMENT | Config identifier |
| `config_key` | VARCHAR(80) | NOT NULL, UNIQUE | Configuration parameter key |
| `config_value` | VARCHAR(255) | NOT NULL | Dynamic parameter value |
| `description` | VARCHAR(255) | NULLABLE | Human-readable explanation |
| `updated_at` | TIMESTAMP | NOT NULL | Last update timestamp |
