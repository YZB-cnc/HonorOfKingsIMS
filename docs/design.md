# System Architecture — Honor of Kings IMS

## 1. High-Level Architecture

The system follows a layered **Model–Service–View** architecture with CSV file persistence.

```
┌──────────────────────────────────────────────────────────────┐
│                    VIEW LAYER (Swing)                        │
│  ┌──────────┐  ┌───────────────┐  ┌──────────────────────┐  │
│  │ LoginPanel│  │ DashboardPanel│  │ RegisterDialog       │  │
│  │ (Card 1)  │  │ (Card 2)      │  │ ProfileDialog        │  │
│  │           │  │ ┌───────────┐ │  │ UserManagementPanel  │  │
│  │           │  │ │JTabbedPane│ │  └──────────────────────┘  │
│  │           │  │ │ 5 Tabs    │ │                           │
│  │           │  │ │ Player    │ │                           │
│  │           │  │ │ Team      │ │                           │
│  │           │  │ │ Hero      │ │                           │
│  │           │  │ │ Leaderbrd │ │                           │
│  │           │  │ │ Acct Mgmt │ │ (Super Admin only)       │
│  │           │  │ └───────────┘ │                           │
│  └──────────┘  └───────────────┘                            │
│  MainFrame (CardLayout, 960×680)                            │
├──────────────────────────────────────────────────────────────┤
│                   SERVICE LAYER                              │
│  ┌─────────────────┐  ┌─────────────────┐                   │
│  │AuthenticationSvc│  │ SearchService   │                   │
│  │ login/logout     │  │ searchPlayers() │                   │
│  │ register/delete  │  │ searchHeroes()  │                   │
│  │ changePassword   │  │ searchTeams()   │                   │
│  │ isSuperAdmin()   │  │ getHistory()    │                   │
│  └────────┬────────┘  └────────┬────────┘                   │
│           │                    │                             │
│  ┌────────┴────────────────────┴────────┐                    │
│  │         GameDataManager              │                    │
│  │  HashMap<String,T> + ArrayList<T>    │                    │
│  │  (dual storage for 6 entity types)   │                    │
│  └────────┬─────────────────────────────┘                    │
│           │                                                  │
│  ┌────────┴────────┐                                         │
│  │FileStorageService│  CSV read/write (6 files)              │
│  │ Two-pass load    │  Pass 1: entities + scalars            │
│  │ Auto-save on exit│  Pass 2: resolve object references     │
│  └─────────────────┘                                         │
├──────────────────────────────────────────────────────────────┤
│                    MODEL LAYER                               │
│  ┌─────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐     │
│  │ Person  │  │  Hero    │  │Equipment │  │  Team    │     │
│  │(abstract)│  │(Stats)   │  │(Bonuses) │  │(Coach,   │     │
│  │id,name, │  │role,equip│  │type,price│  │ Region)  │     │
│  │password │  └──────────┘  └──────────┘  └──────────┘     │
│  └──┬───┬──┘                                                 │
│     │   │            ┌──────────────┐  ┌──────────────┐     │
│  ┌──┴┐ ┌┴──┐        │ MatchRecord  │  │ HeroStats    │     │
│  │Player│ │Admin│     │(immutable)   │  │MatchPlayerSt │     │
│  │rank  │ │level│     │teamA/B,winner│  │(value obj)   │     │
│  │team  │ │perms│     │MVP,perform.  │  └──────────────┘     │
│  └─────┘ └────┘       └──────────────┘                       │
├──────────────────────────────────────────────────────────────┤
│                   PERSISTENCE                                │
│  data/players.csv   data/admins.csv   data/heroes.csv       │
│  data/teams.csv     data/equipment.csv data/matches.csv     │
└──────────────────────────────────────────────────────────────┘
```

## 2. Class Models

### 2.1 Inheritance Hierarchy

```
Identifiable (interface)          Persistable (interface)       Searchable (interface)
├── Person (abstract)             ├── Player                   ├── Player
│   ├── Player                    ├── Admin                    ├── Hero
│   └── Admin                     ├── Hero                     ├── Equipment
├── Hero                          ├── Equipment                └── Team
├── Equipment                     ├── Team
├── Team                          └── MatchRecord
└── MatchRecord
```

### 2.2 Core Entities

| Class | Key Fields | Implements |
|---|---|---|
| `Person` (A) | id, name, password, registerDate | Identifiable |
| `Player` | rank (PlayerRank), winCount, loseCount, preferredRole (HeroRole), team (Team), heroPool (List\<Hero\>) | Persistable, Searchable |
| `Admin` | adminLevel (AdminLevel), permissions (Set\<AdminPermission\>) | Persistable |
| `Hero` | role (HeroRole), baseStats (HeroStats), recommendedEquipment (List\<Equipment\>) | Identifiable, Persistable, Searchable |
| `Equipment` | type (EquipmentType), statBonuses (Map\<String,Integer\>), price | Identifiable, Persistable, Searchable |
| `Team` | name, coach, region, creationDate, players (List\<Player\>), totalWins, totalLosses | Identifiable, Persistable, Searchable |
| `MatchRecord` | date, teamA, teamB, winner, duration, mvp, playerPerformances (Map) | Identifiable, Persistable |

### 2.3 Supporting Types

| Type | Values / Fields |
|---|---|
| `HeroRole` (enum) | TANK, WARRIOR, ASSASSIN, MAGE, MARKSMAN, SUPPORT |
| `EquipmentType` (enum) | ATTACK, DEFENSE, MAGIC, MOVEMENT, SUPPORT |
| `PlayerRank` (enum) | BRONZE(1) → SILVER(2) → GOLD(3) → PLATINUM(4) → DIAMOND(5) → MASTER(6) → GRANDMASTER(7) |
| `AdminLevel` (enum) | SUPER_ADMIN, MODERATOR |
| `AdminPermission` (enum) | MANAGE_PLAYERS, MANAGE_HEROES, MANAGE_EQUIPMENT, MANAGE_TEAMS, MANAGE_MATCHES, VIEW_LOGS |
| `HeroStats` (value) | hp, attack, defense, abilityPower, attackSpeed, moveSpeed |
| `MatchPlayerStats` (value) | kills, deaths, assists, goldEarned, damageDealt |

## 3. Data Management Flow

### 3.1 Startup Sequence

```
main()
  ├── new GameDataManager()          ← empty in-memory store
  ├── new FileStorageService("data")
  ├── fileService.dataFilesExist()?
  │     ├── YES → fileService.loadAll(dataManager)
  │     │         ├── Pass 1: parse CSV → create entities → store in maps
  │     │         └── Pass 2: resolveHeroEquipment() → resolvePlayerHeroes()
  │     │                     → resolveTeamPlayers() → resolveMatches()
  │     └── NO  → loadDemoData(dataManager) → fileService.saveAll()
  ├── seedMissingHeroes(dataManager, fileService)
  │     └── if heroCount < 40 → inject 45 heroes → saveAll()
  ├── new AuthenticationService(dataManager)
  ├── new SearchService(dataManager)
  └── SwingUtilities.invokeLater() → MainFrame
```

### 3.2 GameDataManager — Dual Storage

| Collection | Type | Purpose |
|---|---|---|
| `playersById` | `HashMap<String, Player>` | O(1) lookup |
| `playersList` | `ArrayList<Player>` | Ordered iteration |
| (repeated for: admins, heroes, equipment, teams, matches) | | |

### 3.3 CSV Format

| File | Columns (delimited by `;`) |
|---|---|
| players.csv | id;name;regDate;password;rank;wins;losses;role;teamId;heroIds |
| admins.csv | id;name;regDate;password;level;permissions |
| heroes.csv | id;name;role;hp,atk,def,ap,aspd,spd;equipIds |
| equipment.csv | id;name;type;key:val\|key:val;price |
| teams.csv | id;name;coach;region;creationDate;playerIds;wins;losses |
| matches.csv | id;date;teamAId;teamBId;winnerId;duration;mvpId;perfData |

Sub-delimiters: `\|` for lists, `:` for key-value pairs, `,` for stats sub-records.

### 3.4 Shutdown Sequence

```
WindowListener.windowClosing()
  └── fileService.saveAll(dataManager)
        ├── savePlayers() → players.csv
        ├── saveAdmins()  → admins.csv
        ├── saveHeroes()  → heroes.csv
        ├── saveEquipment() → equipment.csv
        ├── saveTeams()   → teams.csv
        └── saveMatches() → matches.csv
```

## 4. UI Layout Structure

### 4.1 CardLayout Navigation

```
MainFrame (JFrame, 960×680)
└── CardLayout
    ├── "login"    → LoginPanel
    │                  ├── ID field, Password field
    │                  ├── Login button → authService.login()
    │                  ├── "Create New Account" → RegisterDialog
    │                  └── Password hint
    └── "dashboard" → DashboardPanel
                       ├── Top Bar (user info, data summary, Profile, Logout)
                       └── JTabbedPane (4 or 5 tabs)
                           ├── "Player Lookup"     (search + JTable + detail)
                           ├── "Team Overview"     (JSplitPane: list + detail)
                           ├── "Hero Browser"      (search + JTable + detail)
                           ├── "Leaderboard"       (ranked JTable)
                           └── "Account Management" (Super Admin only)
```

### 4.2 Team Overview Panel (JSplitPane Layout)

```
┌──────────────────┬──────────────────────────────────┐
│  Search Bar      │  Search Bar + Admin Buttons       │
├──────────────────┼──────────────────────────────────┤
│  Team List       │  JSplitPane (VERTICAL, ~200px)   │
│  JTable          │  ┌ Team Info ──────────────────┐ │
│  ID │Name │W/L   │  │ Name, Coach, Region, Date    │ │
│  T01│AG SP│45/12 │  │ Record: W/L (WinRate%)       │ │
│  T02│eStar│28/20 │  └──────────────────────────────┘ │
│  T03│Wolve│5/8   │  ════ draggable divider ════════ │
│                  │  ┌ Roster ─────────────────────┐ │
│                  │  │ JTable: ID, Name, Rank, WR   │ │
│                  │  │ P001│DragonSlayer│Diamond... │ │
│                  │  └──────────────────────────────┘ │
└──────────────────┴──────────────────────────────────┘
```

### 4.3 Hero Browser (JSplitPane Layout)

```
┌──────────────────────────────────────────────────────┐
│  Search Bar + [Search] [Show All]                     │
├──────────────────────────────────────────────────────┤
│  JSplitPane (VERTICAL, ~300px)                        │
│  ┌ Hero Table (45 rows) ───────────────────────────┐ │
│  │ ID   │ Name        │ Role      │ CP  │ Equipment │ │
│  │ H001 │ Li Bai      │ Assassin  │1080 │ 2 items   │ │
│  │ H003 │ Xiang Yu    │ Tank      │1105 │ 2 items   │ │
│  └──────────────────────────────────────────────────┘ │
│  ════════════ draggable divider ═══════════════════ │
│  ┌ Hero Details ───────────────────────────────────┐ │
│  │ ID: H001  Name: Li Bai  Role: Assassin          │ │
│  │ Combat Power: 1080                               │ │
│  │ Base Stats: HP:3200 ATK:170 DEF:90 ASPD:0.85   │ │
│  │ Recommended Equipment:                          │ │
│  │   Infinity Blade [Attack] 3000 gold              │ │
│  │   Swift Boots [Movement] 1000 gold               │ │
│  └──────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────┘
```

## 5. Key Design Decisions

| Decision | Rationale |
|---|---|
| **Direct object references** (not pure ID-based) | Simpler runtime navigation; CSV stores IDs for serialization |
| **HashMap + ArrayList dual storage** | O(1) lookup + ordered display in one manager |
| **Two-pass CSV loading** | Avoids circular dependency (Team↔Player) during deserialization |
| **MatchRecord immutability** | Match data should not change after recording |
| **Constructor injection** | Services passed to panels; no static singletons |
| **Runnable callbacks** | Inter-panel communication without direct references |
| **Intelligent hero seeding** | Automatic data migration: old 6-hero files upgraded to 45 |
| **Metal L&F** | Cross-platform consistency; respects JButton background colors |
| **DPI-aware font scaling** | All UIManager fonts scaled via screen resolution detection |
| **CardLayout navigation** | Clean login/dashboard separation; only one panel active |
