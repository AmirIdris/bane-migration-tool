# Bane - Client Migration Tool

An internal tool for migrating clients from **LegacyCRM** to **NewConnect** system.

## 📋 Table of Contents

- [Overview](#overview)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Features](#features)
- [Technical Decisions](#technical-decisions)

## 🎯 Overview

Bane is a full-stack web application that provides a simple and intuitive interface for migrating clients from a legacy CRM system to a new platform. The application features a Spring Boot REST API backend and a Vue.js + Vuetify frontend.

## 🛠 Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **Maven** - Build tool and dependency management
- **Lombok** - Reduce boilerplate code

### Frontend
- **Vue 3** - Progressive JavaScript framework
- **Vuetify 3** - Material Design component framework
- **Vite** - Build tool and development server
- **Axios** - HTTP client for API calls

## ✅ Prerequisites

Before running this application, ensure you have the following installed:

- **Java Development Kit (JDK) 17 or higher**
  - Check: `java -version`
  - Download: https://adoptium.net/

- **Maven 3.6 or higher** (or use the included Maven wrapper)
  - Check: `mvn -version`
  - Download: https://maven.apache.org/download.cgi

- **Node.js 18 or higher**
  - Check: `node -v`
  - Download: https://nodejs.org/

- **npm 9 or higher** (comes with Node.js)
  - Check: `npm -v`

## 📁 Project Structure

```
timed-technical-test/
├── backend/                          # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/inpart/bane/
│   │   │   │   ├── BaneApplication.java      # Main application class
│   │   │   │   ├── config/
│   │   │   │   │   └── WebConfig.java        # CORS and web configuration
│   │   │   │   ├── controller/
│   │   │   │   │   └── MigrationController.java  # REST API endpoints
│   │   │   │   ├── model/
│   │   │   │   │   └── Client.java           # Client entity
│   │   │   │   ├── service/
│   │   │   │   │   └── ClientService.java    # Business logic
│   │   │   │   └── exception/
│   │   │   │       ├── ClientNotFoundException.java
│   │   │   │       ├── ClientAlreadyMigratedException.java
│   │   │   │       ├── ErrorResponse.java
│   │   │   │       └── GlobalExceptionHandler.java
│   │   │   └── resources/
│   │   │       └── application.properties    # Application configuration
│   │   └── test/                             # Test files
│   └── pom.xml                               # Maven configuration
│
├── frontend/                         # Vue.js frontend
│   ├── src/
│   │   ├── components/
│   │   │   ├── LegacyClientsTable.vue        # Legacy clients table
│   │   │   └── MigratedClientsTable.vue      # Migrated clients table
│   │   ├── services/
│   │   │   └── api.js                        # API service layer
│   │   ├── App.vue                           # Main application component
│   │   └── main.js                           # Application entry point
│   ├── index.html                            # HTML entry point
│   ├── vite.config.js                        # Vite configuration
│   └── package.json                          # npm dependencies
│
└── README.md                         # This file
```

## 🚀 Getting Started

### 1. Backend Setup

#### Option A: Using Maven Wrapper (Recommended)

```bash
# Navigate to backend directory
cd backend

# Build the project (Windows)
mvnw.cmd clean install

# Build the project (Mac/Linux)
./mvnw clean install

# Run the application (Windows)
mvnw.cmd spring-boot:run

# Run the application (Mac/Linux)
./mvnw spring-boot:run
```

#### Option B: Using Installed Maven

```bash
# Navigate to backend directory
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend server will start on **http://localhost:8080**

#### Verify Backend is Running

Open your browser or use curl:
```bash
curl http://localhost:8080/api/legacy/clients
```

### 2. Frontend Setup

Open a **new terminal window** (keep the backend running):

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend application will start on **http://localhost:5173**

### 3. Access the Application

Open your web browser and navigate to:
```
http://localhost:5173
```

You should see the Bane Client Migration Tool dashboard with:
- Legacy clients table under the left Tab
- Migrated clients table under the right Tab
- Statistics cards showing client counts

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Endpoints

#### 1. Get Legacy Clients

**Request:**
```http
GET /api/legacy/clients?search={searchTerm}
```

**Query Parameters:**
- `search` (optional): Filter clients by name, email, or company

**Response:**
```json
[
  {
    "id": 1,
    "name": "John Smith",
    "email": "john.smith@acmecorp.com",
    "company": "Acme Corporation",
    "migrated": false,
    "migratedAt": null
  }
]
```

**Status Codes:**
- `200 OK`: Success

---

#### 2. Get Migrated Clients

**Request:**
```http
GET /api/new/clients?search={searchTerm}
```

**Query Parameters:**
- `search` (optional): Filter clients by name, email, or company

**Response:**
```json
[
  {
    "id": 1,
    "name": "John Smith",
    "email": "john.smith@acmecorp.com",
    "company": "Acme Corporation",
    "migrated": true,
    "migratedAt": "2025-11-09T14:30:00"
  }
]
```

**Status Codes:**
- `200 OK`: Success

---

#### 3. Migrate Client

**Request:**
```http
POST /api/migrate/{id}
```

**Path Parameters:**
- `id`: Client ID to migrate

**Response:**
```json
{
  "id": 1,
  "name": "John Smith",
  "email": "john.smith@acmecorp.com",
  "company": "Acme Corporation",
  "migrated": true,
  "migratedAt": "2025-11-09T14:30:00"
}
```

**Status Codes:**
- `200 OK`: Migration successful
- `404 NOT FOUND`: Client not found
- `409 CONFLICT`: Client already migrated

**Error Response Example:**
```json
{
  "timestamp": "2025-11-09T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Client with ID 999 not found",
  "path": "/api/migrate/999"
}
```

## ✨ Features

### Core Features

✅ **Legacy Clients View**
- Display all non-migrated clients in a data table
- Each client shows:  Name, Email, Company
- Migrate button for each client

✅ **Migrated Clients View**
- Display all migrated clients
- Shows migration timestamp
- Status indicators

✅ **Client Migration**
- One-click migration from legacy to new system
- Updates both tables in real-time
- Logs migration events to console

✅ **Error Handling**
- Client not found errors
- Already migrated errors
- User-friendly error messages

### Bonus Features

🎁 **Search & Filter**
- Real-time search across all client fields
- Debounced search for performance
- Works on both legacy and migrated clients

🎁 **Confirmation Dialog**
- Confirms migration action before execution
- Shows client details in confirmation popup
- Prevents accidental migrations

🎁 **Visual Feedback**
- Success/error snackbar notifications
- Loading states during API calls
- Animated UI elements

🎁 **Migration Timestamps**
- Tracks exact time of migration
- Displays relative time (e.g., "2 hours ago")
- Formatted date/time display

🎁 **Auto-Refresh**
- Automatically refreshes both tables after migration
- Manual refresh button in app bar
- Real-time data synchronization

🎁 **Enhanced UI/UX**
- Modern Material Design interface
- Gradient color themes
- Icons and chips for visual clarity
- Responsive layout (works on mobile/tablet/desktop)
- Statistics dashboard cards
- Smooth animations and transitions

🎁 **Comprehensive Logging**
- Request/response logging in browser console
- Server-side logging of all operations
- Detailed error tracking

## 🧠 Technical Decisions

### Backend Architecture

**1. In-Memory Storage**
- Used `ConcurrentHashMap` for thread-safe operations
- Initialized with sample data on application startup

**2. Service Layer Pattern**
- Separated business logic from controllers
- Single responsibility principle
- Easy to test and maintain

**3. Global Exception Handling**
- Centralized error handling with `@RestControllerAdvice`
- Consistent error response format
- Proper HTTP status codes

**4. CORS Configuration**
- Enabled for local development
- Configured for common Vue development ports (5173, 3000)

**5. Lombok Integration**
- Reduces boilerplate code
- Clean and readable entity classes
- Builder pattern for flexible object creation

### Frontend Architecture

**1. Component-Based Structure**
- Reusable table components
- Clear separation of concerns
- Easy to extend and maintain

**2. Composition API (Vue 3)**
- Modern Vue.js approach
- Better TypeScript support
- More flexible and readable

**3. Axios for HTTP**
- Interceptors for logging
- Centralized API configuration
- Better error handling than fetch

**4. Vuetify 3**
- Material Design components out of the box
- Responsive by default
- Rich component library (data tables, dialogs, snackbars)

**5. Debounced Search**
- Prevents excessive API calls
- Better user experience
- Optimized performance

**6. Ref Exposure Pattern**
- Parent component can refresh child tables
- Clean component communication
- Avoids prop drilling

### Code Quality

- **Clean Code**: Meaningful variable/function names
- **Documentation**: JSDoc comments for all major functions
- **Error Handling**: Try-catch blocks with proper error messages
- **Logging**: Console logs for debugging and monitoring
- **Code Organization**: Logical file structure and separation

## 🧪 Testing the Application

### Manual Testing Steps

1. **Start both backend and frontend servers**

2. **View Legacy Clients**
   - Verify 8 sample clients are displayed
   - Test search functionality

3. **Migrate a Client**
   - Click "Migrate" button
   - Confirm migration in dialog
   - Verify success notification appears
   - Check client appears in "Migrated Clients" table
   - Verify migration timestamp is displayed

4. **Error Testing**
   - Try to migrate the same client again
   - Verify error notification appears
   - Check console for error message

5. **Search Testing**
   - Search for client by name
   - Search by email
   - Search by company
   - Verify results update correctly

6. **Refresh Testing**
   - Click refresh button in app bar
   - Verify both tables reload


## 🚧 Future Enhancements

While this is a complete working solution, here are potential enhancements:

- **Database Integration**: PostgreSQL or MySQL for persistent storage
- **Authentication**: Spring Security with JWT tokens
- **Batch Migration**: Migrate multiple clients at once
- **Migration History**: Detailed audit log of all migrations
- **Rollback Feature**: Ability to undo migrations
- **Export Functionality**: Export client lists to CSV/Excel
- **Advanced Filtering**: Date range, company filters, etc.
- **Unit Tests**: JUnit tests for backend, Vitest for frontend
- **Docker Support**: Containerization for easy deployment
- **CI/CD Pipeline**: Automated testing and deployment

## 📝 Notes


- No authentication/authorization is implemented
- Data is stored in memory and will be lost on application restart
- CORS is configured for local development only

## 👨‍💻 Development Time

- **Estimated Duration**: 2-4 hours
- **Actual Duration**: ~2 hours


**Built with ❤️ for Inpart**

