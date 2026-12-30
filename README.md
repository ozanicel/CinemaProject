# Smart Cinema System

CMPE313 / ISYE313 Object Oriented Programming, Fall 2026/2027, Term Project

A JavaFX desktop application for managing a cinema's movies, halls, snack sales and tickets. Each of these has its own tab, where records can be added, listed and deleted. Data is loaded from CSV files at startup and saved when the window is closed.

## Team Members and Modules

| Student ID | Name | Module | Beyond the module |
|---|---|---|---|
| 22403551 | Kadir Efe Bulut | Snack | `Billable`, CSS theme, README |
| 22315117 | Ozan İçel | Ticket | `DataStore`, `DataChangeListener` |
| 22404025 | Aarish Ahmed | Movie | `MainApp` UML diagram|
| 22412226 | Ulughbek Dustov | Hall | `FileManager`, sample data |

### UML Diagram
<img width="6591" height="3187" alt="CinemaProject_UML" src="https://github.com/user-attachments/assets/80f385c0-74b4-4409-bbbf-18ef35fc48cf" />

The team parts are shared by the whole team. The table lists the main contributor to each.

### Kadir Efe Bulut: Snacks
- `Snack` (abstract, implements `Billable`), `Popcorn`, `Beverage`, `InvalidSnackException`, `SnackTab`
- Popcorn: size multiplier S 1.0, M 1.3, L 1.6, plus 25 TL per item for caramel
- Beverage: 15% extra for 500 ml or more, then 10% off for 3 or more items
- Validation of text, price (up to 10000), quantity (1 to 1000) and volume (100 to 2000 ml)
- The tab shows total snack sales
- **Beyond the module:** `Billable` interface, CSS theme (`style.css`), README

### Ozan İçel: Tickets
- `Ticket` (abstract, implements `Billable`), `StudentTicket`, `AdultTicket`, `InvalidTicketException`, `TicketTab`
- Student ticket: 40% discount, plus 10 TL off when the base price is above 150 TL
- Adult ticket: base price, plus 25 TL if 3D glasses are included
- The tab shows total ticket revenue
- **Beyond the module:** `DataStore` (Singleton) and `DataChangeListener` (Observer)

### Aarish Ahmed: Movies
- `Movie` (abstract), `StandardMovie`, `ThreeDMovie`, `InvalidMovieException`, `MovieTab`
- Standard movie: 120 TL, plus 20 TL if longer than 150 minutes
- 3D movie: 160 TL, plus the glasses fee (0 to 500), plus 0.15 TL per minute
- Duration must be 30 to 300 minutes
- The tab shows the average base ticket price
- **Beyond the module:** `MainApp` (main window with TabPane, loading and saving)

### Ulughbek Dustov: Halls
- `Hall` (abstract), `RegularHall`, `VipHall`, `InvalidHallException`, `HallTab`
- Regular hall capacity: total seats minus seats under maintenance
- VIP hall: seats are paired into sofas; each broken sofa removes 2 seats
- A closed hall has 0 available seats
- The tab shows total available capacity
- **Beyond the module:** `FileManager` (CSV loading and saving) and sample data files

## Project Structure

```
CinemaProject/
├── src/
│   ├── model/    classes without any JavaFX code
│   └── view/     MainApp, the four tabs and style.css
├── data/         movies.csv, halls.csv, snacks.csv, tickets.csv
└── README.md
```

## How to Run

1. In Eclipse: File > Import > Existing Projects into Workspace.
2. Create a User Library named `JavaFX` containing the jars in the JavaFX SDK `lib` folder, and add it to the project's classpath.
3. Run `view.MainApp` with these VM arguments:

```
--module-path "PATH_TO_JAVAFX_LIB" --add-modules javafx.controls
```

The project was developed with JavaFX 25.

## Data Files

Values are separated by `;`. A missing file gives an empty list, and an invalid line is skipped.

| File | Line format |
|---|---|
| `movies.csv` | `STANDARD;movieId;title;genre;durationMinutes` or `THREED;movieId;title;genre;durationMinutes;glassesFee` |
| `halls.csv` | `REGULAR;hallId;hallName;totalSeats;maintenanceSeats;open` or `VIP;hallId;hallName;totalSeats;brokenSofas;open` |
| `snacks.csv` | `POPCORN;itemId;name;unitPrice;quantity;size;caramel` or `BEVERAGE;itemId;name;unitPrice;quantity;volumeMl` |
| `tickets.csv` | `STUDENT;ticketId;movieTitle;seatNumber;basePrice;studentId` or `ADULT;ticketId;movieTitle;seatNumber;basePrice;includes3DGlasses` |

## Requirement Map

| Req. | Where |
|---|---|
| R1 Encapsulation | All instance fields in `model` are private. Constructors validate input, e.g. through `Snack.setUnitPrice()`, `Hall.setTotalSeats()`, `Movie.setDurationMinutes()`, `Ticket.setBasePrice()` |
| R2 Inheritance and abstraction | `Movie` → `StandardMovie`, `ThreeDMovie`; `Hall` → `RegularHall`, `VipHall`; `Snack` → `Popcorn`, `Beverage`; `Ticket` → `StudentTicket`, `AdultTicket`. Subclasses call `super(...)` |
| R3 Polymorphism | `SnackTab.onDataChanged()` calls `calculateTotalCost()` over `List<Snack>`; `TicketTab.updateTotal()` calls `calculatePrice()`; `HallTab.updateTotalAvailableCapacity()` calls `calculateAvailableCapacity()`; `MovieTab.updateTotal()` calls `calculateTicketBasePrice()` |
| R4 Interface | `model/Billable.java`, implemented by `Snack` and `Ticket` |
| R5 Collections and generics | `model/DataStore.java`: typed `ArrayList`s for movies, halls, tickets, snacks and listeners |
| R6 Exceptions | One custom exception per module. Example: thrown in `Snack.setQuantity()` and `DataStore.addSnack()`, caught in `SnackTab.onAdd()` and shown in an Alert |
| R7 File I/O | `model/FileManager.java`: `loadAll()` and `saveAll()`, called from `MainApp.start()` and on window close |
| R8 JavaFX GUI | `view/MainApp.java` has a TabPane with `MovieTab`, `HallTab`, `SnackTab`, `TicketTab`. Each has a form, a TableView and buttons with lambda handlers |
| R9 MVC | Model classes are in `model` with no `javafx` imports; GUI classes are in `view` |
| R10 Singleton and Observer | `DataStore` has a private constructor and `getInstance()`. Its add and remove methods call `notifyListeners()`, and the tabs implement `DataChangeListener` |
| R11 UML class diagram | `UML.png` in the project root |

## Extra

Custom CSS theme in `view/style.css`, applied to all four tabs.


