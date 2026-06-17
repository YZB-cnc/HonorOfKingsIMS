# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Honor of Kings Information Management System** — a Java desktop application for managing Honor of Kings game data (players, heroes, equipment, teams, match records). This is a university course project with extra-credit targets: Swing GUI and CSV file persistence.

The project is currently in the **planning phase** — no source code has been written yet. The authoritative design document is `docs/plan.md`.

## Technology Stack

- **Java** (standard edition, no framework)
- **Swing** — GUI toolkit (`JFrame`, `JPanel`, `JButton`, action listeners)
- **CSV file I/O** — data persistence via standard Java file streams (no database)
- **JUnit** — planned for testing

## Architecture

The design follows a layered **Model-Service-View** pattern:

- **Model** — `Person` (abstract superclass), `Player`, `Admin`, `Hero`, `Equipment`, `Team`, `MatchRecord`
- **Service** — `AuthenticationService`, `GameDataManager`, `SearchService`, `FileStorageService`
- **View (UI)** — `MainFrame`, `LoginPanel`, `DashboardPanel`

Core OOP concepts: inheritance (`Person` → `Player`/`Admin`), interfaces (`Searchable`, `Persistable`), collections (`ArrayList` for lists, `HashMap` for ID lookups).

## Key Files

| File | Purpose |
|---|---|
| `docs/plan.md` | **Authoritative design document** — requirements, class design, timeline, AI usage strategy |
| `docs/test-cases.md` | Planned test cases (currently empty) |
| `ai/prompts.md` | Log of prompts used with AI agents (currently empty) |
| `ai/agent-log.md` | Agent interaction log (currently empty) |
| `ai/reflection.md` | Final project reflection (currently empty) |

## Development Approach

Per the plan, implementation should proceed method-by-method rather than generating the entire project at once. The recommended order:

1. Core OOP models and services first
2. File I/O persistence
3. Swing GUI components (request layout structures before detailed event logic)
4. Testing and bug fixing
5. Documentation

## Build & Test Commands

No build system is configured yet. Expected commands (to be set up):

```bash
# Compile (no build tool yet — use javac directly or set up a build later)
javac -d bin src/**/*.java

# Run
java -cp bin Main

# Test (JUnit — not yet set up)
java -jar junit-platform-console-standalone.jar -cp bin:test --select-package tests
```
