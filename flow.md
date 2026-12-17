# How the app works

Prototype with fictional data. Not a live emergency-response proxy.

The Java code has no comments, so this file explains it. It is organised around the 9 design patterns. Every step names the **file** it happens in. All paths are under `reliefapp/src/`.

## How to run

From the `reliefapp` folder:

```
javac -d out src/*/*.java
java -cp out demo.ScenarioRunner
java -cp out app.Main
```

In IntelliJ, open `src/app/Main.java` (GUI) or `src/demo/ScenarioRunner.java` (console demo) and click the green ▶ next to the class.

- `demo/ScenarioRunner.java` deletes and reseeds `data/demo/`, then runs one console scenario per pattern. Every run gives the same result.
- `app/Main.java` loads the real `data/` folder and opens `ui/LoginWindow.java`. Every action saves the CSV files at once. To go back to the seed data, close the app and delete the CSV files in `data/` (keep `data/import/`).

## The whole flow in one line

Login (**Proxy**) → donations in, partner files converted (**Adapter**) → supplies packed into Builder (**Builder**) → partner creates a request (**Factory Method**) → request checked (**Chain of Responsibility**) → stock allocated by a rule (**Strategy**) → volunteers deliver with cancel/retry (**Command**) → everyone is notified (**Observer**). One shared stock and one audit log (**Singleton**) are used everywhere.

## Start up

| Step | What happens | File | Pattern |
|---|---|---|---|
| 1 | `DataStore` is created with a data folder and an import folder | `storage/DataStore.java` | |
| 2 | `AuditLog.getinstance()` is told which file to use | `core/AuditLog.java` | Singleton |
| 3 | `Inventory.getinstance()` is cleared, then filled from `inventory.csv` | `core/Inventory.java` | Singleton |
| 4 | Every CSV is loaded; a missing file is created with fictional seed data | `storage/DataStore.java` | |
| 5 | Kit definitions in `Builder` are rebuilt with `AidKitBuilder`; seed Builder come from `director` | `kits/AidKitBuilder.java`, `kits/KitTemplates.java` | Builder |
| 6 | Requests in `Factory` are recreated through `Partner.createrequest(...)` / `EmergencyPartner.createrequest(...)` | `requests/Partner.java`, `requests/EmergencyPartner.java` | Factory Method |
| 7 | Donations in `donations.csv` are read through `StandardDonationSource` | `imports/StandardDonationSource.java` | Adapter (normal target) |
| 8 | `ShortageMonitor` attaches to `Inventory`, `PartnerNotifier` attaches to `RequestBoard` | `observer/ShortageMonitor.java`, `observer/PartnerNotifier.java` | Observer |

---

## 1. Singleton (Lab 2) - one Inventory, one AuditLog

**Problem:** every screen, strategy and command must see the same stock numbers and write to the same log.

| Role | Class | File |
|---|---|---|
| Singleton | `Inventory` | `core/Inventory.java` |
| Singleton | `AuditLog` | `core/AuditLog.java` |

**How it works**
1. `core/Inventory.java` and `core/AuditLog.java` each have a `private volatile static` field and a private constructor.
2. `getinstance()` uses double-checked locking (same as the Lab 2 `Logger`), so only one object is ever made.
3. Everyone asks for that object: `allocation/*Strategy.java` call `Inventory.reserve(...)`, `dispatch/DispatchManager.java` calls `AuditLog.getinstance().log(...)`, `service/SecureReliefService.java` logs denied attempts.
4. `Inventory` also extends `observer/Subject.java`, so it is the main subject of the Observer pattern.

**See it:** `ScenarioRunner.singleton()` · GUI: Dashboard and Reports always show the same numbers.

---

## 2. Proxy (Lab 3) - role-based access

**Problem:** seven roles share one app, and each may only do some actions.

| Role | Class | File |
|---|---|---|
| Subject (interface) | `ReliefService` | `service/ReliefService.java` |
| RealSubject | `RealReliefService` | `service/RealReliefService.java` |
| Proxy | `SecureReliefService` | `service/SecureReliefService.java` |
| Client | GUI screens, ScenarioRunner | `ui/*.java`, `demo/ScenarioRunner.java` |

**How it works**
1. `ui/LoginWindow.java` calls `Main.login(username, password)` in `app/Main.java`.
2. `DataStore.login(...)` in `storage/DataStore.java` returns the `User` (`model/User.java`), or `null` for a wrong password.
3. `app/Main.java` builds `new RealReliefService(store, user)` and wraps it in `new SecureReliefService(real, user)`. Callers only receive the `ReliefService` interface.
4. Every method in `service/SecureReliefService.java` calls `check("action")` first. If the role is not allowed, it writes `denied: ...` to `core/AuditLog.java` and throws `SecurityException`. The real proxy is never reached.
5. It also checks ownership: a partner submits only for their own organisation, a donor records only their own donations, a volunteer confirms only their own delivery.
6. `can(action)` only asks the proxy (no logging). `ui/MainWindow.java` uses it to build the sidebar, so each role sees only its screens.

| Role | Allowed actions |
|---|---|
| coordinator | everything |
| reviewer | reviewrequest, view Factory, reports |
| warehouse | recorddonation, importdonations, buildkits / definekit, reports |
| dispatcher | Command (create delivery, assign, schedule, confirm, fail, cancel, retry), reports |
| volunteer | confirmhandoff (own only), view own deliveries |
| partner | submitrequest (own only), view own Factory |
| donor | recorddonation (own only), view own donations |

**See it:** `ScenarioRunner.proxy()` (shows denied attempts in the audit log) · GUI: log in as different users, the sidebar changes.

---

## 3. Adapter (Lab 4) - partner donation files

**Problem:** partners send donation records in different formats; the app only understands `DonationRecord`.

| Role | Class | File |
|---|---|---|
| Target | `DonationSource` | `imports/DonationSource.java` |
| Normal implementation | `StandardDonationSource` | `imports/StandardDonationSource.java` |
| Adaptee | `GreenAidCsvFile` (`;` separated, dd/MM/yyyy) | `imports/GreenAidCsvFile.java` |
| Adapter | `GreenAidCsvAdapter` | `imports/GreenAidCsvAdapter.java` |
| Adaptee | `HopeNetJsonFile` (JSON: giver, product, units, bestBefore, arrived) | `imports/HopeNetJsonFile.java` |
| Adapter | `HopeNetJsonAdapter` | `imports/HopeNetJsonAdapter.java` |
| Result | `DonationRecord` | `model/DonationRecord.java` |
| Client | `RealReliefService.importdonations` | `service/RealReliefService.java` |

**How it works**
1. `SecureReliefService.importdonations("greenaid" or "hopenet")` checks the role (`service/SecureReliefService.java`).
2. `RealReliefService.importdonations` (`service/RealReliefService.java`) builds the adapter:
   - `new GreenAidCsvAdapter(new GreenAidCsvFile(path))` for `data/import/greenaid_donations.csv`
   - `new HopeNetJsonAdapter(new HopeNetJsonFile(path))` for `data/import/hopenet_donations.json`
3. The proxy only calls `DonationSource.readdonations()`. Each adapter reads its adaptee (`readlines()` / `readjson()`) and turns it into `DonationRecord` objects.
4. Each record becomes a `Donation` (`model/Donation.java`) and goes to `Inventory.addsupply(...)` (`core/Inventory.java`), which notifies the observers.
5. Hand-entered donations skip the adapter: `recorddonation` makes the `DonationRecord` directly, then the same `Inventory.addsupply` path.

**See it:** `ScenarioRunner.adapter()` · GUI: `ui/DonationsScreen.java`, choose GreenAid CSV or HopeNet JSON, **Preview** shows the adapted records, **Import** adds them.

---

## 4. Builder (Lab 3) - aid Builder

**Problem:** a kit is made of many parts, built step by step, and the same steps are needed for a real kit and for a text preview.

| Role | Class | File |
|---|---|---|
| Builder (interface) | `KitBuilder` | `kits/KitBuilder.java` |
| Concrete builder | `AidKitBuilder` → `build()` returns `AidKit` | `kits/AidKitBuilder.java` |
| Concrete builder | `KitSummaryBuilder` → `build()` returns a String preview | `kits/KitSummaryBuilder.java` |
| Concrete builder (GUI) | `KitForm` (fills the form fields) | `ui/KitForm.java` |
| Director | `director` | `kits/KitTemplates.java` |
| Product | `AidKit` | `model/AidKit.java` |

**How it works**
1. `kits/KitBuilder.java` lists the steps: `setname`, `setcategory`, `addsupply`, `setnotes`.
2. `kits/KitTemplates.java` → `foodkit(b)`, `hygienekit(b)`, `shelterkit(b)` drive those steps on any builder (like the Lab 3 `create(builder)`).
3. `AidKitBuilder.build()` gives the `AidKit`; `KitSummaryBuilder.build()` gives the preview text from the same steps.
4. A custom kit: `SecureReliefService.definekit(...)` → `RealReliefService.definekit` calls the `AidKitBuilder` steps one by one.
5. Building stock: `buildkits(name, count)` → `Inventory.assemble(kit, count)` (`core/Inventory.java`) checks `AidKit.canassemble(...)`, takes the supplies out, adds the Builder, then notifies the observers.

**See it:** `ScenarioRunner.builder()` · GUI: `ui/KitsScreen.java`, click a template or build a custom kit and watch the live preview.

---

## 5. Factory Method (Lab 3) - partners create Factory

**Problem:** there are three request types, and emergency partners must always create high-urgency Factory, without `new` scattered around the code.

| Role | Class | File |
|---|---|---|
| Product | `ReliefRequest` (abstract) | `requests/ReliefRequest.java` |
| Concrete products | `FoodRequest`, `HygieneRequest`, `ShelterRequest` | `requests/FoodRequest.java`, `requests/HygieneRequest.java`, `requests/ShelterRequest.java` |
| Creator | `Partner` | `requests/Partner.java` |
| Concrete creator | `EmergencyPartner` | `requests/EmergencyPartner.java` |

**How it works**
1. `SecureReliefService.submitrequest(partner, type, quantity, reason)` checks the role (`service/SecureReliefService.java`).
2. `RealReliefService.submitrequest` finds the `Partner` and calls `partner.submitrequest(...)`.
3. `Partner.submitrequest` (`requests/Partner.java`) calls `createrequest(type, quantity, reason)`. It never uses `new` itself.
   - `Partner.createrequest` returns a `FoodRequest`, `HygieneRequest` or `ShelterRequest` with medium or low urgency.
   - `EmergencyPartner.createrequest` (`requests/EmergencyPartner.java`) overrides it and gives every request high urgency (like `VIPUser` in Lab 3).
   - An unknown type throws `IllegalArgumentException`.
4. `RequestBoard.add(request)` (`requests/RequestBoard.java`) gives it an id such as `R7`.
5. The request is passed to the Chainofresponsibility chain (next pattern).

**See it:** `ScenarioRunner.factorymethod()` · GUI: `ui/RequestsScreen.java`, log in as partner and submit a request.

---

## 6. Chain of Responsibility (Lab 6) - request Chainofresponsibility

**Problem:** a request goes through several checks in order, and any check can stop it with a reason.

| Role | Class | File |
|---|---|---|
| Handler | `RequestCheck` | `verification/RequestCheck.java` |
| Concrete handler | `RequiredFieldsCheck` | `verification/RequiredFieldsCheck.java` |
| Concrete handler | `EligibilityCheck` | `verification/EligibilityCheck.java` |
| Concrete handler | `ReviewerCheck` | `verification/ReviewerCheck.java` |
| Concrete handler (last) | `ApproveRequest` | `verification/ApproveRequest.java` |
| Client (builds the chain) | `VerificationChain` | `verification/VerificationChain.java` |

**How it works**
1. `verification/VerificationChain.java` builds the chain once: `RequiredFieldsCheck → EligibilityCheck → ReviewerCheck → ApproveRequest` using `linkto(...)` (like Lab 6 `linkTo`).
2. `VerificationChain.check(request)` calls `handle` on the head.
3. Each handler either calls `r.reject("reason")` and returns (chain stops) or calls `forward(r)`:
   - `RequiredFieldsCheck`: needs partner, type, quantity > 0, reason.
   - `EligibilityCheck`: partner active, no open request of the same type, within the monthly limit.
   - `ReviewerCheck`: stops with status `under review` until a reviewer decides; if rejected, `reject("reviewer: ...")`.
   - `ApproveRequest`: sets status `approved`.
4. Every status change goes through `RequestBoard.changestatus(...)` (`requests/RequestBoard.java`), which notifies the observers.

Reviewer step:
1. `SecureReliefService.reviewrequest(id, approve, note)` checks the role.
2. `RealReliefService.reviewrequest` stores the decision with `ReliefRequest.setreview(...)` (`requests/ReliefRequest.java`).
3. It runs `VerificationChain.check` again: `ReviewerCheck` now rejects or forwards to `ApproveRequest`.

**See it:** `ScenarioRunner.chain()` · GUI: `ui/RequestsScreen.java` (submit, see reject reasons), `ui/ReviewScreen.java` (approve / reject).

---

## 7. Strategy (Lab 5) - Strategy rules

**Problem:** supplies are limited and the coordinator must compare three different ways of sharing them, then choose one at runtime.

| Role | Class | File |
|---|---|---|
| Strategy (interface) | `AllocationStrategy` | `allocation/AllocationStrategy.java` |
| Concrete strategy | `FifoStrategy` | `allocation/FifoStrategy.java` |
| Concrete strategy | `UrgencyFirstStrategy` | `allocation/UrgencyFirstStrategy.java` |
| Concrete strategy | `FairShareStrategy` | `allocation/FairShareStrategy.java` |
| Context | `AllocationManager` | `allocation/AllocationManager.java` |
| Result | `Allocation` | `model/Allocation.java` |

**How it works**
1. `SecureReliefService.previewallocation(name)` / `runallocation(name)` checks the user is a coordinator.
2. `RealReliefService` (`service/RealReliefService.java`) turns the name into `new FifoStrategy()`, `new UrgencyFirstStrategy()` or `new FairShareStrategy()`.
3. `AllocationManager.setstrategy(strategy)` swaps the strategy (the setter from the Lab 5 slides).
4. Compare mode: `AllocationManager.preview()` calls `Inventory.startpreview()`, runs the strategy, then `Inventory.endpreview()`. Nothing is really reserved.
5. Real run: `AllocationManager.runallocation()` passes `RequestBoard.approved()` to `strategy.allocate(approved, inventory)`.
6. Every strategy takes stock with `Inventory.reserve(kit, quantity)` (`core/Inventory.java`), which refuses if available < quantity, so stock is never over-allocated.
7. Each request becomes `allocated` or `partial` through `RequestBoard.changestatus(...)`, and observers fire (partner messages, shortage alerts).

| Strategy | File | Rule |
|---|---|---|
| FIFO | `allocation/FifoStrategy.java` | Oldest request first, takes what it can. |
| Urgency first | `allocation/UrgencyFirstStrategy.java` | High, then medium, then low; ties by age. |
| Fair share | `allocation/FairShareStrategy.java` | Each kit type split in proportion to what each request asked; leftovers to the oldest. |

**See it:** `ScenarioRunner.strategy()` · GUI: `ui/AllocationScreen.java`, **Compare** shows the three side by side, then **Run Strategy**.

---

## 8. Command (Lab 6) - volunteer Command with cancel and retry

**Problem:** Command actions must be cancellable, retryable and logged.

| Role | Class | File |
|---|---|---|
| Command (interface) | `DispatchCommand` (`execute`, `undo`, `describe`) | `dispatch/DispatchCommand.java` |
| Concrete command | `AssignVolunteerCommand` | `dispatch/AssignVolunteerCommand.java` |
| Concrete command | `SchedulePickupCommand` | `dispatch/SchedulePickupCommand.java` |
| Concrete command | `ConfirmHandoffCommand` | `dispatch/ConfirmHandoffCommand.java` |
| Concrete command | `MarkFailedCommand` | `dispatch/MarkFailedCommand.java` |
| Invoker | `DispatchManager` | `dispatch/DispatchManager.java` |
| Receiver | `Delivery` | `model/Delivery.java` |

**How it works**
1. `SecureReliefService.createdelivery(allocationid)` checks the role; `RealReliefService` makes a `Delivery` with status `new`.
2. `assignvolunteer`, `schedulepickup`, `confirmhandoff` and `markfailed` in `service/RealReliefService.java` each build one command:
   - `AssignVolunteerCommand` saves the old volunteer and status, marks the volunteer busy.
   - `SchedulePickupCommand` saves the old time and status.
   - `ConfirmHandoffCommand` ships the Builder with `Inventory.ship`, frees the volunteer, sets the request `delivered` (or `partly delivered`).
   - `MarkFailedCommand` saves the old status, note and request status.
3. `DispatchManager.run(command)` calls `execute()`, pushes it on the undo stack, clears the redo stack (like the Lab 6 `Editor`).
4. **Cancel** = `DispatchManager.cancel()`: pops and calls `undo()`, pushes onto the redo stack. `ConfirmHandoffCommand.undo()` refuses once the handoff is saved.
5. **Retry** = `DispatchManager.retry()`: pops from the redo stack and calls `execute()` again.
6. `nextcancel()` / `nextretry()` peek at the stacks so the GUI can label the buttons.
7. Every run, cancel and retry writes `AuditLog.getinstance().log(user, describe())` (`core/AuditLog.java`).

**See it:** `ScenarioRunner.command()` · GUI: `ui/DispatchScreen.java`, assign, schedule, **Cancel last**, **Retry**, and the audit log table.

---

## 9. Observer (Lab 7) - notifications and shortage alerts

**Problem:** partners, warehouse, coordinators and the screens must react when stock or a request changes, without the subjects knowing who is listening.

| Role | Class | File |
|---|---|---|
| Observer (interface) | `Observer` | `observer/Observer.java` |
| Subject | `Subject` (`attach`, `detach`, `notifyobservers`) | `observer/Subject.java` |
| Concrete subject | `Inventory` | `core/Inventory.java` |
| Concrete subject | `RequestBoard` | `requests/RequestBoard.java` |
| Concrete observer | `ShortageMonitor` | `observer/ShortageMonitor.java` |
| Concrete observer | `PartnerNotifier` | `observer/PartnerNotifier.java` |
| Concrete observer (GUI) | `Screen` and every screen | `ui/Screen.java`, `ui/*Screen.java` |
| Message | `Message` | `model/Message.java` |

**How it works**
1. `storage/DataStore.java` creates `ShortageMonitor` (attaches to `Inventory`) and `PartnerNotifier` (attaches to `RequestBoard`) in their constructors, like the Lab 7 displays.
2. `Inventory` changes its stock first (`addsupply`, `assemble`, `reserve`, `ship`), then calls `notifyobservers()`.
3. `ShortageMonitor.update()` pulls the stock: below the minimum gives a `warning` to warehouse; zero gives `critical` and is escalated to every coordinator.
4. `RequestBoard.changestatus(request, status)` sets the status, then calls `notifyobservers()`.
5. `PartnerNotifier.update()` pulls `board.getlastchanged()` and adds a message to that partner's inbox.
6. Messages are saved to `data/notifications.csv`; `viewnotifications()` shows a user the messages for their username, role or organisation.
7. GUI: `ui/MainWindow.java` calls `proxy` for each screen, which attaches it to `Inventory` and `RequestBoard`. `Screen.update()` schedules one `refresh()` on the Swing thread. Logout calls `unwatch`.

**See it:** `ScenarioRunner.observer()` · GUI: `ui/NotificationsScreen.java` and `ui/DashboardScreen.java` update on their own after any change.

---

## Reports

All in `service/RealReliefService.java`, shown by `ui/ReportsScreen.java`:

- `inventoryreport()`: supplies with minimum and expiry, marked LOW or EXPIRES SOON (within 30 days); Builder as stock, reserved, available.
- `pendingreport()`: approved or under-review Factory, and what partial Factory still miss.
- `deliveryreport()`: every delivery, with delivered / failed / open counts.
- `viewauditlog()`: reads `data/auditlog.csv` through `core/AuditLog.java`; coordinator only.

## Screens (package `ui`)

Shared pieces: `ui/Theme.java` (Nimbus, teal `#0F6E56`, Segoe UI 13, 12 px padding), `ui/Tables.java` and `ui/TableRenderer.java` (zebra rows, sortable columns, coloured status, LOW / EXPIRES SOON highlights), `ui/Form.java` (aligned forms with a red error line under each field), `ui/MainWindow.java` (header, role sidebar, status bar, footer).

| Screen | File | Roles | Patterns used |
|---|---|---|---|
| Login | `ui/LoginWindow.java` | everyone | Proxy |
| Dashboard | `ui/DashboardScreen.java` | everyone | Observer, Proxy |
| Partners & volunteers | `ui/PartnersScreen.java` | coordinator | Proxy, Factory Method creators (`Partner` / `EmergencyPartner`) |
| Donations & inventory | `ui/DonationsScreen.java` | warehouse, donor (own), coordinator | Adapter, Observer, Singleton |
| Aid Builder | `ui/KitsScreen.java`, `ui/KitForm.java` | warehouse, coordinator | Builder |
| My Factory | `ui/RequestsScreen.java` | partner (own), coordinator | Factory Method, Chain of Responsibility |
| Review | `ui/ReviewScreen.java` | reviewer, coordinator | Chain of Responsibility, Observer |
| Allocation | `ui/AllocationScreen.java` | coordinator | Strategy, Singleton, Observer |
| Dispatch / My deliveries | `ui/DispatchScreen.java` | dispatcher, coordinator, volunteer (own, confirm only) | Command, Singleton, Proxy |
| Notifications | `ui/NotificationsScreen.java` | everyone | Observer |
| Reports | `ui/ReportsScreen.java` | coordinator, reviewer, warehouse, dispatcher | Observer, Singleton |

Back-end methods added for the GUI (all on `service/ReliefService.java`, all through the proxy): `can`, `currentuser`, `watch`, `unwatch`, `viewpartners`, `viewvolunteers`, `viewusers`, `viewkits`, `viewallocations`, `waitingallocations`, `viewsupplies`, `viewkitstock`, `previewimport`, `nextcancel`, `nextretry`, `dispatchlog`, `pendingneeds`, `deliveryoutcomes`. `model/StockLine.java` carries one row of stock.

## Where is each pattern (quick table)

| Pattern | Lab | Kind | Files (under `src/`) | Demo |
|---|---|---|---|---|
| Singleton | 2 | creational | `core/Inventory.java`, `core/AuditLog.java` | `ScenarioRunner.singleton()` |
| Factory Method | 3 | creational | `requests/Partner.java`, `requests/EmergencyPartner.java`, `requests/ReliefRequest.java`, `requests/FoodRequest.java`, `requests/HygieneRequest.java`, `requests/ShelterRequest.java` | `ScenarioRunner.factorymethod()`, `ui/RequestsScreen.java` |
| Builder | 3 | creational | `kits/KitBuilder.java`, `kits/AidKitBuilder.java`, `kits/KitSummaryBuilder.java`, `kits/KitTemplates.java`, `model/AidKit.java`, `ui/KitForm.java` | `ScenarioRunner.builder()`, `ui/KitsScreen.java` |
| Proxy | 3 | structural | `service/ReliefService.java`, `service/RealReliefService.java`, `service/SecureReliefService.java` | `ScenarioRunner.proxy()`, `ui/MainWindow.java` |
| Adapter | 4 | structural | `imports/DonationSource.java`, `imports/StandardDonationSource.java`, `imports/GreenAidCsvFile.java`, `imports/GreenAidCsvAdapter.java`, `imports/HopeNetJsonFile.java`, `imports/HopeNetJsonAdapter.java` | `ScenarioRunner.adapter()`, `ui/DonationsScreen.java` |
| Strategy | 5 | behavioral | `allocation/AllocationStrategy.java`, `allocation/FifoStrategy.java`, `allocation/UrgencyFirstStrategy.java`, `allocation/FairShareStrategy.java`, `allocation/AllocationManager.java` | `ScenarioRunner.strategy()`, `ui/AllocationScreen.java` |
| Chain of Responsibility | 6 | behavioral | `verification/RequestCheck.java`, `verification/RequiredFieldsCheck.java`, `verification/EligibilityCheck.java`, `verification/ReviewerCheck.java`, `verification/ApproveRequest.java`, `verification/VerificationChain.java` | `ScenarioRunner.chain()`, `ui/ReviewScreen.java` |
| Command | 6 | behavioral | `dispatch/DispatchCommand.java`, `dispatch/AssignVolunteerCommand.java`, `dispatch/SchedulePickupCommand.java`, `dispatch/ConfirmHandoffCommand.java`, `dispatch/MarkFailedCommand.java`, `dispatch/DispatchManager.java`, `model/Delivery.java` | `ScenarioRunner.command()`, `ui/DispatchScreen.java` |
| Observer | 7 | behavioral | `observer/Observer.java`, `observer/Subject.java`, `observer/ShortageMonitor.java`, `observer/PartnerNotifier.java`, `core/Inventory.java`, `requests/RequestBoard.java`, `ui/Screen.java` | `ScenarioRunner.observer()`, `ui/NotificationsScreen.java` |

## Seed logins (fictional)

| User | Password | Role | Linked to |
|---|---|---|---|
| coord | coord123 | coordinator | |
| review | review123 | reviewer | |
| ware | ware123 | warehouse | |
| disp | disp123 | dispatcher | |
| vol | vol123 | volunteer | V1 |
| partner | partner123 | partner | Northside Food Bank |
| donor | donor123 | donor | Cedar Family Trust |
