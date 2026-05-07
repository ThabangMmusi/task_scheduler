# Technical Report: Intelligent Task Scheduling and Navigation System

## 1. Project Overview
This project is an Intelligent Task Scheduling and Navigation System designed for Prof. Chibaya. It manages tasks (ID, Title, Priority, Deadline, Status) purely in RAM using custom data structures built from scratch in Java, accessed via a modern, glassmorphism-styled Web UI.

## 2. Design Decisions & Architecture
We opted for a **Spring Boot** backend to handle REST API requests, allowing separation of concerns. The frontend is built using Vanilla HTML, CSS, and JS to maintain lightweight operations while providing a premium, dynamic interface. All task data resides in RAM within custom data structure implementations.

## 3. Data Structure Justifications
*   **Records (Java Classes):** The `Task` model acts as a record to hold grouped variables defining a task.
*   **Arrays:** Used innovatively in `TaskSchedulerService` as a circular buffer (`Task[] recentSearches`) to maintain a cache of recently searched tasks for quick access.
*   **Double Linked Lists (DLL):** Used as the primary sequential storage. It enables robust O(N) operations and allows bidirectional traversal.
*   **Binary Search Trees (BST):** Implemented to structure tasks by priority. This allows O(log N) insertion and fast sorted retrieval via In-Order Traversal. It uses **Recursive Functions** heavily.
*   **Stacks:** Implemented `ActionStack` to manage the Undo and Redo history. Stacks perfectly fit the LIFO (Last-In, First-Out) nature of reverting actions.
*   **Queues:** Implemented `TaskQueue` for the execution pipeline. It provides a priority-based enqueueing mechanism, executing the highest priority tasks first (FIFO with Priority).
*   **Recursive Functions:** Used for searching the DLL, and for all BST operations (insert, delete, search, traverse).

## 4. User Manual
1.  **Start Application:** Run `TaskSchedulerApplication.java` (Spring Boot).
2.  **Access UI:** Open `http://localhost:8080` in a web browser.
3.  **Add Task:** Fill the form on the left. Set priority (1 is highest).
4.  **Process Task:** Click the 'Process Next Task' button in the header. The highest priority task will be dequeued.
5.  **Undo/Redo:** Use the curved arrow buttons in the header to undo or redo previous actions.
6.  **Search:** Use the search bar to locate tasks by ID. Results are shown in a modal and cached.
7.  **Views:** Switch between 'All Tasks', 'Priority View', and 'Execution Queue' using the tabs.
