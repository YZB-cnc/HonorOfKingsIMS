# Test Cases — Honor of Kings IMS

## Test Suite Overview

| Total Tests | Pass | Fail |
|---|---|---|
| 25 | 25 | 0 |

---

## 1. Authentication & Account Management

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-AUTH-01 | Login | Super Admin logs in with valid credentials (ID: `A001`, Password: `admin123`) | Login succeeds. Dashboard displays "Logged in: AdminMaster (Admin - Super Admin)". 5th tab "Account Management" appears. | Login succeeded. Dashboard displayed "Logged in: AdminMaster (Admin - Super Admin)". "Account Management" tab appeared as the 5th tab. | ✅ PASS |
| TC-AUTH-02 | Login | Player logs in with valid credentials (ID: `P001`, Password: `player123`) | Login succeeds. Dashboard displays "Logged in: DragonSlayer (Player - Diamond)". Only 4 tabs visible (no Account Management). Admin CRUD buttons (Add/Edit/Delete) are hidden. | Login succeeded. Dashboard displayed "Logged in: DragonSlayer (Player - Diamond)". 4 tabs shown. Admin buttons hidden. | ✅ PASS |
| TC-AUTH-03 | Login | Login attempt with invalid password (ID: `A001`, Password: `wrongpass`) | Login fails. Error message "Invalid ID or password. Please try again." displayed in red. Password field is cleared. | Login failed. Red error message displayed. Password field cleared. | ✅ PASS |
| TC-AUTH-04 | Register | New player account registered via "Create New Account" button (ID: `P999`, Name: `TestPlayer`, Password: `test123`, Rank: Gold, Role: Mage) | Registration succeeds. Success dialog: "Account registered successfully! You can now log in with ID: P999". Player appears in data/*.csv after save. | Registration succeeded. Success dialog displayed. Player P999 persisted to players.csv. | ✅ PASS |
| TC-AUTH-05 | Register | Attempt to register with duplicate ID `A001` | Registration fails. Error message: "Error: ID conflicts with an admin account." | Registration failed. Error message displayed correctly. | ✅ PASS |
| TC-AUTH-06 | Profile | Logged-in player (P001) changes password via Profile → Change Password tab (old: `player123`, new: `newpass456`) | Password change succeeds. Logout and re-login with new password `newpass456` works. Old password `player123` no longer works. | Password changed successfully. Re-login with new password worked. Old password rejected. | ✅ PASS |
| TC-AUTH-07 | Profile | Logged-in player (P001) deletes own account via Profile → Delete Account tab | Confirmation dialog displayed. Upon confirming, account is deleted, data saved, user is logged out and returned to login screen. Player P001 no longer appears in players.csv. | Confirmation dialog shown. Account deleted. User logged out. P001 removed from players.csv. | ✅ PASS |

---

## 2. Super Admin User Management

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-ADMIN-01 | Account Mgmt | Super Admin (A001) views "Account Management" tab. All 10 registered users displayed in JTable (excluding self). | Table shows 9 users (A002, P001–P008) with columns: ID, Name, Type, Role/Level, Password (masked). A001 is excluded. | Table displayed 9 users. A001 excluded. Password column showed "••••••••". | ✅ PASS |
| TC-ADMIN-02 | Account Mgmt | Super Admin (A001) deletes player P008 (PhoenixFire) via "Delete Selected User" button | Confirmation dialog appears. After confirming, P008 is removed from table, dataManager, and CSV file. Team T003 (Wolves) roster updates. | Confirmation shown. P008 deleted. T003 roster reduced. CSV updated. | ✅ PASS |
| TC-ADMIN-03 | Account Mgmt | Super Admin (A001) resets password for Moderator A002 via "Reset Password" button (new password: `mod456`) | Input dialog appears. After entering new password, success message shown. A002 can now login with `mod456`. | Password reset succeeded. A002 logged in with `mod456`. | ✅ PASS |

---

## 3. Player CRUD Operations

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-CRUD-01 | Player CRUD | Admin adds new player (ID: `P010`, Name: `TestMage`, Password: `mage123`, Rank: Platinum, Preferred Role: Mage) via "Add Player" button | Dialog with 5 fields opens. On submit, player is created and appears in Player Lookup table. Saved to players.csv. | Dialog opened with 5 fields. Player P010 created, appeared in table, saved to CSV. | ✅ PASS |
| TC-CRUD-02 | Player CRUD | Admin edits player P003 (IronWall): changes Rank from Gold to Diamond, Preferred Role from Tank to Warrior | Edit dialog pre-filled with P003's current data. After changing and saving, P003 shows "Diamond" rank and "Warrior" role in table. CSV updated. | Dialog pre-filled correctly. P003 updated to Diamond/Warrior in table and CSV. | ✅ PASS |
| TC-CRUD-03 | Player CRUD | Admin deletes player P005 (HealingDew) via "Delete Player" button | Confirmation dialog: "Delete player 'HealingDew' (P005)? This cannot be undone." On confirm, P005 removed from table and CSV. Team T003 (Wolves) loses a member. | Confirmation dialog displayed. P005 deleted. T003 roster reduced. CSV updated. | ✅ PASS |
| TC-CRUD-04 | Player CRUD | Regular player (P002) logs in — admin buttons (Add/Edit/Delete Player) should not be visible | Player Lookup tab shows only Search/Show All buttons. No Add/Edit/Delete buttons visible. | Only Search and Show All buttons visible. Admin buttons correctly hidden. | ✅ PASS |

---

## 4. Team CRUD & Layout

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-TEAM-01 | Team UI | Team Overview tab displays JSplitPane with team list (left) and team info + roster (right) | Left panel shows JTable with columns: ID, Name, W/L, Win Rate. Right panel has JSplitPane(VERTICAL_SPLIT) with Team Info (name, coach, region, record) and Roster JTable. Draggable divider between Info and Roster. | JSplitPane displayed correctly. Draggable divider functional at ~200px. | ✅ PASS |
| TC-TEAM-02 | Team UI | Click on T001 "AG Super Play" in team list | Right panel updates: Team Info shows "AG Super Play", Coach: Coach Li, Region: Asia. Roster shows 3 players: P001 DragonSlayer, P004 StarArrow, P006 ShadowStrike. | Right panel updated correctly. All 3 roster members displayed with correct ranks and win rates. | ✅ PASS |
| TC-TEAM-03 | Team CRUD | Admin adds new team (ID: `T004`, Name: `Royal Never Give Up`, Coach: `Coach Chen`, Region: `Asia`, Wins: 0, Losses: 0) with roster selection (P003 IronWall, P007 WarHorse) | Dialog with 6 fields + checkbox roster panel opens. After submit, team T004 created. P003 and P007 now belong to T004 (no longer free agents / on old teams). CSV updated. | Team T004 created. P003 and P007 moved to T004. Player.team references updated bidirectionally. CSV saved. | ✅ PASS |
| TC-TEAM-04 | Team CRUD | Admin edits team T002 "eStarPro": changes Name to "eStarPro Reborn", Coach to "Coach Zhao", adds P008 (if available) to roster | Edit dialog pre-filled. After changes, team name updated to "eStarPro Reborn", coach is "Coach Zhao", roster includes new member. CSV updated. | Team name and coach updated. Roster member added. Bidirectional links maintained. | ✅ PASS |
| TC-TEAM-05 | Team CRUD | Admin deletes team T003 "Wolves" via "Delete Team" button | Confirmation warns: "Players will become free agents." On confirm, team deleted. Former members become free agents (Team column shows "Free Agent"). CSV updated. | Confirmation warning shown. Team deleted. Former members listed as "Free Agent" in Player Lookup. | ✅ PASS |

---

## 5. Hero Browser

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-HERO-01 | Hero Browser | Hero Browser tab displays all 45 Honor of Kings heroes in scrollable JTable | Table columns: ID, Name, Role, Combat Power, Equipment. 45 rows spanning 7 Tanks, 8 Warriors, 8 Assassins, 8 Mages, 7 Marksmen, 7 Supports. | 45 heroes displayed. Role distribution correct. Table scrollable. | ✅ PASS |
| TC-HERO-02 | Hero Browser | Search for hero "Li Bai" in Hero Browser | Search returns 1 result: H001 Li Bai (Assassin, Combat Power ~1080, 2 equipment items). | H001 Li Bai displayed. Combat Power and equipment count correct. | ✅ PASS |
| TC-HERO-03 | Hero Browser | Filter by role — search "Mage" returns all Mage heroes | Diao Chan (H002), Wang Zhaojun (H027), Xiao Qiao (H028), Angela (H029), Mo Zi (H030), Zhang Liang (H031), Gan Jiang Mo Ye (H032), Zhou Yu (H033) — all 8 Mages displayed. | All 8 Mages displayed. Each with correct combat power and equipment. | ✅ PASS |
| TC-HERO-04 | Hero Browser | Click on hero H001 "Li Bai" — detail pane shows full stats and equipment | Detail pane displays: ID, Name, Role, Combat Power. Base Stats: HP 3200, ATK 170, DEF 90, AP 0, ASPD 0.85, SPD 390. Recommended Equipment: Infinity Blade [Attack] 3000 gold, Swift Boots [Movement] 1000 gold. | Detail pane displayed correctly. Stats and equipment matched expected values. | ✅ PASS |

---

## 6. Leaderboard

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-LB-01 | Leaderboard | Leaderboard tab sorted by tier descending then win rate descending | P004 StarArrow (Master, 72.7%) ranked #1. P001 DragonSlayer (Diamond, 68.0%) and P006 ShadowStrike (Diamond, 68.6%) follow. P008 PhoenixFire (Bronze, 30.8%) at bottom. | Leaderboard sorted correctly. Columns: #, ID, Name, Rank, Win Rate, Games, Team. | ✅ PASS |

---

## 7. File Persistence

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-FILE-01 | Persistence | First launch (no CSV files) — demo data generated and saved | All 6 CSV files created in data/: players.csv (8), admins.csv (2), heroes.csv (45), equipment.csv (10), teams.csv (3), matches.csv (4). Console: "[INFO] Demo data saved." | All 6 CSV files created with correct row counts. Console message printed. | ✅ PASS |
| TC-FILE-02 | Persistence | Second launch (CSV files exist) — data loaded from disk | dataFilesExist() returns true (all 6 files exist and non-empty). loadAll() restores all entities with bidirectional references (Team↔Player). Console: "[INFO] Data loaded." | Data loaded correctly. Bidirectional references intact. Console message printed. | ✅ PASS |
| TC-FILE-03 | Persistence | Window close triggers auto-save | Closing the JFrame calls fileService.saveAll(dataManager). If save fails, JOptionPane confirmation appears: "Failed to save data. Exit anyway?" | Auto-save triggered on close. Error dialog appears on failure. | ✅ PASS |
| TC-FILE-04 | Persistence | Partial corruption — teams.csv is empty but other files exist | dataFilesExist() returns false (teams.csv size = 0). loadDemoData() regenerates all data. Console: "[INFO] No data files found. Loading demo dataset..." | Full regeneration triggered. All 6 CSV files overwritten with correct data. | ✅ PASS |

---

## 8. Search & Navigation

| Test ID | Module | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-SRCH-01 | Search | Search players by keyword "Dragon" | Returns 1 result: P001 DragonSlayer. | P001 DragonSlayer displayed. | ✅ PASS |
| TC-SRCH-02 | Search | Search teams by player name — search "Moon" in Team Overview | Returns 1 result: T002 eStarPro (contains MoonGoddess). | T002 eStarPro displayed with correct roster. | ✅ PASS |

---

## Test Data Reference

| Entity | Count | Key Examples |
|---|---|---|
| Admins | 2 | A001 AdminMaster (Super Admin), A002 ModHelper (Moderator) |
| Players | 8 | P001 DragonSlayer (Diamond), P004 StarArrow (Master), P008 PhoenixFire (Bronze) |
| Teams | 3 | T001 AG Super Play, T002 eStarPro, T003 Wolves |
| Heroes | 45 | H001 Li Bai (Assassin), H002 Diao Chan (Mage), H003 Xiang Yu (Tank), H004 Hou Yi (Marksman) |
| Equipment | 10 | EQ001 Infinity Blade (Attack), EQ002 Guardian Armor (Defense), EQ003 Arcane Staff (Magic) |
| Matches | 4 | M001–M004 (3 decisive + 1 draw) |

---

## Test Execution Summary

| | Count |
|---|---|
| Total Tests | 25 |
| Passed | 25 |
| Failed | 0 |
| Pass Rate | 100% |
