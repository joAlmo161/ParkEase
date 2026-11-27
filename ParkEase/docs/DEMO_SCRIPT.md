# ParkEase – 5-Minute Live Demo Script

**Goal:** show each of the five patterns working in the running application. Each student demonstrates the pattern they built.
**Set-up before the class:** run `./start.sh`, open http://localhost:5173, and place the **terminal window with the backend log** next to the browser. The console lines are the proof that the patterns run in Java.

> Restart the app right before presenting (`Ctrl+C`, then `./start.sh` again) so the sample data is fresh.
> The steps below rely on the starting state: **C02 is Reserved, B01 is Occupied, D02 is in Maintenance**.

| Time | Presenter | What to do | What to say | Pattern |
|------|-----------|------------|-------------|---------|
| 0:00 – 0:30 | Latifa Almaneea | Open the role screen and click **Continue as Customer**. Show the Overview. | "ParkEase has two demo roles. All the data you see comes from the Java backend: 12 spots, kept in memory in a HashMap." | – |
| 0:30 – 1:30 | Ghaida Almughamis | **Find Parking** → filter type *VIP* → click **Book** on **C01**. Set the start time to **today 18:00**, duration **1 hour**. | "The price is calculated in Java. VIP uses `VIPPricingStrategy`, which bills at least 2 hours, so the base is 40 SAR even for 1 hour. 18:00 is peak time, so the client swaps in `PeakHourPricingStrategy`, which adds 25 %. Total: **50 SAR**." Change the time to **tomorrow 10:00** and show that the total drops to 40 (no peak surcharge). | **Strategy** |
| 1:30 – 2:15 | Joud Almanea | Set the time back to 18:00 and click **Confirm reservation**. Point at the terminal. | "The controller made **one** call: `bookingFacade.bookSpot()`. The console shows the facade running all six steps in order: validate, find, price, reserve, save, notify." | **Facade** |
| 2:15 – 2:45 | Aseel Alrassan | Point at the three observer lines in the terminal, then open the 🔔 bell. | "When the spot became Reserved, `ParkingSpot` notified its observers. The admin log, the customer feed and the notification service each reacted, and `ParkingSpot` doesn't know any of them by name." | **Observer** |
| 2:45 – 3:15 | Aseel Alrassan | Switch to **Admin** (top right). Show the Overview: Reserved went up by 1, and *Recent activity* shows "C01 Available → Reserved". | "These statistics are calculated by `DashboardService` from the real data. The activity log was written by `AdminDashboardObserver`." | Observer |
| 3:15 – 4:15 | Ghaida Almughamis | **Parking Spots** → **C02** (Reserved) → **Status** → click **Start maintenance**. The error appears. Then click **Confirm arrival**: C02 becomes **Occupied**. Optionally: on **D02** (Maintenance), show that delete is allowed, while it is disabled on reserved spots. | "Each status is a State class. `ReservedState` doesn't allow maintenance, so the inherited method refuses with a clear message. Confirm arrival *is* allowed, and `ReservedState` itself moves the spot to `OccupiedState`. `ParkingSpot` contains no if/switch on status." | **State** |
| 4:15 – 4:50 | Latifa Almaneea | Click **Add spot** → choose **EV**, number **E01**, leave the price empty → **Create spot**. Point at the terminal. | "The service never writes `new EvSpot()`. It asks `EvSpotCreator`, whose factory method builds an `EvSpot` with the EV default price of 15 SAR. Console: *Created EV spot E01 using EvSpotCreator (3 observers registered)*." | **Factory Method** |
| 4:50 – 5:00 | Latifa Almaneea | Back on **Overview**: total spots is now 13. | "So in one flow: Factory Method created the spot, Strategy priced it, Facade booked it, State controlled its status, and Observer told everyone. That's ParkEase." | All |

## Backup plan
- If the browser fails, run `cd backend && ./mvnw test`. The 14 tests in `DesignPatternsTest` show each pattern working.
- If the 18:00 slot has already passed when you present, the start-time field will refuse it ("Start time cannot be in the past"). Pick tomorrow at 18:00 instead.

## Console lines to point at

```
Created EV spot E01 using EvSpotCreator (3 observers registered)          <- Factory Method
Price for spot C01 (1h): 50.0 SAR using PeakHourPricingStrategy (on VIPPricingStrategy)  <- Strategy
BookingFacade: booking request ... step 1/6 ... step 6/6                  <- Facade
Admin activity log updated: Spot C01 changed from Available to Reserved   <- Observer
Refused by State pattern: Spot C02 is reserved, so it cannot be put into maintenance ...  <- State
```
