# ParkEase – Design Pattern Table and Comparison

## 1. The required pattern table (as asked in the project requirements)

| Pattern | Category | Problem it solves in our system | Why this pattern | Classes / files |
|---------|----------|----------------------------------|------------------|-----------------|
| **Factory Method** | Creational | Four spot types (Regular, VIP, EV, Accessible) need different classes, default prices and features. Without it, `if (type == VIP) new VipSpot()…` would be repeated wherever spots are created, and a new type would mean editing tested code. | The parent creator owns the fixed creation workflow; each subclass decides only which class to build. A new type = two new classes, nothing edited. Simple Factory would still need a switch to be edited. | `ParkingSpotCreator.java`, `RegularSpotCreator.java`, `VipSpotCreator.java`, `EvSpotCreator.java`, `AccessibleSpotCreator.java`, `ParkingSpot.java` + 4 spot subclasses |
| **Facade** | Structural | Booking needs 6 steps in a fixed order across 5 classes (validate, find spot, price, change status, save, notify). Without it the controller would be large and coupled to every service, and the steps would be copied wherever a booking is made. | Gives one simple door – `bookSpot()` – onto the booking subsystem. The controller makes one call. The subsystem is still reachable directly (admin maintenance uses it). | `BookingFacade.java`, `BookingValidator.java`, `PricingService.java`, `ParkingSpotService.java`, `ReservationRepository.java`, `NotificationService.java`, `ReservationController.java` |
| **Strategy** | Behavioral | Each spot type has its own pricing rule (VIP minimum 2 h, EV +5 SAR fee) and peak hours add 25 %. Without it, one big `if/else` holds every formula and grows with every new rule. | Each rule is its own interchangeable class. The context's strategy is swapped at runtime for peak hours. Peak pricing wraps the base strategy, so no rule is duplicated. | `PricingStrategy.java`, `RegularPricingStrategy.java`, `VIPPricingStrategy.java`, `EVPricingStrategy.java`, `PeakHourPricingStrategy.java`, `PriceCalculator.java`, `PricingService.java` |
| **Observer** | Behavioral | When a spot's status changes, the admin activity log, the customer availability feed and the notification service must all react. Without it `ParkingSpot` would call each one by name and need editing for every new listener. | Decouples `ParkingSpot` from its listeners: it only knows `List<SpotObserver>`. New observers are added without changing `ParkingSpot`; observers are removed when a spot is deleted. | `SpotSubject.java`, `SpotObserver.java`, `ParkingSpot.java`, `AdminDashboardObserver.java`, `CustomerDashboardObserver.java`, `NotificationObserver.java` |
| **State** | Behavioral | A spot's allowed actions depend on its status (a maintenance spot cannot be booked, an occupied spot cannot be reserved). Without it, every method repeats a switch on status and the transition rules are scattered. | Each status is a class that allows only its valid actions and chooses the next state. `ParkingSpot` has no if/switch on status; invalid actions are refused with a clear message. | `SpotState.java`, `AvailableState.java`, `ReservedState.java`, `OccupiedState.java`, `MaintenanceState.java`, `ParkingSpot.java` |

All files are under `backend/src/main/java/com/parkease/` (patterns in `patterns/<name>/`, products and context in `model/`).

## 2. Comparison of the five patterns

| | Factory Method | Facade | Strategy | Observer | State |
|---|---|---|---|---|---|
| **Category** | Creational | Structural | Behavioral | Behavioral | Behavioral |
| **Question it answers** | *Which class do we create?* | *How do we make a complicated task simple to call?* | *Which algorithm runs?* | *Who must be told about a change?* | *What is allowed right now, and what comes next?* |
| **Key mechanism** | Inheritance: subclass overrides `createSpot()` | Composition: facade holds the subsystem services | Composition: context HAS-A strategy | One subject holds a list of observers | Context HAS-A state; state replaces itself |
| **Relationship** | 1 creator → 1 product | 1 facade → many services | 1 context → 1 strategy | 1 subject → many observers | 1 context → 1 current state |
| **Who decides?** | The concrete creator | The facade (fixed order) | The **client** (`PricingService`) | The subject decides *when*; each observer decides *how* to react | The **state objects** decide the next state |
| **When does it change?** | When a spot is created | Never (fixed workflow) | Per booking (peak or not) | Observers can register / unregister at runtime | Constantly, as the spot is used |
| **Extending it** | New spot type = new product + new creator | New booking step = edit only the facade | New pricing rule = new strategy class | New listener = new observer class | New status = new state class |
| **ParkEase trigger** | Admin adds a spot | Customer books a spot | Price quote / booking | Any status change | Book, cancel, arrive, complete, maintenance |

## 3. Patterns that are easy to confuse

| Pair | How we tell them apart in ParkEase |
|------|-----------------------------------|
| **Strategy vs State** | Same UML shape. In **Strategy** the *client* (`PricingService`) chooses the algorithm, and the strategy never replaces itself. In **State** the *state object* chooses the next state (`AvailableState.reserve()` → `ReservedState`), and it changes constantly. |
| **Facade vs Mediator** | Our facade is a one-way entry point for a client. The subsystem classes do not talk to each other through it. A Mediator would coordinate peers that communicate in many directions. |
| **Factory Method vs Simple Factory** | A Simple Factory is one class with a switch, which must be edited for each new type. Our Factory Method uses a subclass per type, so adding a type edits nothing. |
| **Observer vs State** | State **controls** whether a change is allowed. Observer **reacts** after a change has happened. A refused transition notifies nobody. |
| **PeakHourPricingStrategy vs Decorator** | It wraps another `PricingStrategy`, which looks like a Decorator. We count it as a concrete Strategy chosen at runtime by the client, and we do not claim Decorator as a sixth pattern. |
