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
- **Inheritance:** `Person` (abstract) as superclass, `Player` and `Admin` as subclasses.
- **Interfaces (3):** `Identifiable` (getId/getName), `Persistable` (toCsvRow/fromCsvRow), `Searchable` (matchesKeyword).
- **Enums:** `HeroRole`, `EquipmentType`, `PlayerRank`, `AdminLevel`, `AdminPermission`.
- **Value Objects (immutable):** `HeroStats`, `MatchPlayerStats`.
- **Collections:** `ArrayList` for ordered lists and `HashMap<String, T>` for O(1) ID lookups.
- **ID-Based References:** Cross-object references use String IDs, resolved via `GameDataManager` — avoids circular graphs and simplifies CSV serialization.
- **File I/O:** Standard Java file streams for reading/writing CSV data (one file per entity type).
- **GUI Components:** `JFrame`, `JPanel`, `JButton`, and action listeners for event handling.

## 4. Initial Class Design (Finalized by Architect Agent)

### Model Classes
- **Abstract:** `Person` (id, name, registerDate; abstract getRole(), getDashboardInfo())
- **Subclasses:** `Player` (rank, winCount, loseCount, preferredRole, teamId), `Admin` (adminLevel, permissions Set)
- **Entities:** `Hero` (role, baseStats, recommendedEquipmentIds), `Equipment` (type, statMap, price), `Team` (name, creationDate, playerIds, totalWins, totalLosses), `MatchRecord` (date, teamAId, teamBId, winnerTeamId, duration, mvpPlayerId, performances Map — immutable)

### Value Objects (immutable)
- `HeroStats` (hp, attack, defense, abilityPower, attackSpeed, moveSpeed)
- `MatchPlayerStats` (kills, deaths, assists, goldEarned, damageDealt)

### Enums
- `HeroRole`: TANK, WARRIOR, ASSASSIN, MAGE, MARKSMAN, SUPPORT
- `EquipmentType`: ATTACK, DEFENSE, MAGIC, MOVEMENT, SUPPORT
- `PlayerRank`: BRONZE, SILVER, GOLD, PLATINUM, DIAMOND, MASTER, GRANDMASTER
- `AdminLevel`: SUPER_ADMIN, MODERATOR
- `AdminPermission`: MANAGE_PLAYERS, MANAGE_HEROES, MANAGE_EQUIPMENT, MANAGE_TEAMS, MANAGE_MATCHES, VIEW_LOGS

### Interfaces
- `Identifiable` → getId(), getName() — all entities
- `Persistable` → toCsvRow(), fromCsvRow(row) — all entities
- `Searchable` → matchesKeyword(keyword) — Player, Hero, Equipment, Team

### Service Classes
- `AuthenticationService` — login/logout, session state, admin permission checks
- `GameDataManager` — central registry (HashMap + ArrayList dual storage), CRUD, ID generation
- `SearchService` — unified keyword search across Searchable entities
- `FileStorageService` — CSV save/load, one file per entity type
- `StatisticsService` — derived stats (win rates, rankings, hero popularity)

### View Classes (Console, GUI later)
- `ConsoleView` — command-line menu and output
- `MainFrame`, `LoginPanel`, `DashboardPanel` — Swing GUI (extra credit phase)

## 5. UML (Designed by Architect Agent — 2026-06-17)

### 5.1 Inheritance & Interfaces

```
                    ┌─────────────────┐
                    │  «interface»    │
                    │  Identifiable   │
                    │ +getId():String │
                    │ +getName():Str  │
                    └───────┬─────────┘
                            │ implements
            ┌───────────────┼───────────────┐
            │               │               │
    ┌───────┴───────┐  ┌────┴─────┐  ┌──────┴──────┐
    │ Person (abstract)│  │  Hero   │  │  Equipment  │
    │ -id, -name,     │  │         │  │             │
    │ -registerDate   │  │         │  │             │
    └───┬─────────────┘  └─────────┘  └─────────────┘
        │ extends
   ┌────┴────────────┐
   │                 │
┌──┴──────┐  ┌───────┴──────────┐
│ Player  │  │  Admin            │
│ -rank   │  │  -adminLevel      │
│ -wins   │  │  -permissions:Set │
│ -teamId │  └──────────────────┘
└─────────┘

Additional interfaces:
  «interface» Persistable  → toCsvRow(), fromCsvRow(row)
  «interface» Searchable   → matchesKeyword(keyword): boolean
```

### 5.2 Class Relationships (ID-Based Reference Pattern)

```
  Team (1) ─────────Aggregation────────► Player (*)
  (Team.playerIds: List<String>)       (Player.teamId: String, nullable)

  Hero (*) ─────────Aggregation────────► Equipment (*)
  (Hero.equipmentIds: List<String>)

  MatchRecord ──Association──► Team (2: teamA, teamB)
  MatchRecord ──Association──► Player (MVP + performance map)
```

All cross-class references use String IDs, resolved through GameDataManager.
This avoids circular object graphs and simplifies CSV serialization.

### 5.3 Service Layer

```
AuthenticationService ──► GameDataManager (central registry)
SearchService ──────────► GameDataManager
FileStorageService ─────► GameDataManager (save/load CSV)
StatisticsService ──────► GameDataManager (read-only queries)
```

### 5.4 Collections (in GameDataManager)

| Registry | Type |
|---|---|
| playersById | HashMap<String, Player> |
| heroesById | HashMap<String, Hero> |
| equipmentById | HashMap<String, Equipment> |
| teamsById | HashMap<String, Team> |
| matchesById | HashMap<String, MatchRecord> |
| playersList | ArrayList<Player> |
| teamsList | ArrayList<Team> |

### 5.5 Enums

HeroRole: TANK, WARRIOR, ASSASSIN, MAGE, MARKSMAN, SUPPORT
EquipmentType: ATTACK, DEFENSE, MAGIC, MOVEMENT, SUPPORT
PlayerRank: BRONZE, SILVER, GOLD, PLATINUM, DIAMOND, MASTER, GRANDMASTER
AdminLevel: SUPER_ADMIN, MODERATOR
AdminPermission: MANAGE_PLAYERS, MANAGE_HEROES, MANAGE_EQUIPMENT, MANAGE_TEAMS, MANAGE_MATCHES, VIEW_LOGS

### 5.6 Value Objects

HeroStats: hp, attack, defense, abilityPower, attackSpeed, moveSpeed
MatchPlayerStats: kills, deaths, assists, goldEarned, damageDealt

### 5.7 Class Responsibility Breakdown

| Class | Category | Single Responsibility |
|---|---|---|
| `Identifiable` | Interface | Contract: every entity has a unique ID and display name |
| `Persistable` | Interface | Contract: entity can serialize to/from a CSV row string |
| `Searchable` | Interface | Contract: entity can test whether it matches a keyword search |
| `Person` | Abstract Model | Shared identity fields (id, name, registerDate); declares abstract `getRole()` and `getDashboardInfo()` |
| `Player` | Model | Competitive stats, rank, team affiliation; computes `getWinRate()`; searchable by name/rank/role |
| `Admin` | Model | Admin level and permission set; used by `AuthenticationService` for access control |
| `Hero` | Model | Base combat stats and role; references recommended equipment by ID; searchable by name/role |
| `Equipment` | Model | Stat bonuses, type, price; searchable by name/type |
| `Team` | Model | Aggregates player IDs; tracks team W/L record; searchable by name |
| `MatchRecord` | Model | Links two teams, records winner, MVP, per-player stats; **immutable** after creation |
| `HeroStats` | Value Object | Immutable: hp, attack, defense, abilityPower, attackSpeed, moveSpeed |
| `MatchPlayerStats` | Value Object | Immutable: kills, deaths, assists, goldEarned, damageDealt |
| `GameDataManager` | Service | Central registry; owns all HashMaps; enforces ID uniqueness; all mutations go through here |
| `AuthenticationService` | Service | Validates credentials; manages current session; enforces admin-only operations |
| `SearchService` | Service | Delegates to `entity.matchesKeyword()`; returns typed result lists; ranks by relevance |
| `FileStorageService` | Service | Reads/writes CSV files (one per entity type); handles parse errors gracefully; implements **Extra Credit 10.4** |
| `StatisticsService` | Service | Computes derived statistics across entities; read-only, no mutation |
| `ConsoleView` | View | Command-line menu system and formatted output; primary interface before GUI |
| `MainFrame` | View (Swing) | Top-level `JFrame`; hosts `LoginPanel` and `DashboardPanel` via `CardLayout`; implements **Extra Credit 10.3** |
| `LoginPanel` | View (Swing) | Login form with ID/password fields; delegates to `AuthenticationService` |
| `DashboardPanel` | View (Swing) | Tabbed interface: lookup, overview, details, leaderboards; uses `JTable` for data display |

### 5.8 Architecture Evaluation — Extra Credit Alignment

**Extra Credit 10.3 (Swing GUI):** The architecture separates the View layer from Services and Models. `ConsoleView` serves as the initial interface; `MainFrame`, `LoginPanel`, and `DashboardPanel` are Swing classes that call the same Service layer. No model changes are needed when adding the GUI — only new View classes. This follows the open/closed principle: services are closed for modification but open for consumption by any presentation layer.

**Extra Credit 10.4 (Data Persistence):** The `Persistable` interface forces every entity to implement `toCsvRow()` and `fromCsvRow()`. `FileStorageService` iterates over `GameDataManager` registries at shutdown (save) and populates them at startup (load). The ID-based reference pattern was chosen specifically to make CSV serialization trivial — no nested object graphs to flatten. Each entity type gets its own CSV file. The design supports incremental saves and partial loads with graceful error handling for malformed rows.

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