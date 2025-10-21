# 🎟️ Event Ticket Booking System

This is a **Java Spring Boot application** that simulates an **Event Ticket Booking System** with concurrency handling, waiting list management, and optimistic locking.  
It was built following **Test-Driven Development (TDD)** principles.

---

## 🚀 Features

- **Create Events** with configurable total and available tickets  
- **Book Tickets** with concurrency safety (no overselling)  
- **Automatic Waiting List** for users when tickets are sold out  
- **Cancel Booking** and auto-assign ticket to next waiting user  
- **Optimistic Locking & Retry Logic** to handle concurrent bookings  
- **Spring Data JPA** with in-memory **H2 database**  
- **RESTful API** returning consistent JSON responses  

---

## 🛠️ Tech Stack

| Component | Technology |
|------------|-------------|
| Language | Java 11 |
| Framework | Spring Boot |
| Database | H2 (In-memory) |
| ORM | Spring Data JPA |
| Build Tool | Maven |
| Testing | JUnit 5 + Mockito |
| Logging | SLF4J + Lombok |

---

## ⚙️ Setup & Running Instructions

### 1️⃣ Clone the repository
git clone https://github.com/Nwajeichukz/event-ticket-booking.git
cd event-ticket-booking
git clone https://github.com/yourusername/eventify.git
