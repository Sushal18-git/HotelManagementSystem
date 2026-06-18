# 🏨 Grand Vista Hotel Management System
### OSDL Week 10 — Complete JavaFX Project

---

## ✅ Lab Manual Requirements (Base 5 Marks)

| Feature | Implementation |
|---|---|
| Tab-based JavaFX GUI | 6 tabs: Dashboard, Rooms, Guests, Bookings, Billing, Reports |
| Add & View Rooms | RoomsController with TableView |
| Book & Checkout Rooms | BookingsController with DatePicker |
| File Data Handling | FileDataStore with pipe-delimited .dat files |
| Modular Code | Separate controller, model, dao, util packages |

---

## ✅ Professor's Extra 5 Features (Additional 5 Marks)

| Feature | Implementation |
|---|---|
| 1. Permanent storage in files | `data/rooms.dat`, `guests.dat`, `bookings.dat` — pipe-delimited, survive restarts |
| 2. Screen design with styles | Dark theme CSS (`styles.css`), colored stat cards, GridPane/VBox/HBox layouts |
| 3. Maven | `pom.xml` with JavaFX 23 plugin (`mvn javafx:run`) |
| 4. Billing management | Room charges + 10% service + 18% GST — detailed invoice in Billing tab |
| 5. Scene Builder components | `TableView`, `ComboBox`, `DatePicker`, `Separator`, `ScrollPane` |

---

## 📚 OOP Concepts Demonstrated (Weeks 1–10)

| Week | Concept | Where |
|---|---|---|
| 1 | Encapsulation, Inheritance, Polymorphism, Constructors | `Room`, `Guest`, `Booking` models |
| 2 | Enum with constructor/methods, Autoboxing | `Room.RoomType`, `Booking.BookingStatus`, `calculateBill()` |
| 3–4 | (Conceptual) Thread-safe file access | `FileDataStore` |
| 5 | FileWriter, FileReader, BufferedReader/Writer | `FileDataStore` — all I/O |
| 6 | Serialization concepts (structured file persistence) | `.dat` file storage |
| 7 | Generics | `ObservableList<Room>`, `List<Guest>`, etc. |
| 8 | ArrayList, HashMap, Iterator, Collections.sort() | All controllers, `ReportsController` |
| 9 | JavaFX Stage/Scene, Controls, Event handling, Layouts | All controllers |
| 10 | Singleton (DataStore), MVC architecture, Complete app | Full project structure |

---

## 🚀 How to Run

### Prerequisites
- Java 23 (JDK)
- Maven 3.6+ (ensure `mvn` is in PATH)

### Steps

**Windows:**
```
run.bat
```
or
```
mvn clean javafx:run
```

**Linux / Mac:**
```
chmod +x run.sh
./run.sh
```
or
```
mvn clean javafx:run
```

> **Note:** The `data/` folder is created automatically on first run with 7 default rooms.

---

## 📁 Project Structure

```
HotelManagementSystem/
├── pom.xml                          ← Maven build (JavaFX 23)
├── run.bat / run.sh                 ← One-click run scripts
├── data/                            ← Auto-created on first run
│   ├── rooms.dat
│   ├── guests.dat
│   └── bookings.dat
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/hotel/
    │       ├── MainApp.java          ← Entry point
    │       ├── model/
    │       │   ├── Room.java
    │       │   ├── Guest.java
    │       │   └── Booking.java
    │       ├── dao/
    │       │   └── FileDataStore.java
    │       ├── controller/
    │       │   ├── DashboardController.java
    │       │   ├── RoomsController.java
    │       │   ├── GuestsController.java
    │       │   ├── BookingsController.java
    │       │   ├── BillingController.java
    │       │   └── ReportsController.java
    │       └── util/
    │           └── AlertHelper.java
    └── resources/
        └── com/hotel/css/
            └── styles.css            ← Dark theme
```

---

## 💡 App Workflow

1. **Rooms tab** → Add rooms (Room No, Type, Price)
2. **Guests tab** → Register guests (Name, Contact, Email)  
3. **Bookings tab** → Select guest + room + dates → Confirm Booking
4. **Bookings tab** → Select active booking → Checkout
5. **Billing tab** → View detailed invoice with GST breakdown
6. **Reports tab** → Occupancy rate, revenue, room-type analysis

---

*OSDL Lab — Manipal Institute of Technology, Udupi*
