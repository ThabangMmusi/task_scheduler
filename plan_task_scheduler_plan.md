# Task Scheduler Plan

## Project Overview
Intelligent Task Scheduling and Navigation System for Prof. Chibaya. 
Uses Java and Web technologies to manage tasks (ID, title, priority, deadline, status).
Stores all data in RAM using custom data structures.

## Data Structures Used
- **Records (Java Classes):** Task representation.
- **Arrays:** ID caching/lookup.
- **Double Linked Lists:** Sequential task storage and forward/backward browsing.
- **Binary Search Trees (BST):** Fast search by Task ID/Priority.
- **Stacks:** Undo/Redo operation history.
- **Queues:** Priority execution of tasks.
- **Recursive Functions:** Tree traversals and list searches.

## Workflow Phases
1. **Setup:** Initialize Spring Boot application and define data models.
2. **Data Structures Implementation:** Implement custom DLL, BST, Stacks, and Queues.
3. **Services & Controllers:** Expose REST APIs to manipulate the custom data structures.
4. **Frontend:** Build a stunning glassmorphism Web UI (HTML/JS/CSS) to interface with the API.
5. **Testing & Documentation:** Ensure it meets the project requirements and write the technical report.
