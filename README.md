# TraceNest — Community Lost & Found Intelligence Platform

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/)
[![React](https://img.shields.io/badge/React-19.2.0-blue.svg)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.8.3-blue.svg)](https://www.typescriptlang.org/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4.2.1-38bdf8.svg)](https://tailwindcss.com/)
[![Leaflet](https://img.shields.io/badge/Leaflet-1.9.4-brightgreen.svg)](https://leafletjs.com/)
[![OpenPDF](https://img.shields.io/badge/OpenPDF-1.3.43-yellow.svg)](https://github.com/LibrePDF/OpenPDF)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)](LICENSE)

**TraceNest** is a full-stack, community-driven emergency intelligence and recovery platform designed to report, track, and locate missing persons, lost pets, and stolen or misplaced vehicles.

It unites a reactive **Spring Boot 3.2.5 (Java 25)** micro-service architecture with a modern **React 19 / TanStack Router** frontend, providing geolocation mapping, an automated **20KM Haversine radius notification engine**, multi-channel dispatch (in-app alerts, email, SMS), Cloudinary media management, and on-demand printable **PDF poster generation**.

---

## Sub-Project Documentation

For component-specific architecture and setup guides, refer to:
- 📖 [**Backend Documentation (`TraceNest-Backend/README.md`)**](TraceNest-Backend/README.md)
- 🎨 [**Frontend Documentation (`TraceNet-Frontend/README.md`)**](TraceNet-Frontend/README.md)

---

## System Architecture

```
                               +-------------------------------------+
                               |         TRACENEST PLATFORM          |
                               +-------------------------------------+
                                                  |
           +--------------------------------------+--------------------------------------+
           |                                                                             |
           v                                                                             v
+------------------------+                                                   +------------------------+
|   TraceNet-Frontend    |  <-- REST API (JSON / Multipart / Bearer JWT) --> |   TraceNest-Backend    |
| (React 19 / TanStack)  |                                                   | (Spring Boot / Java 25)|
+------------------------+                                                   +------------------------+
           |                                                                             |
           |-- TanStack Router & SSR                                                     |-- Spring Security + JWT
           |-- Tailwind CSS 4 Design System                                              |-- Spring Data JPA / Hibernate
           |-- Interactive Leaflet Maps (GPS)                                            |-- 20KM Haversine Proximity Matcher
           |-- Category Forms (Zod Validation)                                           |-- OpenPDF Poster Engine
           |-- Case Management & Status Toggles                                          |-- Async Notifications (Email/SMS)
           |-- Real-Time In-App Alert Feed                                               +------------------------+
           |                                                                             |            |
           +-----------------------------------------------------------------------------+            |
                                                                                         |            |
                                                                                         v            v
                                                                                +------------+ +-------------+
                                                                                | Cloudinary | |PostgreSQL DB|
                                                                                | (Media CDN)| | (JPA Store) |
                                                                                +------------+ +-------------+
```

---

## Repository Structure

```
TraceNest/
├── README.md                           # Master Project Documentation (This File)
├── datasets/                           # Reference datasets for testing and verification
│
├── TraceNest-Backend/                  # Spring Boot 3.2.5 & Java 25 REST Service
│   ├── README.md                       # Backend Architecture, API Specs, and Setup Guide
│   ├── pom.xml                         # Maven dependencies (OpenPDF, Cloudinary, Twilio, JWT, PostgreSQL)
│   └── src/
│       ├── main/java/com/tracenest/backend/
│       │   ├── Auth/                   # JWT Security, BCrypt, AuthController & AuthService
│       │   ├── Common/                 # Global exception handler, async config, DTO wrappers
│       │   ├── Notification/           # In-app notifications & Async Email/SMS delivery
│       │   ├── Report/                 # CRUD, search, map, stats, OpenPDF Poster, AI hook
│       │   ├── Subscription/           # Authenticated & public geo-subscriptions, Haversine 20KM
│       │   ├── Upload/                 # Cloudinary image upload and deletion
│       │   └── User/                   # Profile updates, password changes, avatar upload
│       └── test/java/                  # Automated unit test suite (15 tests passing)
│
└── TraceNet-Frontend/                  # React 19, TanStack Router & Tailwind CSS 4 Web App
    ├── README.md                       # Frontend Architecture, Routes, and Setup Guide
    ├── package.json                    # Node dependencies and scripts
    ├── vite.config.ts                  # Vite + TanStack Start configuration
    ├── backend.md                      # Complete API Contract Specification
    └── src/
        ├── components/                 # Maps (Leaflet), ReportCard, Navbar, Radix UI primitives
        ├── lib/                        # Auth context, geocoding helpers, report utilities
        ├── routes/                     # File-based routes (Public, Dashboard, My Reports, Edit, etc.)
        └── services/                   # Axios API client, typed DTOs, notification & report services
```

---

## Quick Start with Docker (One-Command Full-Stack Run) 🚀

Run the entire platform — PostgreSQL Database, Spring Boot Backend, and React Frontend — with a single command:

```bash
docker-compose up -d --build
```
*(Or `docker compose up -d --build` if using Docker Compose v2 CLI plugin)*

Once the containers start:
- 🌐 **Frontend UI**: [http://localhost:5173](http://localhost:5173)
- ⚙️ **Backend REST API**: [http://localhost:8080/api/v1](http://localhost:8080/api/v1)
- 🩺 **Health Check**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- 🗄️ **PostgreSQL Database**: `localhost:5432` (database: `tracenest`, user: `postgres`, password: `postgres`)

To view real-time logs across all services:
```bash
docker-compose logs -f
```

To stop all services:
```bash
docker-compose down
```

---

## Local Development (Without Docker)
- **Java**: JDK 25 installed and configured (`java -version`)
- **Node.js**: Node v20.x or v24.x (`node -v`)
- **Package Manager**: npm 10+ (`npm -v`)
- **Database**: PostgreSQL 14+ running on port `5432`
- **Maven**: Apache Maven 3.9+ (`mvn -v`)

---

### 2. Database Initialization
Ensure your PostgreSQL service is running. Create the database `tracenest` before starting the backend:
```sql
-- Connect via psql or pgAdmin and run:
CREATE DATABASE tracenest;
```

---

### 3. Start the Backend API
```powershell
cd TraceNest-Backend
mvn clean compile
mvn spring-boot:run
```
The REST API will start on: **`http://localhost:8080`**

To verify all backend unit and integration tests:
```powershell
mvn test
```
*(All 15 automated tests execute and pass with 0 failures, 0 errors).*

---

### 4. Start the Frontend Application
```powershell
cd TraceNet-Frontend
npm install
npm run dev
```
The web application will launch at: **`http://localhost:5173`**

To build the optimized production client and SSR bundle:
```powershell
npm run build
```

---

## Configuration & Environment Variables

Copy or export the following environment variables (or configure them in `TraceNest-Backend/src/main/resources/application.properties`):

| Variable | Description | Default / Example | Required for MVP |
|---|---|---|:---:|
| `PORT` | Backend server port | `8080` | No |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/tracenest` | No |
| `SPRING_DATASOURCE_USERNAME` | PostgreSQL Username | `postgres` | Yes |
| `SPRING_DATASOURCE_PASSWORD` | PostgreSQL Password | `postgres` | Yes |
| `APP_JWT_SECRET` | 256-bit Base64 JWT Secret | `VGhpcyBpcyBhIHZlcnkgc2VjdXJlIHNlY3JldCBrZXkgZm9yIEpXVA==` | No |
| `CLOUDINARY_CLOUD_NAME` | Cloudinary Cloud Name | `demo` *(safe fallback enabled)* | Optional |
| `CLOUDINARY_API_KEY` | Cloudinary API Key | `mock_key` *(safe fallback enabled)* | Optional |
| `CLOUDINARY_API_SECRET` | Cloudinary API Secret | `mock_secret` *(safe fallback enabled)* | Optional |
| `MAIL_USERNAME` | Gmail / SMTP Username | `your_email@gmail.com` | Optional |
| `MAIL_PASSWORD` | Gmail App Password | `your_app_password` | Optional |
| `TWILIO_ACCOUNT_SID` | Twilio Account SID | `mock_sid` | Optional |
| `TWILIO_AUTH_TOKEN` | Twilio Auth Token | `mock_token` | Optional |
| `TWILIO_PHONE_NUMBER` | Twilio Phone Number | `+15733633511` | Optional |

---

## Complete End-to-End User Journeys

### 1. Case Owner Journey
1. **Sign Up & Profile**: User registers via `/register`, logs in via `/login`, and accesses their `/profile` to upload an avatar.
2. **File Report**: Navigates to `/reports/new`, selects a category (`person`, `pet`, `lost-vehicle`, `stolen-vehicle`), uploads 1–5 photos, uses the **GPS** button to auto-detect coordinates (or drops a pin on the Leaflet map), enters identifying attributes, and submits.
3. **Notification Fan-out**: The backend saves the report, uploads photos to Cloudinary, runs the 20KM Haversine radius engine, and automatically notifies matching community subscribers via in-app alert, email, and SMS.
4. **Case Management**:
   - Opens `/my-reports` to monitor all active cases.
   - Downloads an official A4 printable PDF poster (`/reports/:id/poster`) for physical postering.
   - Edits report details or adjustments to the location pin (`/reports/:id/edit`).
   - Updates status to `Found` and then `Resolved` via immediate status toggles.
   - Deletes the report when resolved (automatically pruning Cloudinary images and notifications).

### 2. Community Member Journey
1. **Browse & Filter**: Opens `/reports` to search cases by keywords (`q`), category tabs, status, and city.
2. **Map View**: Navigates to `/reports/map` to view active cases plotted as color-coded pins (Blue = Missing, Green = Found, Gold = Resolved) with click-to-preview cards.
3. **Report Dossier**: Views full report (`/reports/:id`) with photo gallery, description, details grid, and Google Maps directions link.
4. **Direct Contact**: Contacts the reporter via one-click phone dialer or email.

### 3. Local Alert Subscriber Journey
1. **Subscribe**: Community member visits `/subscribe` without creating an account.
2. **Location & Contact**: Enters their name, email, phone number, and drops a home/work location pin.
3. **SMS Verification**: Enters the 6-digit OTP sent via Twilio to verify mobile alerts.
4. **Emergency Alerts**: Whenever a missing person, lost pet, or stolen vehicle is filed within 20KM of their pin, they receive immediate email and SMS alerts containing the title, description, and direct link.

---

## Key Technical Achievements

1. **20KM Haversine Geofence**: High-precision spherical distance calculation filtering subscribers in realtime without requiring specialized PostGIS extensions.
2. **Automated PDF Poster Generation**: Integrated OpenPDF rendering printable A4 posters complete with high-contrast alert banners, embedded Cloudinary photos, attribute grids, reward callouts, and platform QR/links.
3. **Stateless Scalable Security**: Bearer JWT tokens with refresh rotation, BCrypt encryption, and strict owner authorization checks protecting every mutation.
4. **Zero Production Mocks**: All mock services (`mock-data.ts`, fake notification arrays, stub subscription endpoints) have been replaced with live database-backed operations.
5. **Next Semester AI Readiness**: An asynchronous `AiProcessingService` hook runs post-creation without injecting synthetic results, establishing clean boundaries for future CLIP vision embeddings, SBERT vector search, and OCR plate recognition.

---

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
