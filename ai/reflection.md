# Reflection

**1. Which AI tools or models did you use?**
I used Claude Code as the primary execution tool (acting as Implementation, Testing, and Documentation agents) to write and modify Java code. I also used Gemini for architectural planning, bug diagnosis, and prompt engineering.

**2. Which prompt was the most useful? Why?**
The prompt demanding dynamic `JTabbedPane` updates upon role-based login: *"You must dynamically add this 5th tab ONLY IF the loggedInUser is a Super Admin... Do NOT replace the existing 4 tabs."* It was the most useful because it forced the AI to stop hardcoding static UI components and correctly handle Swing's UI lifecycle and state management.

**3. Which AI-generated suggestion was wrong, incomplete, or misleading?**
The AI initially failed to differentiate between "System Accounts" and "Game Players." When instructed to build a user management panel, it generated a game player lookup interface instead. Additionally, its initial layout for the Team Overview stacked panels rigidly, causing severe text truncation.

**4. How did you check whether AI-generated code was correct?**
I compiled and executed the code manually (`javac` and `java`). I conducted role-based testing by logging in as different mock users (e.g., A001 for Super Admin) to verify visibility controls, interacted with UI components (resizing windows, checking text field widths), and verified the local `.csv`/`.txt` files to ensure CRUD operations persisted correctly.

**5. What bugs did you fix yourself instead of asking AI to fix?**
I manually resolved the system environment issues regarding JDK versions. The AI's dynamic font scaling failed under the default Java 8 due to Windows DPI limitations. I manually configured my environment and executed the program using Java 25, which resolved the underlying Swing rendering issues. I also manually rejected the AI's suggestion to build a "Factory Reset" button, forcing a better architectural design (intelligent data seeding).

**6. What Java concept did you understand better after using AI?**
I gained a deeper understanding of Swing's UI lifecycle and layout managers. Specifically, how `JSplitPane` manages dynamic resizing, and the necessity of dynamically modifying containers (`JTabbedPane`) and triggering UI refreshes based on object states (User Roles).

**7. What Java concept are you still unsure about?**
I am still relatively unsure about advanced multithreading in Swing (e.g., `SwingWorker`). The AI generated synchronous File I/O operations directly on the Event Dispatch Thread (EDT). While it works for this scale, handling massive data loads asynchronously without freezing the UI remains a complex topic.

**8. Did AI make the project easier, harder, or both? Explain.**
Both. It made the project easier by rapidly generating boilerplate code, CRUD models, and massive mock datasets (like the 40+ Honor of Kings heroes). It made the project harder because debugging the AI's subtle logical errors—such as persistence file caching blocking data initialization—required significant time and precise manual intervention.

**9. Which parts of the final project were mainly written by you?**
The system architecture planning, prompt engineering, environment configuration (Java 25 pathing), testing procedures, logical corrections for authorization flows, and project documentation structure.

**10. Which parts were mainly generated or heavily assisted by AI?**
The foundational Data Models (User, Player, Team, Hero), the Swing UI component generation (panels, tables, dialogs), the File I/O parsing/writing logic, and the mock data initialization.