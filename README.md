# 🗓 Online Event Management System
**BSc (Hons) Software Engineering — CIS096-1**
**Student:** Anuj Chaudhary | **Roll No:** 2542151

---

## 📋 Overview
A desktop-based Java + JavaFX event management application implementing:
- **MVC Pattern** (Model → View → Controller)
- **OOP Concepts**: Encapsulation, Inheritance, Polymorphism, Abstraction
- **Data Structures**: ArrayList, HashMap, LinkedList
- **Normalized Database**: SQLite (1NF → 2NF → 3NF)

---

## 🗂 Project Structure
```
src/main/java/com/eventms/
├── model/
│   ├── User.java            ← Abstract base class (Abstraction + Encapsulation)
│   ├── Admin.java           ← Inherits User (Inheritance + Polymorphism)
│   ├── Participant.java     ← Inherits User (Inheritance + Polymorphism)
│   ├── Event.java           ← Event model
│   └── Registration.java   ← Registration model
│
├── database/
│   ├── DatabaseManager.java ← Singleton DB connection (SQLite)
│   ├── UserDAO.java         ← User DB operations (uses HashMap cache)
│   ├── EventDAO.java        ← Event DB operations (uses LinkedList queue)
│   └── RegistrationDAO.java ← Registration DB operations
│
├── controller/              ← MVC Controller layer
│   ├── LoginController.java
│   ├── EventController.java
│   └── UserController.java
│
├── view/                    ← MVC View layer (JavaFX)
│   ├── MainApp.java         ← Application entry point
│   ├── LoginView.java       ← Login screen
│   ├── RegisterView.java    ← Participant registration screen
│   ├── DashboardView.java   ← Main shell with sidebar
│   ├── HomePanel.java       ← Dashboard home with stats
│   ├── EventListPanel.java  ← All events table
│   ├── EventDetailPanel.java← Single event detail + register
│   ├── CreateEventPanel.java← Admin create event form
│   ├── RegistrationsPanel.java ← Admin registrations management
│   ├── MyRegistrationsPanel.java ← Participant's registrations
│   ├── ParticipantsPanel.java   ← Admin participants list
│   └── ReportsPanel.java    ← Analytics and reports
│
└── util/
    ├── Session.java         ← Current logged-in user state
    └── StyleUtil.java       ← Centralized UI styles
```

---

## 🚀 How to Run

### Prerequisites
- **Java 21+** (JDK) — [Download](https://adoptium.net/)
- **Maven 3.9+** — [Download](https://maven.apache.org/)

### Steps
```bash
# 1. Navigate to project folder
cd EventManagementSystem

# 2. Run with Maven JavaFX plugin
mvn javafx:run

# OR build fat JAR then run
mvn package
java -jar target/EventManagementSystem-1.0.0.jar
```

### IntelliJ IDEA
1. Open project → File → Open → select `EventManagementSystem/` folder
2. Maven will auto-import dependencies
3. Run `MainApp.java`

---

## 🔑 Demo Credentials
| Role        | Username | Password  |
|-------------|----------|-----------|
| Admin       | admin    | admin123  |
| Participant | ram      | ram123    |
| Participant | sita     | sita123   |

---

## 🎯 Features by Role

### Admin
- View all events + details
- Create / Edit / Delete events
- View all registrations
- Mark attendance + update payment status
- View all participants
- System-wide reports & analytics

### Participant
- Browse all events
- Register for events
- View own registrations
- Personal reports

---

## 🧪 OOP Concepts Map

| Concept         | Where Used                                           |
|-----------------|------------------------------------------------------|
| **Encapsulation** | All model classes — private fields + getters/setters |
| **Inheritance**   | `Admin extends User`, `Participant extends User`     |
| **Polymorphism**  | `getDashboardTitle()` overridden in Admin + Participant |
| **Abstraction**   | `User` is abstract with `getDashboardTitle()` abstract |

## 📊 Data Structures Map

| Structure      | Where Used                                              |
|----------------|---------------------------------------------------------|
| `ArrayList`    | `EventDAO.getAllEvents()`, `UserDAO.getAllParticipants()` |
| `HashMap`      | `UserDAO.credentialsCache` — fast O(1) login lookup     |
| `LinkedList`   | `EventDAO.bookingQueue` — FIFO booking queue            |

---

## 🗄 Database Schema (SQLite — 3NF Normalized)

```sql
users         (user_id, username, password, email, phone, role, city, admin_code)
events        (event_id, event_name, event_type, description, event_date, venue, capacity, price, status, created_by)
registrations (registration_id, event_id, participant_id, registration_date, payment_status, attended)
```
