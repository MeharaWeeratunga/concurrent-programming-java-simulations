---

## 🚀 Scenario 1 — Scalable University Submission System

### Problem
A university online submission portal failed under heavy load, causing long submission delays and system timeouts when thousands of students submitted assignments simultaneously.

### Solution
A concurrent submission processing system capable of handling thousands to 100,000+ simultaneous submissions.

### Key Features
- Concurrent processing of student submissions
- Thread-safe statistics tracking
- Success and failure handling
- Execution time measurement
- Scalable architecture

### Core Components
- `SubmissionStats`  
  Thread-safe class tracking:
    - Successful submissions
    - Failed submissions
    - Total processed students
    - Success rate statistics

- `NewSubmissionSystem`
    - Processes submissions concurrently
    - Manages worker threads
    - Handles exceptions safely
    - Waits for all tasks to complete before shutdown

### Concurrency Mechanisms Used
- ExecutorService thread pool
- Atomic/shared-safe counters
- Controlled task execution

---

## ▶️ How to Run

### Requirements
- Java JDK 17+ (or compatible version)
- Any Java IDE (IntelliJ / NetBeans / Eclipse)

### Run Scenario 1
1. Navigate to:

Scenario-1-Submission-System

2. Run the main class:

NewSubmissionSystem.java

---