# ILP Coursework 3: Real-Time Drone Operations Dashboard

## Overview

This project is a **Real-Time Drone Operations Dashboard for Medical Emergency Dispatch** - a React-based frontend integrated with a Spring Boot backend to visualize and manage drone delivery operations across Edinburgh. The system serves as an operational tool for dispatch operators managing medical drone deliveries.

## Project Description

The dashboard provides real-time visualization and monitoring capabilities for drone-based medical delivery systems, featuring:

- **Real-time Flight Visualization**: Animated drone movements along calculated flight paths on an interactive map
- **Weather Integration**: Live weather data from Open-Meteo API with intelligent 10-minute TTL caching
- **Operational Monitoring**: Real-time drone availability status and completion tracking
- **Safety Management**: Weather-based safety alerts and restricted airspace visualization
- **Smart Batch Management**: Individual drones can start new assignments immediately upon completion
- **Interactive Map Interface**: Leaflet.js-based visualization of Edinburgh with restricted zones

## Dashboard Demo
- Detailed explanation of the inspiration and implementation of the dashboard: [Dashboard System Explanation (PDF)](dashboard_explanation.pdf)
- Video demonstrating how to use the dashboard: https://www.youtube.com/watch?v=EuAMxyuHcWk

## Technology Stack

### Backend
- **Framework:** Spring Boot 3.4.3
- **Java Version:** 21 (Amazon Corretto)
- **Build Tool:** Maven 3.9.9
- **Key Dependencies:** Spring Web, Spring Boot Actuator

### Frontend
- **Framework:** React 18
- **Build Tool:** Vite
- **Mapping Library:** Leaflet.js (react-leaflet wrapper)
- **Styling:** CSS3 with custom animations
- **Key Dependencies:**
    - `react-leaflet`: React components for Leaflet maps
    - `leaflet`: Interactive mapping library
    - `@vitejs/plugin-react`: Vite plugin for React support

### Infrastructure
- **Containerization:** Docker
- **Orchestration:** Docker Compose
- **Web Server:** Nginx (for production frontend)

## Prerequisites

Ensure you have the following installed on your system:

- **Docker Desktop** (for Method 1)
- **Java 21** or higher (for Method 2)
- **Node.js 18** or higher (for Method 2)
- **Maven 3.9+** (for Method 2)
- **IntelliJ IDEA** (recommended for Method 2)

## Project Structure

```
ILP3/
├── backend/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           └── uk/ac/ed/acp/cw2/
│   │               ├── Application.java
│   │               ├── controller/
│   │               │   ├── DroneController.java
│   │               │   └── ServiceController.java
│   │               ├── service/
│   │               │   ├── DroneService.java
│   │               │   ├── PathService.java
│   │               │   └── GeometricService.java
│   │               ├── model/
│   │               └── config/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── Dashboard.jsx          # Main orchestrator component
│   │   │   ├── MapView.jsx            # Leaflet map with drone visualization
│   │   │   ├── DroneMarker.jsx        # Individual drone marker component
│   │   │   ├── ActiveFlightsPanel.jsx # Real-time flight status display
│   │   │   ├── PredictionsPanel.jsx   # ETA and availability predictions
│   │   │   ├── ControlPanel.jsx       # Delivery planning interface
│   │   │   └── WeatherPanel.jsx       # Weather monitoring display
│   │   ├── services/
│   │   │   ├── apiService.js          # Backend API integration
│   │   │   ├── weatherService.js      # Open-Meteo weather API
│   │   │   └── predictionService.js   # ETA calculations
│   │   ├── utils/
│   │   │   └── droneAnimator.js       # Flight path animation engine
│   │   ├── App.jsx                     # Root component
│   │   ├── App.css                     # Global styles and animations
│   │   └── main.jsx                    # Application entry point
│   ├── public/
│   ├── package.json
│   ├── vite.config.js
│   ├── .dockerignore
│   └── Dockerfile
├── docker-compose.yml
└── README.md
```

---

## Method 1: Running with Docker (Recommended)

This is the easiest and most consistent way to run the application.

### Step 1: Ensure Docker Desktop is Running

1. Start Docker Desktop
2. Wait for the Docker engine to be fully running (whale icon in system tray)

### Step 2: Navigate to Project Directory

```bash
cd /path/to/AirMedsDashboard
```

### Step 3: Build and Run with Docker Compose

```bash
docker-compose up --build
```

This command will:
- Build both backend and frontend Docker images
- Create a network for container communication
- Start both containers
- Display logs from both services

### Step 4: Access the Application

- **Frontend Dashboard:** http://localhost:3000
- **Backend API:** http://localhost:8080

### Step 5: Stop the Application

Press `Ctrl+C` in the terminal, or run:

```bash
docker-compose down
```

### Optional: Run in Detached Mode

To run containers in the background:

```bash
docker-compose up -d
```

To view logs:

```bash
docker-compose logs -f
```

---

## Method 2: Running in Development Mode

This method is useful for development and debugging.

### Backend Setup

1. **Open Project in IntelliJ IDEA**
    - Open the `backend` folder as a project
    - Wait for Maven to download dependencies

2. **Configure Run Configuration**
    - Right-click on `Application.java` (main class)
    - Select "Run 'Application'"
    - The backend will start on port 8080

3. **Verify Backend is Running**
    - Open browser to http://localhost:8080/actuator/health
    - You should see: `{"status":"UP"}`


### Frontend Setup

1. **Navigate to Frontend Directory**

```bash
cd frontend
```

2. **Install Dependencies**

```bash
npm install
```

3. **Start Development Server**

```bash
npm run dev
```

The development server will start on port 3000

4. **Access the Application**
    - Open browser to http://localhost:3000 (or the port shown in terminal)
    - The frontend will proxy API requests to http://localhost:8080

### Note on Development Mode

In development mode:
- Backend runs on port 8080
- Frontend runs on port 3000
- Hot module replacement (HMR) is enabled
- Changes to code are reflected immediately

---

## API Endpoints

The backend provides the following REST API endpoints:

### Drone Management
- `GET /api/v1/drones` - Get all available drones
- `GET /api/v1/drones/{droneId}/availability` - Check specific drone availability

### Service Points
- `GET /api/v1/servicePoints` - Get all service points

### Restricted Areas
- `GET /api/v1/restrictedAreas` - Get restricted flight zones

### Delivery Path Calculation
- `POST /api/v1/calcDeliveryPath` - Calculate optimal delivery route
    - Request body: Delivery requirements including date, time, and medical items

### Geometric Services
- `POST /api/v1/isInRegion` - Check if coordinates are within a region
- `POST /api/v1/nextPosition` - Calculate next position along flight path

---

## Frontend Architecture

The frontend is built with a modular React architecture using nine main components:

### Core Components

#### 1. **Dashboard.jsx** - Main Orchestrator
- Central state management for all drone operations
- Coordinates API calls to backend
- Manages batch processing and flight animations
- Handles real-time updates and status tracking

#### 2. **MapView.jsx** - Visualization Engine
- Leaflet.js-based interactive map centered on Edinburgh
- Renders drone markers at real-time positions
- Draws flight path polylines
- Displays restricted airspace zones as polygon overlays
- Shows completion markers for finished deliveries

#### 3. **DroneMarker.jsx** - Individual Drone Component
- Custom drone markers with status-based icons
- Real-time position updates
- Visual status indicators (flying, delivering, returning, completed)
- CSS-based animations (float, pulse effects)

#### 4. **ActiveFlightsPanel.jsx** - Flight Monitoring
- Real-time list of active drone operations
- Progress tracking with percentage completion
- Status updates (in-flight, delivering, returning)
- Individual drone details and current position

#### 5. **PredictionsPanel.jsx** - Operational Intelligence
- Estimated Time of Arrival (ETA) calculations
- Drone availability forecasting
- Route optimization metrics
- Weather impact predictions

#### 6. **ControlPanel.jsx** - Delivery Planning
- Interactive delivery request interface
- Service point selection
- Medical item specification
- Date/time scheduling
- Batch delivery creation

#### 7. **WeatherPanel.jsx** - Environmental Monitoring
- Real-time weather conditions display
- Safety alerts for hazardous conditions
- Wind speed and precipitation monitoring
- Weather-based flight recommendations

### Service Layer

#### apiService.js
- REST API integration with Spring Boot backend
- Endpoint wrappers for all backend services
- Error handling and response formatting

#### weatherService.js
- Open-Meteo API integration
- 10-minute TTL caching mechanism
- Weather data parsing and formatting
- Rate limit management (reduces API calls to 2% of limits)

#### predictionService.js
- ETA calculation algorithms
- Route analysis and optimization
- Availability prediction logic
- Performance metrics computation

### Animation Engine

#### droneAnimator.js
- Smooth flight path interpolation
- Frame-by-frame position calculation
- Animation speed control (100ms updates)
- Waypoint navigation logic
- Status transition management (flying → delivering → returning)

### Styling

#### App.css
- Global application styles
- Component-specific CSS classes
- Drone animation keyframes:
    - `droneFloat`: Gentle hovering effect
    - `pulse`: Status indicator animation
- Responsive layout definitions
- Color scheme and theming

---

## Key Features Explained

### 1. Real-Time Drone Animation
The dashboard animates drone movements along calculated flight paths, updating positions every 100ms to create smooth, realistic flight visualization.

### 2. Weather Integration
- Fetches weather data from Open-Meteo API
- Implements 10-minute caching to reduce API calls to 2% of available limits
- Displays weather-based safety alerts for flight operations

### 3. Drone Availability Management
- Real-time status updates showing which drones are available, in-flight, or completing deliveries
- Smart batch management allowing drones to immediately start new assignments

### 4. Interactive Map
- Leaflet.js-based map centered on Edinburgh
- Visual representation of restricted airspace zones
- Click-to-plan delivery routes
- Real-time drone position markers

### 5. Operational Dashboard
- Delivery completion tracking
- Weather condition monitoring
- Flight path visualization
- Safety alert system

---

## Component Data Flow

The application follows a unidirectional data flow pattern:

```
User Interaction (ControlPanel)
        ↓
Dashboard State Update
        ↓
API Call to Backend (apiService)
        ↓
Backend Processing & Response
        ↓
Dashboard Receives Batch Data
        ↓
DroneAnimator Calculates Positions
        ↓
MapView Renders Visual Updates
        ↓
ActiveFlightsPanel Shows Status
```

### Animation Pipeline

```
Dashboard.startBatchAnimations()
        ↓
For each drone in batch:
    ├─→ Extract flight path waypoints
    ├─→ Create animation state in activeDrones
    └─→ Start animation loop (100ms intervals)
              ↓
        DroneAnimator.calculatePosition()
              ├─→ Interpolate between waypoints
              ├─→ Update progress percentage
              └─→ Detect status transitions
                      ↓
              Dashboard setState update
                      ↓
              MapView re-renders
                      ├─→ Update DroneMarker positions
                      ├─→ Redraw flight paths
                      └─→ Trigger CSS animations
```

---

## Troubleshooting

### Docker Issues

**Port Already in Use**
```bash
# Stop all Docker containers
docker stop $(docker ps -aq)

# Then restart
docker-compose up
```

**Cannot Connect to Docker Daemon**
- Ensure Docker Desktop is running
- Check Docker service status in system tray

**Image Build Fails**
```bash
# Clean build
docker-compose build --no-cache
docker-compose up
```

### Development Mode Issues

**Backend Won't Start**
- Check Java version: `java -version` (should be 21+)
- Verify port 8080 is not in use
- Check Maven dependencies are downloaded

**Frontend Won't Start**
- Verify Node.js version: `node -v` (should be 18+)
- Delete `node_modules` and reinstall:
  ```bash
  rm -rf node_modules
  npm install
  ```
- Check if port 3000 is available

**API Requests Failing**
- Ensure backend is running on port 8080
- Check CORS configuration
- Verify API endpoints in browser: http://localhost:8080/api/v1/drones

---

## Docker Image Submission

For coursework submission, Docker images have been saved as tar files:

### Creating Tar Files

```bash
# Save backend image
docker save -o ilp3-backend.tar ilp3-backend

# Save frontend image
docker save -o ilp3-frontend.tar ilp3-frontend
```

### Loading Tar Files (for markers)

```bash
# Load backend image
docker load -i ilp3-backend.tar

# Load frontend image
docker load -i ilp3-frontend.tar

# Run with docker-compose
docker-compose up
```

---

## Development Notes

### Defensive Programming Techniques
- 500ms delays ensure React state updates complete before animations
- Comprehensive error handling for API failures
- Graceful degradation when weather API is unavailable

### Architecture Decisions
- Separation of concerns: Components handle specific visualization aspects
- Clean integration between frontend and backend via REST API
- Nginx reverse proxy for API routing in production

### Performance Optimizations
- Weather data caching reduces API calls by 98%
- Efficient state management in React
- Batch processing for delivery assignments

---

## Known Limitations

1. **Proof of Concept**: This is a demonstration system, not a production-ready application
2. **Weather API**: Limited to 10,000 requests per day (cached to manage limits)
3. **Map Scope**: Currently focused on Edinburgh area
4. **Browser Compatibility**: Tested primarily on Chrome/Edge

---

## Academic Integrity Statement

This project was completed as part of the Informatics Large Practical course at the University of Edinburgh. While AI tools were permitted and utilized for CW3, all design decisions, architecture, and implementation choices were made by the student.

---

## Acknowledgments

- **Open-Meteo API** for weather data
- **Leaflet.js** for mapping capabilities
- **Spring Boot** and **React** communities for excellent documentation
- **University of Edinburgh** for the course framework and specifications

---

*Last Updated: December 2025*