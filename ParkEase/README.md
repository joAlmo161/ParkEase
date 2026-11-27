# ParkEase – Smart Parking Management System

**SW423 Design Patterns · Group Project**

ParkEase is a parking management website. **Customers** browse parking spots, see the exact price before booking, and manage their reservations. **Admins** monitor occupancy, add, edit and delete spots, change spot statuses and handle arrivals and completed stays.

The project's purpose is to show **five design patterns** working together in a real Java application:

| Pattern | Category | Used for |
|---------|----------|----------|
| Factory Method | Creational | Creating Regular / VIP / EV / Accessible parking spots |
| Facade | Structural | One call (`BookingFacade.bookSpot`) runs the whole 6-step booking |
| Strategy | Behavioral | Interchangeable pricing rules, including a 25 % peak-hour surcharge |
| Observer | Behavioral | Dashboards and notifications react to spot status changes |
| State | Behavioral | Each spot status allows only its valid actions and transitions |

All patterns are implemented in the **Java backend**. The React frontend only displays data and sends requests.

---

## Team members

| Student | Name | Student ID |
|---------|------|------------|
| Student 1 | Latifa Almaneea | 445009197 |
| Student 2 | Joud Almanea | 445009185 |
| Student 3 | Ghaida Almughamis | 445009177 |
| Student 4 | Aseel Alrassan | 445009158 |

---

## How to run

**Requirements:** macOS with **Java 17+** and **Node.js 20.19+** (or 22.12+). Maven does **not** need to be installed, because the project includes the Maven Wrapper (`mvnw`).

```bash
cd ~/Desktop/ParkEase
./start.sh
```

The script installs the frontend packages (first run only), builds and starts the Java backend on **port 8080**, starts the React app on **port 5173**, and opens **http://localhost:5173** in your browser.
The first run takes a few minutes while Maven downloads the Spring Boot libraries. Later runs take about 10 seconds.
Press **Ctrl+C** in the terminal to stop both servers.

<details>
<summary>Run the two parts by hand instead</summary>

```bash
# Terminal 1 – backend
cd backend && ./mvnw spring-boot:run

# Terminal 2 – frontend
cd frontend && npm install && npm run dev
```
</details>

**Run the design pattern tests:**

```bash
cd backend && ./mvnw test
```

### Switching between Customer and Admin
- The first screen asks you to **Continue as Customer** or **Continue as Admin**.
- Inside the app, use the **Customer | Admin** switch in the top-right corner. On a phone, open the ☰ menu and choose **Back to role selection**.
- There is no login. The customer is one fixed demo user, "Demo Customer".

---

## Technologies

| Layer | Technology |
|-------|------------|
| Backend | Java 17+, Spring Boot 4 (Spring Web MVC), Maven (wrapper), REST API |
| Storage | In memory only: `HashMap` (spots) and `ArrayList` (reservations). The data resets on restart. |
| Frontend | React 19, JavaScript, Vite, Tailwind CSS 4, Axios, Lucide React icons, Inter font |
| Tests | JUnit 5 (`DesignPatternsTest`, 14 tests) |

No database, authentication, Docker, WebSockets or external APIs are used.

---

## Folder structure

```
ParkEase/
├── start.sh                         # one-command startup for macOS
├── README.md
├── backend/                         # Spring Boot application
│   ├── pom.xml, mvnw
│   └── src/main/java/com/parkease/
│       ├── ParkEaseApplication.java
│       ├── model/                   # ParkingSpot (+4 subclasses), Reservation, enums
│       ├── patterns/
│       │   ├── factory/             # Factory Method
│       │   ├── facade/              # Facade
│       │   ├── strategy/            # Strategy
│       │   ├── observer/            # Observer
│       │   └── state/               # State
│       ├── service/                 # ParkingSpotService, PricingService, BookingValidator, NotificationService, DashboardService
│       ├── repository/              # in-memory storage
│       ├── controller/              # REST controllers, DTOs, error handler
│       ├── exception/
│       └── config/                  # sample data, demo customer
│   └── src/test/java/com/parkease/DesignPatternsTest.java
├── frontend/                        # React + Vite app
│   └── src/
│       ├── api/                     # Axios calls to the Java API
│       ├── components/              # layout, UI kit, toasts, activity feed
│       └── pages/                   # RoleSelect, customer/*, admin/*
└── docs/
    ├── DESIGN_PATTERNS.md           # full documentation + UML for every pattern
    ├── PATTERN_COMPARISON.md        # required pattern table + comparison
    ├── DEMO_SCRIPT.md               # 5-minute live demo
    ├── INSTRUCTOR_QA.md             # likely questions and answers
    └── ParkEase_Presentation.pptx   # presentation slides
```

---

## The design patterns – where they are

All paths are under `backend/src/main/java/com/parkease/`.

| Pattern | Main files | Pattern roles |
|---------|-----------|---------------|
| **Factory Method** | `patterns/factory/ParkingSpotCreator.java` + `RegularSpotCreator`, `VipSpotCreator`, `EvSpotCreator`, `AccessibleSpotCreator`; products in `model/` | Creator, Concrete Creators, Product (`ParkingSpot`), Concrete Products |
| **Facade** | `patterns/facade/BookingFacade.java` | Facade; subsystem = `BookingValidator`, `ParkingSpotService`, `PricingService`, `ReservationRepository`, `NotificationService` |
| **Strategy** | `patterns/strategy/*` | Strategy (`PricingStrategy`), 4 Concrete Strategies, Context (`PriceCalculator`), Client (`PricingService`) |
| **Observer** | `patterns/observer/*`, `model/ParkingSpot.java` | Subject (`SpotSubject` / `ParkingSpot`), Observer (`SpotObserver`), 3 Concrete Observers |
| **State** | `patterns/state/*`, `model/ParkingSpot.java` | Context (`ParkingSpot`), State (`SpotState`), 4 Concrete States |

Full explanations, UML class diagrams, trade-offs and examples are in [docs/DESIGN_PATTERNS.md](docs/DESIGN_PATTERNS.md).

### How to demonstrate each pattern

Keep the terminal visible: the backend prints a log line for every pattern step.

| Pattern | Do this in the app | You will see |
|---------|-------------------|--------------|
| **Factory Method** | Admin → Parking Spots → **Add spot** → EV, number `E01`, leave the price empty | A new EV spot at the EV default of 15 SAR. Console: `Created EV spot E01 using EvSpotCreator` |
| **Strategy** | Customer → Find Parking → **Book** a VIP spot, set 1 hour, start time 18:00 | The base price is 40 SAR (VIP bills a minimum of 2 h), plus 25 % peak surcharge = 50 SAR. The strategy name is shown under the price. |
| **Facade** | Confirm the booking above | Console: `step 1/6 … step 6/6` from `BookingFacade` |
| **Observer** | Right after booking: open the 🔔 bell, then Admin → Overview → *Recent activity* | Three observer reactions to one status change |
| **State** | Admin → Parking Spots → a **Reserved** spot → **Status** → *Start maintenance* | Refused: "Spot C02 is reserved, so it cannot be put into maintenance…". *Confirm arrival* works and the spot becomes Occupied. |

The full timed version is in [docs/DEMO_SCRIPT.md](docs/DEMO_SCRIPT.md).

### Sample data
12 spots are created at start-up through the same Factory Method creators the admin uses: A01–A03, B01–B02 Regular; B03, D03 Accessible; C01–C03 VIP; D01–D02 EV.
Starting state: **C02 Reserved**, **B01 Occupied**, **D02 Maintenance**, the rest Available. There are also 3 current and 4 past reservations.

### Pricing rules

| Type | Default rate | Rule |
|------|-------------|------|
| Regular | 10 SAR/h | rate × hours |
| Accessible | 10 SAR/h | rate × hours (reuses the Regular strategy) |
| VIP | 20 SAR/h | rate × hours, minimum 2 hours billed |
| EV | 15 SAR/h | rate × hours + 5 SAR charger fee |
| Peak hours (bookings starting 5 PM – 9 PM) | – | base price + 25 % |

---

## REST API

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/spots?type=&status=&maxPrice=` | List spots (all filters optional) |
| GET | `/api/spots/{id}` | Spot details |
| POST | `/api/spots` | Add a spot `{type, spotNumber, hourlyPrice?}` (Factory Method) |
| PUT | `/api/spots/{id}` | Edit number / price |
| DELETE | `/api/spots/{id}` | Delete (only Available or Maintenance spots) |
| PATCH | `/api/spots/{id}/status` | `{action: START_MAINTENANCE \| FINISH_MAINTENANCE \| CONFIRM_ARRIVAL \| COMPLETE_PARKING}` (State) |
| GET | `/api/reservations?scope=mine` | Reservations (all, or only the demo customer's) |
| POST | `/api/reservations/quote` | Price preview `{spotId, hours, startTime}` (Strategy) |
| POST | `/api/reservations` | Book (Facade) |
| POST | `/api/reservations/{id}/cancel` | Cancel an active reservation |
| POST | `/api/reservations/{id}/check-in` | Confirm the driver arrived |
| POST | `/api/reservations/{id}/complete` | Mark as completed |
| GET | `/api/dashboard/stats` | Statistics calculated from the backend data |
| GET | `/api/dashboard/activity` | What each observer has recorded |

Errors come back as JSON `{status, error, message}`: **400** for invalid input, **404** when something isn't found, **409** when a State refuses an action.

---

## Team contributions

Each student owns one area end to end (Java + React + slides). **Every student must still be able to explain all five patterns**, because the instructor questions each member individually about any pattern.

| Student | Patterns | Backend | Frontend | Presentation |
|---------|----------|---------|----------|--------------|
| **Latifa Almaneea** (445009197) | **Factory Method** | `patterns/factory`, spot model classes, `ParkingSpotService`, `ParkingSpotController`, sample data | Admin → Parking Spots page (table, add/edit/delete) | Project overview, Factory Method slides, demo step "Add spot" |
| **Joud Almanea** (445009185) | **Facade** | `BookingFacade`, `BookingValidator`, `ReservationRepository`, `ReservationController`, error handling | Find Parking + booking dialog, My Reservations | Facade slides, demo step "Confirm booking" |
| **Ghaida Almughamis** (445009177) | **Strategy** and **State** | `patterns/strategy`, `PricingService`, `patterns/state`, `InvalidStateTransitionException` | Price breakdown, admin status-change dialog | Strategy and State slides, the "Strategy vs State" comparison, demo steps on pricing and refused transitions |
| **Aseel Alrassan** (445009158) | **Observer** | `patterns/observer`, `NotificationService`, `DashboardService`, `DashboardController`, `DesignPatternsTest` | Admin and Customer overview dashboards, notification bell, Admin Reservations page | Observer slides, "How the patterns work together", conclusion, demo step "Observers react" |

**Shared by everyone:** reviewing each other's code, the UML diagrams, the pattern table, and rehearsing [docs/INSTRUCTOR_QA.md](docs/INSTRUCTOR_QA.md).

---

## Testing

- **Unit and integration tests:** `cd backend && ./mvnw test` runs 14 tests, at least one per pattern: valid and refused state transitions, observers notified and removed, every pricing rule including peak hours, the facade booking flow, and that a refused booking creates no reservation.
- **API checks:** every endpoint was exercised with valid and invalid input (wrong spot number, duplicate number, past start time, booking a reserved / occupied / maintenance spot, deleting a reserved spot, cancelling twice).
- **UI checks:** booking, cancelling, adding and deleting spots, status changes (valid and refused), completing reservations and the notification bell were tested in the browser at desktop and mobile widths.

## Limitations (by design, for a course demo)
- Data is stored in memory and resets when the backend restarts.
- There is no authentication. There is one fixed demo customer and an open admin view.
- A booking holds the spot from the moment it is made, even if its start time is later.
- Peak pricing depends only on the booking's start hour.
- Dashboards refresh after each action. There is no live push (WebSockets were out of scope).
- Notifications are simulated: they are shown in the app and printed to the console, and no email or SMS is sent.
