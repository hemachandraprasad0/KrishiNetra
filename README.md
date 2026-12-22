# KrishiNetra
## Problem Statement

Farmers often struggle to identify crop leaf diseases early, and useful guidance, weather information, and crop health records are scattered across different sources.

## Solution

KrishiNetra is a simple web platform that helps farmers upload leaf images for AI-assisted disease screening, get practical bilingual (English/Kannada) recommendations, track detection history, and view local weather and risk insights in one place.

## Prerequisites

- Java 21+ 
- Maven 3.9+
- MySQL 8.0+ running on port `3306`
- Python 3.11+ with the existing `ai-server/.venv`
- Node.js 20+ and npm (for frontend dev/build)

---

## Database setup

Start MySQL, then run:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\schema.sql
```

The script creates database `krishinetra_app`, tables `users`, `farmers`, `crops`, `detections`, `recommendations`, and inserts sample crops. See `DATABASE_DOCUMENTATION.md`.

---

## Backend configuration

File: `backend/src/main/resources/application.properties`

```properties
db.url=jdbc:mysql://localhost:3306/krishinetra_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci
db.username=root
db.password=YOUR_MYSQL_PASSWORD
ai.server.base-url=http://localhost:8000
```

These values can also be overridden with environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

Start backend:

```powershell
cd backend
mvn spring-boot:run
```

Build jar:

```powershell
mvn clean package
java -jar target/krishinetra-backend-1.0.0.jar
```

Backend runs on `http://localhost:8080`.

---

## 5. AI service setup

Start the existing FastAPI server with its virtual environment:

```powershell
cd ai-server
.venv\Scripts\python.exe -m uvicorn server:app --host 127.0.0.1 --port 8000
```

Check health:

```powershell
Invoke-RestMethod http://localhost:8000/health
```

Expected: `model_loaded: true` if `model.pt` loads successfully. If model loading fails, the endpoint reports the error and Java returns a clear error instead of fake predictions.

The original route is preserved:

```
POST /api/v1/predict-leaf
```

It accepts multipart fields `crop_code` and `file`.

---

## 6. Frontend setup

```powershell
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173` and proxies `/api` and `/uploads` to backend port `8080`.

Production build:

```powershell
npm run build
```

---

## Full detection flow

1. User registers/logs in from React.
2. Backend stores/retrieves user in MySQL using JDBC.
3. User selects crop and uploads a leaf image in React.
4. Java `DetectionService` saves the file under `backend/uploads/`.
5. Java calls existing Python AI server via REST (`POST /api/v1/predict-leaf`).
6. Python loads the image, runs PyTorch inference, returns class label, disease name and confidence.
7. Java stores detection and recommendations in MySQL with JDBC.
8. React displays confidence, disease likelihood and bilingual recommendations.
9. Uploaded images are served at `/uploads/{filename}` by Spring Boot.

Manual end-to-end checklist:

```powershell
# Terminal 1 : AI
cd ai-server
.venv\Scripts\python.exe -m uvicorn server:app --host 127.0.0.1 --port 8000

# Terminal 2 : Backend
cd backend
mvn spring-boot:run

# Terminal 3 : Frontend
cd frontend
npm install
npm run dev
```

Then open `http://localhost:5173`, register, login, go to Detect, choose a crop, upload a leaf image and verify the result/history.
