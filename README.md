# Honor of Kings Information Management System

A Java-based desktop application for managing Honor of Kings (王者荣耀) game data — players, heroes, equipment, teams, and match records. Developed as a university course project with AI-assisted design, implementation, and testing workflows.

---

## 1. Project Overview

The Honor of Kings IMS provides a graphical interface for searching, browsing, and managing competitive game data. It simulates a league management tool where administrators can look up player stats, view team rosters, browse hero details and recommended equipment, and inspect match histories.

The system follows a layered **Model–Service–View** architecture:

```
┌─────────────────────────────────────┐
│  View (Swing GUI)                   │
│  MainFrame / LoginPanel / Dashboard │
├─────────────────────────────────────┤
│  Service Layer                      │
│  AuthService / SearchService        │
│  GameDataManager / FileStorageService│
├─────────────────────────────────────┤
│  Model Layer                        │
│  Person, Player, Admin, Hero,       │
│  Equipment, Team, MatchRecord        │
└─────────────────────────────────────┘
```

All data is persisted as CSV files in the `data/` directory and loaded automatically on startup. On first launch, a rich demo dataset is generated automatically.

---

## 2. How to Run

### Prerequisites

- **Java 8 or later** (Java 17+ recommended for better HiDPI font scaling)
- A terminal with UTF-8 support (Windows Terminal, Git Bash, or similar)

### Recommended: Compile & Run with Java 17+

On Windows, your default `java` / `javac` may point to Java 8 even if newer JDKs are installed. **Find your highest JDK path first:**

```powershell
# PowerShell — list installed JDKs
Get-ChildItem -Path "C:\Program Files\Java" -Directory
Get-ChildItem -Path "C:\Program Files\Eclipse Adoptium" -Directory
```

Once you know the path (e.g., `C:\Program Files\Java\jdk-17.0.9`), compile and run using the absolute path:

```powershell
$JDK = "C:\Program Files\Java\jdk-17.0.9"        # ← replace with your JDK path

# Compile
& "$JDK\bin\javac" -encoding UTF-8 -d bin -sourcepath src src/Main.java

# Run
& "$JDK\bin\java" -cp bin Main
```

### Alternative: Default JDK (Java 8)

If you only have Java 8, or if your default `javac` is already a recent version:

```bash
javac -encoding UTF-8 -d bin -sourcepath src src/Main.java
java -cp bin Main
```

The `-encoding UTF-8` flag is **required** on Windows — the default GBK code page cannot decode the special Unicode characters (arrows, em dashes) used in source comments. HiDPI font scaling will use the fallback DPI method on Java 8, which is less accurate than the Java 9+ `GraphicsConfiguration.getDefaultTransform()` API.

### First Launch

On first launch, the application detects that no CSV data files exist and automatically generates a demo dataset containing:

| Entity | Count |
|---|---|
| Equipment | 5 items |
| Heroes | 6 heroes (all 6 roles) |
| Players | 8 players (Bronze → Master) |
| Teams | 3 teams |
| Match Records | 4 matches (3 decisive + 1 draw) |
| Admins | 2 admins (Super Admin + Moderator) |

The data is saved to `data/*.csv` on first launch and reloaded on subsequent runs.

---

## 3. Default Login Accounts

Login credentials are printed to the console on every launch. Here are the defaults:

### Admin Accounts

| ID | Name | Level | Password |
|---|---|---|---|
| `A001` | AdminMaster | Super Admin | `admin123` |
| `A002` | ModHelper | Moderator | `admin123` |

Super Admins have all permissions. Moderators have limited permissions (MANAGE_PLAYERS, MANAGE_TEAMS, VIEW_LOGS).

### Player Accounts

| ID | Name | Rank | Password |
|---|---|---|---|
| `P001` | DragonSlayer | Diamond | `player123` |
| `P002` | MoonGoddess | Platinum | `player123` |
| `P003` | IronWall | Gold | `player123` |
| `P004` | StarArrow | Master | `player123` |
| `P005` | HealingDew | Silver | `player123` |
| `P006` | ShadowStrike | Diamond | `player123` |
| `P007` | WarHorse | Gold | `player123` |
| `P008` | PhoenixFire | Bronze | `player123` |

---

## 4. Implemented Features

### Core Features

| Feature | Description |
|---|---|
| **Player Lookup** | Search players by ID, name, rank, or role. View detailed stats including W/L record, win rate, team affiliation, hero pool, and match history. Admin users can Add/Edit/Delete players with instant CSV persistence. |
| **Team Overview** | Browse teams in a split-pane layout: team list (left) + team info & member roster (right) with draggable dividers. Teams include Coach and Region fields. Admin users can Add/Edit/Delete teams with checkbox roster management. |
| **Hero Browser** | Browse 45 real Honor of Kings heroes across all 6 roles (Tank, Warrior, Assassin, Mage, Marksman, Support). View base combat stats (HP, ATK, DEF, AP, ASPD, SPD), combat power rating, and recommended equipment with prices and stat bonuses. Searchable and filterable by role. |
| **Leaderboard** | Ranked player leaderboard sorted by tier (descending) then win rate (descending). Displays rank, ID, name, win rate, games played, and team affiliation. |
| **Account Management** | Full account lifecycle: registration, login, profile editing (username/password), self-deletion. Super Admin panel (5th tab) for viewing all users, deleting accounts, and resetting passwords. |
| **Data Management** | Admin-gated CRUD operations for Players and Teams. All modifications persist immediately to CSV via `FileStorageService.saveAll()`. Bidirectional data consistency maintained (Team↔Player). |
| **Authentication** | Role-based login (Player vs Admin) with per-user passwords. Super Admin privilege level with full system access. Admin permission enforcement for protected operations. |

### Extra Credit Features

| Extra Credit | Description |
|---|---|
| **10.3 — Swing GUI** | Full graphical interface with CardLayout navigation (Login → Dashboard), 5-tab dashboard (Player Lookup, Team Overview, Hero Browser, Leaderboard, Account Management for Super Admin), JTable-based data display with selection-driven detail panes, JSplitPane layouts with draggable dividers, styled login form with password hints, top bar with user info and logout button, Register/Profile dialogs, DPI-aware font scaling via `UIManager` iteration. |
| **10.4 — Data Persistence** | CSV file I/O via `FileStorageService`. Two-pass loading strategy resolves bidirectional object references (Team↔Player, Hero↔Equipment) after all entities are parsed. Data auto-saves on window close with error confirmation dialog. Intelligent hero seeding: old data files automatically upgraded to 45 heroes on launch. One CSV file per entity type in the `data/` directory. |

### Data Summary

| Entity | Count | Examples |
|---|---|---|
| Heroes | 45 | Li Bai (Assassin), Diao Chan (Mage), Xiang Yu (Tank), Hou Yi (Marksman), Cai Wenji (Support), Guan Yu (Warrior) |
| Equipment | 10 | Infinity Blade, Guardian Armor, Arcane Staff, Swift Boots, Oracle Pendulum |
| Players | 8 | DragonSlayer (Diamond), StarArrow (Master), MoonGoddess (Platinum) |
| Teams | 3 | AG Super Play, eStarPro, Wolves |
| Matches | 4 | 3 decisive + 1 draw |
| Admins | 2 | AdminMaster (Super Admin), ModHelper (Moderator) |

---

## 5. Java Concepts Used

### Inheritance & Polymorphism

- `Person` (abstract) → `Player`, `Admin` subclasses
- Abstract methods `getRole()` and `getDashboardInfo()` provide polymorphic display strings
- `HeroStats`, `MatchPlayerStats` — immutable value objects

### Interfaces

| Interface | Implemented By | Purpose |
|---|---|---|
| `Identifiable` | Person, Hero, Equipment, Team, MatchRecord | Unified ID/name contract for HashMap lookups |
| `Persistable` | Player, Admin, Hero, Equipment, Team, MatchRecord | CSV serialization contract (toCsvRow/fromCsvRow) |
| `Searchable` | Player, Hero, Equipment, Team | Keyword matching for unified search |

### Collections

- `HashMap<String, T>` — O(1) ID lookup for all 6 entity types in GameDataManager
- `ArrayList<T>` — ordered iteration for table display and leaderboard sorting
- `Map<Player, MatchPlayerStats>` — per-player performance data in MatchRecord
- `Set<AdminPermission>` — admin permission management
- `Map<String, Integer>` — equipment stat bonuses

### Enums

`HeroRole`, `EquipmentType`, `PlayerRank` (with tier ordering), `AdminLevel`, `AdminPermission` — all with `displayName` for UI rendering.

### File I/O

`java.nio.file.Files` with `StandardCharsets.UTF_8` for CSV read/write. `BufferedReader`/`BufferedWriter`-based parsing with graceful error handling for missing files and malformed rows.

### Swing GUI

`JFrame`, `CardLayout`, `JPanel`, `JTabbedPane`, `JTable` with `DefaultTableModel`, `JSplitPane`, `JScrollPane`, `GridBagLayout`, `BorderLayout`, `FlowLayout`, `JOptionPane` for error dialogs, `WindowListener` for save-on-close.

### Additional Concepts

- Constructor injection for service dependencies (no static singletons)
- Runnable callbacks for inter-panel communication (decoupled from MainFrame)
- Immutable object pattern (`MatchRecord` core fields are `final`)
- Defensive copies (`getPlayers()` returns `new ArrayList<>(players)`)
- Two-pass data loading with deferred reference resolution

---

## 6. AI Usage Summary

This project was developed with AI assistance across multiple roles:

| Role | Contributions |
|---|---|
| **Architect Agent** | Designed OOP class hierarchy (Person→Player/Admin), 3 interfaces, ID-based reference pattern, dual-storage collections strategy, 5 enums, 2 value objects, 5 service classes. Created text-based UML diagrams and class responsibility breakdown. |
| **Implementation Agent** | Generated 17 model classes + 10 supporting types (enums, value objects, interfaces). Implemented 4 service classes (FileStorageService with two-pass CSV loading, GameDataManager with HashMap+ArrayList dual storage, SearchService with formatted detail views, AuthenticationService with permission enforcement). Built Swing GUI layer (MainFrame, LoginPanel, DashboardPanel with 4 tabs) and Main entry point with demo data generator. Fixed High-DPI font scaling and button visibility issues. |
| **Testing/Reviewer Agent** | Diagnosed Windows GBK encoding compilation failure — identified UTF-8 characters in source comments as the root cause and documented the `-encoding UTF-8` compiler flag solution. |
| **Documentation Agent** | Maintained `ai/prompts.md` (6 interaction records), `ai/agent-log.md` (contributions grouped by agent role), `docs/plan.md` (finalized UML and architecture), and this `README.md`. |

All AI-generated code was reviewed, compiled, and tested by the human developer before integration.

---

## 7. Known Limitations

| Limitation | Detail |
|---|---|
| **Hardcoded passwords** | Default passwords (`player123` / `admin123`) are stored as constants in `AuthenticationService`. A production system would hash passwords and store them per-user. |
| **No data validation in GUI** | The GUI does not currently expose Add/Edit/Delete forms — data management is available only through the `GameDataManager` API. Adding CRUD UI panels is a natural next step. |
| **MatchRecord fromCsvRow is a placeholder** | Due to MatchRecord's immutability (final fields), `fromCsvRow()` cannot reconstruct a full object. Loading is handled by `FileStorageService` which constructs MatchRecord objects directly after resolving all references. |
| **Thread safety** | The service layer is not synchronized. Concurrent access from multiple threads would require synchronization in `GameDataManager`. |
| **Java 8 compatibility constraints** | Code avoids `String.isBlank()`, `List.of()`, `var`, and other Java 11+ APIs. Minor workaround: `trim().isEmpty()` is used instead of `isBlank()`. |
| **Metal Look & Feel** | Uses the cross-platform Metal L&F instead of the native Windows L&F because Windows L&F ignores `setBackground()` on `JButton`, causing invisible button text. Metal ensures consistent button rendering across platforms. |
| **StatisticsService not implemented** | The originally-planned `StatisticsService` was deferred — `SearchService` handles basic query logic. Advanced analytics (aggregate win rates, hero popularity rankings) would require a dedicated statistics layer. |
| **CSV injection risk** | Entity names containing `;`, `\|`, or `:` characters would break CSV parsing. Input sanitization is not currently enforced. |
