# MediLink – Deployment & Installation Guide

## 1. Environment Requirements

| Software | Version Required |
| :--- | :--- |
| **Java JDK** | OpenJDK 17 or higher |
| **Node.js** | Node.js v18.0.0 or higher |
| **npm** | v9.0.0 or higher |
| **Maven** | v3.8.0 or higher |
| **PostgreSQL** | v14.0 or higher (or H2 in-memory mode) |

---

## 2. Backend Installation & Run Guide

### Step 1: Navigate to Backend
```bash
cd backend
```

### Step 2: Configure Environment (`application.yml`)
Verify database connection details in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/medilink_db
    username: postgres
    password: postgrespassword
  jpa:
    hibernate:
      ddl-auto: update
```

### Step 3: Compile and Launch
```bash
mvn clean compile
mvn spring-boot:run
```
*Backend Spring Boot server initializes on port `8080`.*

---

## 3. Frontend Installation & Run Guide

### Step 1: Navigate to Frontend
```bash
cd frontend
```

### Step 2: Install Node Dependencies
```bash
npm install
```

### Step 3: Run Development Server
```bash
npm run dev
```
*Vite dev server starts on `http://localhost:5173`.*

---

## 4. Production Build & Docker Deployment

### Packaging Backend JAR
```bash
cd backend
mvn clean package -DskipTests
```
*Generated executable artifact: `target/backend-0.0.1-SNAPSHOT.jar`*

### Production Frontend Build
```bash
cd frontend
npm run build
```
*Production assets bundled into `frontend/dist/`*

### Docker Compose Deployment
```bash
docker-compose up --build -d
```
