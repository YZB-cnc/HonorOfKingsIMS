# Project Plan: Honor of Kings Information Management System

## 1. Project Goal
Develop a Java-based application to manage information for Honor of Kings. The system will support searching, data management, and authentication for players, heroes, teams, and match records. 
**Extra Credit Features Target:** Implementing a Graphical User Interface (GUI) using Java Swing (10.3) and robust Data Persistence (10.4).

## 2. Requirement Analysis
- **Player Lookup & Team Overview:** Implement search functions.
- **Hero & Equipment:** Store stats and calculate simple metrics.
- **Data Management:** Implement add/delete/edit functions with Admin permissions.
- **GUI (Extra Credit 10.3):** Use Java Swing to build interfaces for lookup, overview, details, and leaderboards.
- **Data Persistence (Extra Credit 10.4):** Save and load the complete dataset using standard text/CSV files to ensure data is retained between application runs.

## 3. Java Concepts Used
- **Inheritance:** `Person` as superclass, `Player` and `Admin` as subclasses.
- **Interfaces:** Will define interfaces like `Searchable` or `Persistable`.
- **Collections:** Use `ArrayList` for lists and `HashMap` for fast ID lookups.
- **File I/O:** Standard Java file streams for reading/writing CSV data.
- **GUI Components:** `JFrame`, `JPanel`, `JButton`, and action listeners for event handling.

## 4. Initial Class Design (Draft)
- **Model:** `Person` (abstract), `Player`, `Admin`, `Hero`, `Equipment`, `Team`, `MatchRecord`
- **Service:** `AuthenticationService`, `GameDataManager`, `SearchService`, `FileStorageService`
- **View (UI):** `MainFrame`, `LoginPanel`, `DashboardPanel`

## 5. UML Draft
(To be updated after consulting the Architect Agent)

## 6. Data Design
Initial dataset will be stored and loaded via text/CSV files: 3 teams, 10 players, 15 heroes, 20 equipment items, 10 match records.

## 7. AI Usage Plan
- **Architect Agent:** To refine class design and recommend UML.
- **Implementation Agent:** To assist with specific service methods and Swing UI boilerplate generation.
- **Testing Agent:** To review logic and find bugs before final submission.

## 8. Prompt Strategy
Provide clear context. Ask for design feedback first. Request code implementation method-by-method rather than generating the entire project at once. For Swing GUI, request layout structures before detailed event logic.

## 9. Development Timeline
1. Write plan and structure.
2. Ask Architect for feedback and finalize core UML.
3. Implement core OOP models and Services.
4. **Implement File I/O Persistence (Extra Credit 10.4).**
5. **Implement Swing GUI components (Extra Credit 10.3).**
6. Review and fix bugs using Testing Agent.
7. Finalize documentation.

## 10. Testing Plan
- Test core data logic via JUnit or manual console tests first.
- Test File I/O for accurate data serialization/deserialization.
- Test Swing GUI interactions (button clicks, table updates, invalid inputs).

## 11. Final Reflection
(To be written after completion)