# ParkEase – Design Pattern Documentation

SW423 Design Patterns · Group Project

ParkEase uses **five** design patterns, all implemented in the **Java backend**:

| # | Pattern | Category | One-line purpose in ParkEase |
|---|---------|----------|------------------------------|
| 1 | Factory Method | Creational | Create the right kind of parking spot without `new VipSpot()` scattered around |
| 2 | Facade | Structural | One call (`bookSpot`) runs the whole 6-step booking process |
| 3 | Strategy | Behavioral | Each pricing rule lives in its own class and can be swapped |
| 4 | Observer | Behavioral | Dashboards and notifications react when a spot changes status |
| 5 | State | Behavioral | Each status decides which actions are allowed and what comes next |

All paths below are relative to `backend/src/main/java/com/parkease/`.

The UML diagrams are written in Mermaid. They render on GitHub, in VS Code (with the *Markdown Preview Mermaid Support* extension), or at https://mermaid.live. Every class, method and arrow in them exists in the code.

---

## 1. Factory Method (Creational)

### 1.1 Problem it solves in ParkEase
ParkEase has four kinds of spot: Regular, VIP, EV and Accessible. Each has its own default price and features. Spots are created in two places: the admin "Add spot" form and the sample data loader. Without a pattern, both places would need code like this:

```java
if (type == VIP)      spot = new VipSpot();
else if (type == EV)  spot = new EvSpot();
else if ...
spot.setSpotNumber(...); spot.setHourlyPrice(...);   // repeated everywhere
```

### 1.2 What would happen without it
- The `if/else` on type would be copied wherever spots are created.
- Adding a fifth type (e.g. "Motorbike") would mean editing every one of those places, which is tested code.
- The shared creation steps (check the number format, set the price) could drift apart between copies.

### 1.3 Why this pattern fits
The lecture (Week 2) says to use Factory Method when **"a fixed workflow must build different products"**. That is exactly our case:
- **The fixed workflow** is: validate the spot number → build the spot → set number → set price (custom or default). It lives once, in `ParkingSpotCreator.createParkingSpot()`.
- **The one decision that varies** is which class to instantiate. Each subclass makes it by overriding `createSpot()`.

### 1.4 Why not a simpler alternative?
- **Simple Factory** (one class with a `switch`): the lecture calls it "an idiom, not a GoF pattern". A new type still means editing the switch.
- **Abstract Factory**: used for *families* of products that must match. We create one product at a time, so it would be over-engineering.
- With Factory Method, a new type means **adding** two classes (`MotorbikeSpot` and `MotorbikeSpotCreator`). No existing class is edited (Open/Closed principle). Spring finds the new creator automatically, because `ParkingSpotService` receives `List<ParkingSpotCreator>`.

### 1.5 Trade-offs
- More classes: four creators plus four products.
- Something still has to pick the creator for a requested type. We use a `Map<ParkingType, ParkingSpotCreator>` that is filled automatically from the creator beans.

### 1.6 Main classes

| Role | Class |
|------|-------|
| Creator (abstract) | `ParkingSpotCreator` – `createParkingSpot()` (workflow), `createSpot()` (factory method) |
| Concrete creators | `RegularSpotCreator`, `VipSpotCreator`, `EvSpotCreator`, `AccessibleSpotCreator` |
| Product (abstract) | `ParkingSpot` |
| Concrete products | `RegularSpot`, `VipSpot`, `EvSpot`, `AccessibleSpot` |
| Client | `ParkingSpotService.createSpot()` |

### 1.7 UML

```mermaid
classDiagram
    direction LR
    class ParkingSpotCreator {
        <<abstract>>
        +createParkingSpot(spotNumber, customHourlyPrice) ParkingSpot
        #createSpot()* ParkingSpot
        +getType()* ParkingType
    }
    class RegularSpotCreator { #createSpot() ParkingSpot }
    class VipSpotCreator { #createSpot() ParkingSpot }
    class EvSpotCreator { #createSpot() ParkingSpot }
    class AccessibleSpotCreator { #createSpot() ParkingSpot }

    class ParkingSpot {
        <<abstract>>
        -id: Long
        -spotNumber: String
        -hourlyPrice: double
        +getType()* ParkingType
        +getDefaultHourlyPrice()* double
        +getFeatures()* List~String~
    }
    class RegularSpot
    class VipSpot
    class EvSpot
    class AccessibleSpot

    class ParkingSpotService {
        -creators: Map~ParkingType, ParkingSpotCreator~
        +createSpot(type, spotNumber, hourlyPrice) ParkingSpot
    }

    ParkingSpotCreator <|-- RegularSpotCreator
    ParkingSpotCreator <|-- VipSpotCreator
    ParkingSpotCreator <|-- EvSpotCreator
    ParkingSpotCreator <|-- AccessibleSpotCreator
    ParkingSpot <|-- RegularSpot
    ParkingSpot <|-- VipSpot
    ParkingSpot <|-- EvSpot
    ParkingSpot <|-- AccessibleSpot
    RegularSpotCreator ..> RegularSpot : creates
    VipSpotCreator ..> VipSpot : creates
    EvSpotCreator ..> EvSpot : creates
    AccessibleSpotCreator ..> AccessibleSpot : creates
    ParkingSpotService --> ParkingSpotCreator : uses
```

### 1.8 How the classes interact
1. The admin submits `{ type: "VIP", spotNumber: "E01" }` to `POST /api/spots`.
2. `ParkingSpotController` calls `ParkingSpotService.createSpot(VIP, "E01", null)`.
3. The service looks up the creator for `VIP` and gets `VipSpotCreator`.
4. It calls `creator.createParkingSpot("E01", null)`. This is the workflow in the parent class.
5. The workflow validates `E01`, then calls `createSpot()`. `VipSpotCreator` overrides it and returns `new VipSpot()`.
6. The workflow sets the number and the price. No custom price was sent, so it uses `VipSpot.getDefaultHourlyPrice()`, which is 20 SAR.
7. The service registers the observers and saves the spot.

### 1.9 Example
Admin → Parking Spots → **Add spot** → VIP, "E01", price left empty. The result is a VIP spot with a price of 20 SAR. The backend console shows:
```
Created VIP spot E01 using VipSpotCreator (3 observers registered)
```

### 1.10 Files
- `patterns/factory/ParkingSpotCreator.java`
- `patterns/factory/RegularSpotCreator.java`, `VipSpotCreator.java`, `EvSpotCreator.java`, `AccessibleSpotCreator.java`
- `model/ParkingSpot.java`, `model/RegularSpot.java`, `model/VipSpot.java`, `model/EvSpot.java`, `model/AccessibleSpot.java`
- Client: `service/ParkingSpotService.java` (`createSpot`)

---

## 2. Facade (Structural)

### 2.1 Problem it solves in ParkEase
Booking a spot takes six steps across several classes, in a fixed order:

1. validate the request (`BookingValidator`)
2. find the spot (`ParkingSpotService`)
3. calculate the price (`PricingService`, which uses Strategy)
4. check availability and change the status (the spot's State object; this also notifies the Observers)
5. save the reservation (`ReservationRepository`)
6. send the confirmation (`NotificationService`)

### 2.2 What would happen without it
`ReservationController` would need all five services injected and would run the six steps itself. It would be long, hard to test, and tightly coupled to every service. The sample data loader also books spots, so the same six steps would be copied there. If the order ever changed (for example, check availability before pricing), every copy would have to change.

### 2.3 Why this pattern fits
The lecture (Week 5) gives the Facade trigger as **"a common task needs many calls in a fixed order"** and describes the pattern as "one simple door onto a subsystem". `BookingFacade.bookSpot(request, customer)` is that door. The controller makes one call.

### 2.4 Why not a simpler alternative?
- **Leaving the code in the controller** is the problem described above.
- **Mediator** coordinates objects that talk to *each other* in many directions. Our services do not talk to each other; one client simply needs a simple entry point. Facade is the simpler fit.
- **Adapter** changes an interface into a different one. We are not converting an interface, we are simplifying many into one.

### 2.5 Trade-offs
- The facade can grow into a "god class" if every operation is added to it. We keep it to the reservation lifecycle: `quote`, `bookSpot`, `cancelReservation`, `confirmArrival` and `completeReservation`.
- It does **not** hide the subsystem. Admin maintenance calls `ParkingSpotService` directly, which the lecture says is allowed ("advanced clients may still use it directly").

### 2.6 Main classes

| Role | Class |
|------|-------|
| Facade | `BookingFacade` |
| Subsystem | `BookingValidator`, `ParkingSpotService`, `PricingService`, `ReservationRepository`, `NotificationService`, plus `ParkingSpot` (State) |
| Client | `ReservationController` (and `SampleDataInitializer`) |

### 2.7 UML

```mermaid
classDiagram
    direction LR
    class ReservationController {
        +book(BookingRequest) Reservation
        +cancel(id) Reservation
        +checkIn(id) Reservation
        +complete(id) Reservation
    }
    class BookingFacade {
        +quote(BookingRequest) PriceQuote
        +bookSpot(BookingRequest, customerName) Reservation
        +cancelReservation(id) Reservation
        +confirmArrival(id) Reservation
        +completeReservation(id) Reservation
    }
    class BookingValidator { +validate(BookingRequest) }
    class ParkingSpotService { +getSpot(id) ParkingSpot }
    class PricingService { +quote(spot, hours, startTime) PriceQuote }
    class ReservationRepository { +save(Reservation) Reservation }
    class NotificationService { +send(title, message, category) }
    class ParkingSpot { +reserve() }

    ReservationController --> BookingFacade : one call
    BookingFacade --> BookingValidator : 1 validate
    BookingFacade --> ParkingSpotService : 2 find spot
    BookingFacade --> PricingService : 3 price
    BookingFacade --> ParkingSpot : 4 reserve()
    BookingFacade --> ReservationRepository : 5 save
    BookingFacade --> NotificationService : 6 confirm
```

### 2.8 How the classes interact
`ReservationController.book()` contains one line: `return bookingFacade.bookSpot(request, DemoCustomer.NAME);`.
Inside, the facade runs the six steps in order. If any step fails, for example `spot.reserve()` throws because the spot is under maintenance, the later steps never run, so no reservation is created.

### 2.9 Example
Customer → Find Parking → C01 → Confirm. The backend console prints:
```
BookingFacade: booking request from Demo Customer for spot id 7
  step 1/6 - request validated
  step 2/6 - spot C01 found, current status AVAILABLE
  step 3/6 - price calculated: 50.0 SAR
  step 4/6 - spot C01 is now RESERVED
  step 5/6 - reservation R-1009 created
  step 6/6 - confirmation sent
```

### 2.10 Files
- `patterns/facade/BookingFacade.java`
- Subsystem: `service/BookingValidator.java`, `service/ParkingSpotService.java`, `service/PricingService.java`, `repository/ReservationRepository.java`, `service/NotificationService.java`
- Client: `controller/ReservationController.java`

---

## 3. Strategy (Behavioral)

### 3.1 Problem it solves in ParkEase
Each spot type is priced differently:

| Type | Rule (implemented in) |
|------|------------------------|
| Regular | rate × hours (`RegularPricingStrategy`) |
| Accessible | same rule as Regular (reuses `RegularPricingStrategy`) |
| VIP | rate × hours, **minimum 2 hours billed** (`VIPPricingStrategy`) |
| EV | rate × hours **+ 5 SAR charger fee** (`EVPricingStrategy`) |
| Any type, starting 5 PM – 9 PM | base price **+ 25 %** (`PeakHourPricingStrategy`) |

Default hourly rates: Regular 10, VIP 20, EV 15, Accessible 10 SAR. The admin can edit a spot's rate.

### 3.2 What would happen without it
All the rules would sit in one method with a large `if/else`:
```java
if (type == VIP) price = rate * Math.max(hours, 2);
else if (type == EV) price = rate * hours + 5;
else price = rate * hours;
if (isPeak) price *= 1.25;
```
Every new rule (a weekend discount, a monthly pass) would edit this tested method. The peak rule is also tangled with every base rule.

### 3.3 Why this pattern fits
The lecture (Week 7) says to use Strategy when **"one behaviour has several versions and may change at runtime"**. Pricing has several versions, and it changes at runtime: when the start time is in peak hours, `PricingService` calls `calculator.setStrategy(new PeakHourPricingStrategy(base))`.

### 3.4 Why not a simpler alternative?
- **An `if/else` chain** is the problem above.
- **A price field per type** cannot express "minimum 2 hours" or "+5 SAR fee". Those are *algorithms*, not numbers.
- **Peak pricing without duplication:** `PeakHourPricingStrategy` holds the base strategy and multiplies its result by 1.25. The Regular, VIP and EV rules are written once and reused, both in peak and off-peak hours.

### 3.5 Trade-offs
- More small classes, and the client (`PricingService`) must know which strategy to choose.
- `PeakHourPricingStrategy` wraps another strategy, so structurally it resembles a Decorator. We present it as a Strategy because it implements `PricingStrategy` and is chosen at runtime by the client. We are open about this similarity (see Q&A).

### 3.6 Main classes

| Role | Class |
|------|-------|
| Strategy (interface) | `PricingStrategy` |
| Concrete strategies | `RegularPricingStrategy`, `VIPPricingStrategy`, `EVPricingStrategy`, `PeakHourPricingStrategy` |
| Context | `PriceCalculator` (HAS-A strategy, `setStrategy()`, `calculate()`) |
| Client | `PricingService` (chooses the strategy) |

### 3.7 UML

```mermaid
classDiagram
    direction LR
    class PricingStrategy {
        <<interface>>
        +calculatePrice(hourlyRate, hours) double
        +getName() String
        +getDescription() String
    }
    class RegularPricingStrategy
    class VIPPricingStrategy { -MINIMUM_HOURS = 2 }
    class EVPricingStrategy { -CHARGER_FEE = 5.0 }
    class PeakHourPricingStrategy {
        +SURCHARGE = 0.25
        -baseStrategy: PricingStrategy
    }
    class PriceCalculator {
        -strategy: PricingStrategy
        +setStrategy(PricingStrategy)
        +calculate(hourlyRate, hours) double
    }
    class PricingService {
        -strategyByType: Map~ParkingType, PricingStrategy~
        +quote(spot, hours, startTime) PriceQuote
        +isPeakHour(startTime) boolean
    }

    PricingStrategy <|.. RegularPricingStrategy
    PricingStrategy <|.. VIPPricingStrategy
    PricingStrategy <|.. EVPricingStrategy
    PricingStrategy <|.. PeakHourPricingStrategy
    PeakHourPricingStrategy o--> PricingStrategy : wraps base
    PriceCalculator o--> PricingStrategy : HAS-A
    PricingService ..> PriceCalculator : creates and sets strategy
```

### 3.8 How the classes interact
1. `PricingService.quote(spot, hours, start)` picks the base strategy for the spot's type from its map.
2. It creates a `PriceCalculator` (the context) with that strategy and calculates the base amount.
3. If the start hour is between 17 and 20 inclusive (5 PM to before 9 PM), it **swaps** the strategy: `calculator.setStrategy(new PeakHourPricingStrategy(base))`.
4. It calculates again and returns a `PriceQuote` (base amount, surcharge, total, strategy name). The customer sees this before confirming.

### 3.9 Example
EV spot D01, 2 hours, starting at 18:00:
- `EVPricingStrategy`: 15 × 2 + 5 = **35 SAR**
- `PeakHourPricingStrategy (on EVPricingStrategy)`: 35 × 1.25 = **43.75 SAR**

This is checked in `DesignPatternsTest.strategy_peakHourAdds25PercentWithoutDuplicatingTheBaseRule`.

### 3.10 Files
- `patterns/strategy/PricingStrategy.java`
- `patterns/strategy/RegularPricingStrategy.java`, `VIPPricingStrategy.java`, `EVPricingStrategy.java`, `PeakHourPricingStrategy.java`
- `patterns/strategy/PriceCalculator.java`
- Client: `service/PricingService.java`

---

## 4. Observer (Behavioral)

### 4.1 Problem it solves in ParkEase
When a spot changes status, several parts of the system must react:
- the **admin dashboard** "Recent activity" log records every change
- the **customer dashboard** "Availability updates" feed records only changes into or out of *Available*
- the **notification service** sends a (simulated) notification

### 4.2 What would happen without it
`ParkingSpot` would have to call each component by name:
```java
adminDashboard.log(...); customerDashboard.update(...); notificationService.send(...);
```
That is the "first attempt" from the Week 7 lecture: concrete class names inside the subject. A new listener (an SMS service, for example) would mean editing `ParkingSpot`, and listeners could not be added or removed at runtime.

### 4.3 Why this pattern fits
The lecture's trigger is **"several objects must react to one change, and the set of them varies"**. `ParkingSpot` (the subject) only knows `List<SpotObserver>`. It never names a concrete observer.

### 4.4 Why not a simpler alternative?
- **Direct calls**: tight coupling, as described above.
- **Having the React app poll and work out what changed**: business logic would move into the frontend, which the project rules forbid, and nothing would be notified in Java.
- **Spring application events**: they would work, but they hide the pattern inside the framework. Writing our own `SpotSubject` and `SpotObserver` interfaces (as the lecture recommends instead of the deprecated `java.util.Observable`) shows the roles clearly.

### 4.5 Trade-offs (from the lecture)
- The order of notification is not defined, so we never rely on it.
- **Lapsed listener:** an observer that is never removed leaks memory. `ParkingSpotService.deleteSpot()` calls `removeObserver` for every observer.
- `update()` runs "with no visible cause", which makes debugging harder. Each observer logs a line to the console to help.

### 4.6 Main classes

| Role | Class |
|------|-------|
| Subject (interface) | `SpotSubject` |
| Concrete subject | `ParkingSpot` |
| Observer (interface) | `SpotObserver` |
| Concrete observers | `AdminDashboardObserver`, `CustomerDashboardObserver`, `NotificationObserver` |
| Registration | `ParkingSpotService.createSpot()` registers all observers; `deleteSpot()` removes them |

We use **push + pull**: `update(spot, previousStatus)`. The spot passes itself (observers *pull* `spot.getStatus()` and `spot.getType()`) and *pushes* the previous status, which the spot no longer knows after the change.

### 4.7 UML

```mermaid
classDiagram
    direction LR
    class SpotSubject {
        <<interface>>
        +registerObserver(SpotObserver)
        +removeObserver(SpotObserver)
        +notifyObservers(previousStatus)
    }
    class SpotObserver {
        <<interface>>
        +update(ParkingSpot spot, SpotStatus previousStatus)
    }
    class ParkingSpot {
        -observers: List~SpotObserver~
        +setState(SpotState)
    }
    class AdminDashboardObserver {
        -recentActivity: List~ActivityEntry~
        +getRecentActivity()
    }
    class CustomerDashboardObserver {
        -availabilityUpdates: List~ActivityEntry~
        +getAvailabilityUpdates()
    }
    class NotificationObserver {
        -notificationService: NotificationService
    }
    class NotificationService { +send(title, message, category) }

    SpotSubject <|.. ParkingSpot
    SpotObserver <|.. AdminDashboardObserver
    SpotObserver <|.. CustomerDashboardObserver
    SpotObserver <|.. NotificationObserver
    ParkingSpot o--> "*" SpotObserver : notifies
    NotificationObserver --> NotificationService
```

### 4.8 How the classes interact
1. A State object calls `spot.setState(new ReservedState(spot))`.
2. `setState` saves the previous status, changes the state, **and then** calls `notifyObservers(previous)`. The order "state first, then notify" follows the lecture.
3. Each observer reacts in its own way. The admin observer logs everything, the customer observer ignores Reserved→Occupied, and the notification observer sends a message.
4. React reads the results through `GET /api/dashboard/activity` after each action. No WebSockets are used.

### 4.9 Example
Booking C01 prints three lines, one from each observer, with no observer named inside `ParkingSpot`:
```
AdminDashboardObserver    : Admin activity log updated: Spot C01 changed from Available to Reserved
CustomerDashboardObserver : Customer availability feed updated: VIP spot C01 is no longer available
NotificationService       : Notification sent: Spot C01 is now Reserved - ...
```
The test `observer_allRegisteredObserversAreNotifiedAndRemovedOnesAreNot` shows that a removed observer is no longer notified.

### 4.10 Files
- `patterns/observer/SpotSubject.java`, `patterns/observer/SpotObserver.java`
- `patterns/observer/AdminDashboardObserver.java`, `CustomerDashboardObserver.java`, `NotificationObserver.java`, `ActivityEntry.java`
- Subject: `model/ParkingSpot.java` (`registerObserver`, `removeObserver`, `notifyObservers`, `setState`)
- Registration: `service/ParkingSpotService.java`

---

## 5. State (Behavioral)

### 5.1 Problem it solves in ParkEase
A spot behaves differently depending on its status. "Reserve" is fine when the spot is Available, but must be refused when it is Reserved, Occupied or in Maintenance. The allowed transitions are:

```mermaid
stateDiagram-v2
    [*] --> Available
    Available --> Reserved : reserve()
    Reserved --> Available : cancelReservation()
    Reserved --> Occupied : confirmArrival()
    Occupied --> Available : completeParking()
    Available --> Maintenance : startMaintenance()
    Maintenance --> Available : finishMaintenance()
```

Any other action (booking a maintenance spot, reserving a reserved spot, putting an occupied spot into maintenance) must be refused with a clear message.

### 5.2 What would happen without it
Every method would repeat the same `switch` on a status field, which is the gumball-machine "first attempt" from Week 9:
```java
void reserve() {
  if (status == MAINTENANCE) error(...);
  else if (status == RESERVED) error(...);
  else if (status == OCCUPIED) error(...);
  else status = RESERVED;
}
// ...the same four branches in confirmArrival(), completeParking(), startMaintenance()...
```
The transition rules would be scattered, and a new status (e.g. "Closed") would mean editing every method.

### 5.3 Why this pattern fits
The lecture's trigger is **"the same methods behave differently per status"**. With State:
- `ParkingSpot` (the context) has **no if/switch on status**. It only delegates: `public void reserve() { state.reserve(); }`.
- Each status is a class, and each class overrides **only the actions it allows**. Everything else is refused by the default method in `SpotState`.
- The **state object decides the next state**: `AvailableState.reserve()` calls `spot.setState(new ReservedState(spot))`.

### 5.4 Why not a simpler alternative?
- **An enum plus switch statements** is the scattered-rules problem above.
- **Strategy** looks the same in UML, but the lecture tells them apart by *who decides* and *how often*. With Strategy the **client picks** the algorithm. With State the **states pick their successor**, and it changes constantly as the spot is used.

### 5.5 Trade-offs
- Four state classes plus the abstract base class.
- The transitions are spread over the state classes. To counter that, every class has a header comment listing its allowed transitions, and the diagram above shows the whole machine.

### 5.6 Main classes

| Role | Class |
|------|-------|
| Context | `ParkingSpot` |
| State (abstract) | `SpotState` – every action refused by default, `canBeDeleted()` |
| Concrete states | `AvailableState`, `ReservedState`, `OccupiedState`, `MaintenanceState` |
| Error | `InvalidStateTransitionException` → HTTP 409 with a readable message |

### 5.7 UML

```mermaid
classDiagram
    direction LR
    class ParkingSpot {
        -state: SpotState
        +reserve()
        +cancelReservation()
        +confirmArrival()
        +completeParking()
        +startMaintenance()
        +finishMaintenance()
        +canBeDeleted() boolean
        +getStatus() SpotStatus
        +setState(SpotState)
    }
    class SpotState {
        <<abstract>>
        #spot: ParkingSpot
        +getStatus()* SpotStatus
        +reserve()
        +cancelReservation()
        +confirmArrival()
        +completeParking()
        +startMaintenance()
        +finishMaintenance()
        +canBeDeleted() boolean
        #refuse(action)
    }
    class AvailableState {
        +reserve()
        +startMaintenance()
        +canBeDeleted() true
    }
    class ReservedState {
        +cancelReservation()
        +confirmArrival()
    }
    class OccupiedState { +completeParking() }
    class MaintenanceState {
        +finishMaintenance()
        +canBeDeleted() true
    }

    ParkingSpot o--> SpotState : delegates to
    SpotState <|-- AvailableState
    SpotState <|-- ReservedState
    SpotState <|-- OccupiedState
    SpotState <|-- MaintenanceState
```

### 5.8 How the classes interact
1. `BookingFacade` calls `spot.reserve()`.
2. `ParkingSpot.reserve()` calls `state.reserve()` and nothing else.
3. If the state is `AvailableState`, it calls `spot.setState(new ReservedState(spot))`, which also triggers the observers.
4. If the state is `MaintenanceState`, the inherited `SpotState.reserve()` calls `refuse("be reserved")`. This throws `InvalidStateTransitionException("Spot D02 is under maintenance, so it cannot be reserved.")`, which the API returns as HTTP 409. No observer is notified, because the state did not change.

### 5.9 Example
Admin → Parking Spots → C02 (Reserved) → **Status** → "Start maintenance". The dialog shows:
> Spot C02 is reserved, so it cannot be put into maintenance (only an available spot can be).

Choosing "Confirm arrival" instead succeeds, and C02 becomes Occupied.

### 5.10 Files
- `patterns/state/SpotState.java`
- `patterns/state/AvailableState.java`, `ReservedState.java`, `OccupiedState.java`, `MaintenanceState.java`
- Context: `model/ParkingSpot.java`
- `exception/InvalidStateTransitionException.java`, `controller/GlobalExceptionHandler.java`

---

## 6. How the five patterns work together

`ParkingSpot` is where three patterns meet. It is the **Product** of Factory Method, the **Context** of State and the **Subject** of Observer.

```mermaid
sequenceDiagram
    actor Customer
    participant RC as ReservationController
    participant BF as BookingFacade (Facade)
    participant PS as PricingService (Strategy)
    participant Spot as ParkingSpot (State context / Subject)
    participant St as AvailableState (State)
    participant Obs as 3 Observers

    Customer->>RC: POST /api/reservations
    RC->>BF: bookSpot(request)
    BF->>BF: 1 validate, 2 find spot
    BF->>PS: 3 quote(spot, hours, start)
    PS-->>BF: PriceQuote (VIP + Peak strategy)
    BF->>Spot: 4 reserve()
    Spot->>St: state.reserve()
    St->>Spot: setState(new ReservedState)
    Spot->>Obs: notifyObservers(AVAILABLE)
    BF->>BF: 5 save reservation, 6 send confirmation
    BF-->>RC: Reservation R-10xx
```

The spot itself was created earlier by a **Factory Method** creator (`VipSpotCreator`), which is also where the observers were registered on it.

## 7. Where the patterns can be seen in tests
`backend/src/test/java/com/parkease/DesignPatternsTest.java` has at least one test per pattern (14 tests in total). Run them with `cd backend && ./mvnw test`.
