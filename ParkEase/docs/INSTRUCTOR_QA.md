# ParkEase – Possible Instructor Questions and Simple Answers

Every team member should be able to answer **all** of these, not only the questions about the part they built.
Paths are relative to `backend/src/main/java/com/parkease/`.

---

## General

**Q: What is ParkEase in one sentence?**
A parking website where customers view and book spots and admins manage spots and reservations. It's built to show five design patterns in a Spring Boot (Java) backend.

**Q: Where is the business logic, in React or in Java?**
All of it is in Java. React only displays data and sends requests. Prices, availability checks, status rules and notifications all happen in the backend, and the frontend only shows the results.

**Q: Why five patterns when four are required?**
Each one solves a real problem in our system. We also wanted to show the Strategy-vs-State difference with both patterns in the same project.

**Q: How do the patterns work together?**
`ParkingSpot` is the meeting point. It's the **product** of Factory Method, the **context** of State and the **subject** of Observer. A booking goes: controller → **Facade** → **Strategy** prices it → **State** checks and changes the status → **Observer** notifies everyone.

---

## Factory Method

**Q: Why did you choose Factory Method?**
We have four kinds of spot, and the class must be chosen when a spot is created. The creation steps (validate number, set price) are always the same, and only the class changes. The lecture's rule is "a fixed workflow must build different products", which fits exactly.

**Q: What problem would appear if you removed it?**
Every place that creates spots (the admin form and the sample data) would need `if (type == VIP) new VipSpot() …`. Adding a type would mean editing all of them.

**Q: Show where it is and trace one call.**
`ParkingSpotService.createSpot()` → `creators.get(EV)` gives `EvSpotCreator` → `createParkingSpot("E01", null)` (in `patterns/factory/ParkingSpotCreator.java`) → it calls the factory method `createSpot()` → `EvSpotCreator` returns `new EvSpot()` → the workflow sets the number and the default price of 15.

**Q: How is it different from Simple Factory and Abstract Factory?**
A Simple Factory is one class with a switch, which you edit for every new type. Factory Method lets a *subclass* decide, so you add a class instead. Abstract Factory creates *families* of related products. We only create one product at a time.

**Q: Isn't the `Map<ParkingType, ParkingSpotCreator>` just a Simple Factory?**
The map only *selects which creator to use*. Spring fills it automatically from all creator beans, so it never needs editing. The *creation* itself is done by the factory method in each subclass.

**Q: How would you add a "Motorbike" spot?**
Add `MOTORBIKE` to `ParkingType`, create `MotorbikeSpot extends ParkingSpot` and `MotorbikeSpotCreator extends ParkingSpotCreator` (annotated `@Component`), and add a pricing strategy mapping. No controller or service logic changes.

---

## Facade

**Q: What problem does the Facade solve?**
Booking needs six steps across five classes in a fixed order. Without the facade, `ReservationController` would do all of it and depend on every service.

**Q: What happens if you remove it?**
The controller grows, becomes hard to test, and the six steps get copied into every place that books a spot (the controller and the sample data loader).

**Q: Trace one call through it.**
`ReservationController.book()` → `BookingFacade.bookSpot()` → `validator.validate()` → `spotService.getSpot()` → `pricingService.quote()` → `spot.reserve()` → `reservationRepository.save()` → `notificationService.send()`.

**Q: Does the Facade hide the subsystem?**
No. The lecture says a facade simplifies but does not hide. For example, `ParkingSpotController` calls `ParkingSpotService.startMaintenance()` directly.

**Q: Facade vs Mediator vs Adapter?**
Facade gives one simple entry point to a client. A Mediator coordinates objects that talk to each other. An Adapter converts one interface into another. Our services don't talk to each other, and we aren't converting anything, so Facade is the right fit.

**Q: How would you add "send an invoice after booking"?**
Add an `InvoiceService` and one line in `BookingFacade.bookSpot()`. The controller doesn't change.

---

## Strategy

**Q: Why Strategy for pricing?**
Pricing has several versions (Regular, VIP minimum 2 h, EV +5 SAR fee, peak +25 %), and the version can change at runtime. Each rule is its own class instead of one big if/else.

**Q: What happens without it?**
One method with an if/else for every type and the peak rule mixed in. Each new rule would edit that tested method.

**Q: Where does the strategy change at runtime?**
In `service/PricingService.java`: `calculator.setStrategy(new PeakHourPricingStrategy(baseStrategy))` when the start hour is between 5 PM and 9 PM.

**Q: How do you avoid duplicating the base rule in peak pricing?**
`PeakHourPricingStrategy` holds the base strategy and returns `base.calculatePrice(...) * 1.25`. The VIP or EV rule is written only once.

**Q: Isn't PeakHourPricingStrategy a Decorator?**
Structurally it wraps another object of the same interface, like a Decorator. Its *intent* here is to be an interchangeable pricing algorithm that the client picks at runtime, so we present it as a Strategy. We don't claim Decorator as an extra pattern.

**Q: Who is the Context?**
`PriceCalculator`. It HAS-A `PricingStrategy`, delegates `calculate()` to it, and has `setStrategy()`. `PricingService` is the client that chooses the strategy.

**Q: How would you add a weekend discount?**
Create `WeekendDiscountPricingStrategy implements PricingStrategy` (it could wrap a base strategy like the peak one) and choose it in `PricingService` when the date is Friday or Saturday.

---

## Observer

**Q: Why Observer?**
Several components (admin activity log, customer feed, notifications) must react when a spot changes status, and `ParkingSpot` shouldn't know them by name.

**Q: What happens without it?**
`ParkingSpot` would call `adminDashboard.log()`, `customerFeed.add()` and `notifier.send()` directly. Adding an SMS sender would mean editing `ParkingSpot`.

**Q: Who is the Subject and who are the Observers?**
Subject: `ParkingSpot` (implements `SpotSubject`, holds `List<SpotObserver>`). Observers: `AdminDashboardObserver`, `CustomerDashboardObserver` and `NotificationObserver`.

**Q: Where are observers registered and removed?**
`ParkingSpotService.createSpot()` registers all of them on each new spot. `deleteSpot()` removes them, which avoids the "lapsed listener" problem from the lecture.

**Q: Push or pull?**
Both. `update(spot, previousStatus)` passes the spot, so observers *pull* what they need (`getStatus()`, `getType()`), and *pushes* the previous status, which the spot no longer knows.

**Q: The website doesn't update by itself. Is Observer really working?**
Yes. Observer works inside Java: the console shows three observer lines on every change, and the observers store their results. React reads those results after each action through `/api/dashboard/activity`. Real-time push (WebSockets) was out of scope.

**Q: How would you add an SMS notification?**
Create `SmsObserver implements SpotObserver` annotated with `@Component`. Spring passes it to `ParkingSpotService`, which registers it on every spot. `ParkingSpot` doesn't change.

---

## State

**Q: Why State?**
A spot's allowed actions depend on its status, and there are six transitions. With State, each status is a class that allows only its own actions and decides the next state. `ParkingSpot` has no if/switch on status.

**Q: What happens without it?**
Every method (`reserve`, `confirmArrival`, `completeParking`, `startMaintenance`…) would repeat the same switch on status, and the rules would be scattered.

**Q: How are invalid transitions prevented?**
`SpotState` refuses every action by default by throwing `InvalidStateTransitionException`. Each concrete state overrides only what it allows. For example, `MaintenanceState` only overrides `finishMaintenance()`, so booking a maintenance spot is refused, and the API returns HTTP 409 with a message.

**Q: Trace one transition.**
`BookingFacade` calls `spot.reserve()` → `ParkingSpot.reserve()` calls `state.reserve()` → `AvailableState.reserve()` calls `spot.setState(new ReservedState(spot))` → `setState` stores it and notifies the observers.

**Q: Strategy vs State: the diagrams look the same. What's the difference?**
The difference is *who decides* and *how often*. In Strategy the **client** (`PricingService`) chooses the algorithm, per booking, and the strategy never replaces itself. In State the **state objects** choose the next state, and it changes constantly as the spot is used. The client (the facade) just calls `reserve()` and doesn't know which state is active.

**Q: How are State and Observer kept separate?**
State *decides* whether a change happens. Observer *reacts after* it happens. Observers are only notified inside `setState()`, so a refused action notifies nobody (tested in `observer_refusedTransitionNotifiesNobody`).

**Q: How would you add a "Closed" status (e.g. a closed floor)?**
Add `CLOSED` to `SpotStatus`, create `ClosedState extends SpotState`, override the action that leaves it, and add a way in (e.g. `close()` on `SpotState`/`ParkingSpot` that `AvailableState` allows). None of the existing state classes need changing, apart from the one that should lead into the new state.

---

## Design and limitations

**Q: Why no database?**
The course focuses on design patterns, so the project brief asked for in-memory storage (`HashMap`, `ArrayList`). The data resets when the backend restarts.

**Q: Why no login?**
That's out of scope. There is one fixed demo customer and one demo admin, chosen on the first screen.

**Q: Did you use any other pattern without counting it?**
Spring itself uses Singleton beans and dependency injection. We don't count framework patterns, only the five we wrote ourselves.

**Q: Is it thread-safe?**
For a demo, yes. Booking methods in `BookingFacade` and the repositories are `synchronized`, so two people can't reserve the same spot at the same moment.
