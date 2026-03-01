---

## 🏥 Scenario 2 — Concurrent Hospital Patient Management System

### Problem
A hospital A&E system processed patients sequentially, causing excessive waiting times and inefficient consultant utilization.

### Solution
A real-time concurrent patient processing system where multiple consultants treat patients simultaneously based on specialization.

### Key Features
- Continuous random patient arrivals
- Multiple consultants working concurrently
- Specialty-based patient matching
- Automated shift rotation (day/night)
- Thread-safe patient queue management

### System Behaviour
- Patients arrive dynamically during execution
- Consultants process matching patients concurrently
- Shift changes occur automatically without data loss
- Queue remains safe under concurrent access

### Concurrency Mechanisms Used
- BlockingQueue (Producer–Consumer model)
- Multiple worker threads
- Synchronised resource access
- Safe handover between shifts

---

## ▶️ How to Run

### Requirements
- Java JDK 17+ (or compatible version)
- Any Java IDE (IntelliJ / NetBeans / Eclipse)

### Run Scenario 2
1. Navigate to:

Scenario-2-Hospital-System

2. Run the main simulation class.

---