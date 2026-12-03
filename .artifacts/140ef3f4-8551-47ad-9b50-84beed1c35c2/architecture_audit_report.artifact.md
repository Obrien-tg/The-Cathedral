# The Cathedral — End-to-End Architecture, Wiring Audit & Refactoring Report

This document records the exhaustive cross-system audit, live device verification on `R83L31RAMKT`, codebase cleanup, and domain-driven restructuring executed across `:core` and `:app`.

---

## 1. Cross-System Connection Matrix (8 Critical Handoffs)

| Handoff | Connected Surfaces | Verification Status | Architectural Implementation |
| :--- | :--- | :--- | :--- |
| **1. Weekly Rule → Schedule / Home / Pillars / Sanctuary** | `WeeklyIntention` ↔ `HomeScreen`, `ScheduleShaper`, `PillarsArchive`, `Philosophy` | **VERIFIED** | Full intention propagation (`weeklyAim`, per-pillar vows, `amplifiedPillarIds`) with dynamic task shaping and real-time UI synchronization. |
| **2. Historia Living Codex** | `WeeklyIntention` ↔ `ActiveCodexBookmarkCard`, `HomeScreen`, `The Sanctuary`, `FocusMode`, `Pillars Archive` | **VERIFIED** | Seamless bookmark tracking (`historiaCurrentPage`, `historiaWeeklyPageTarget`, `historiaPagesReadThisWeek`), quick-step actions (`+5P`, `+10P`, `LOG PAGES`), and Deep Work auto-logging. |
| **3. Home ↔ Horarium Schedule ↔ Gold Dust Vessels** | `PillarProgressEngine` ↔ `HomeScreen`, `FullScheduleScreen` | **VERIFIED** | Honest fidelity sync distinguishing between `SEALED` (settled gold fill) and `WINDOW CLOSED` (bronze/obsidian). |
| **4. Auto-Dictated Focus Mode** | `GetActivePillarUseCase` ↔ `FocusViewModel`, `FocusModeScreen` | **VERIFIED** | Automatic context resolution (top task → Weekly Rule vow → `PillarCodex` prompt), time-window awareness (`FIT WINDOW`), and expandable `ADJUST FOCUS` strip. |
| **5. Pillars Archive ↔ Keep-Like Note Boards** | `CathedralEntryRepository` ↔ `PillarsArchiveScreen` | **VERIFIED** | Strict `pillarId` isolation (`awakening`, `forge`, `archive`, `afternoon_grind`, `arena`, `sanctuary`), pin-to-top sorting, tap-to-edit, archive/delete, and `dd/MM/yyyy · HH:mm` timestamps. |
| **6. The Sanctuary (Philosophy)** | `PhilosophyScreen` ↔ Purpose Statement, `PillarsArchive`, Mindfulness Focus | **VERIFIED** | Sacred Purpose Statement anchored at top, `INSCRIBE REFLECTION` bound to `sanctuary`, and `COMMENCE STILLNESS` launching mindfulness sessions. |
| **7. Accountability & Purpose Integrity** | `ScheduleRepository` ↔ `HomeScreen` | **VERIFIED** | Broken Contract check (`I AM COMMITTED`) and 2-day rule strictly preserved. |
| **8. Navigation & Route Integrity** | `MainActivity` ↔ NavGraph (`HomeRoute`, `ScheduleRoute`, `FocusRoute`, `SkillTreeRoute`, `PhilosophyRoute`, etc.) | **VERIFIED** | Zero orphaned routes, zero dead buttons, clean back-stack behavior. |

---

## 2. Architectural Invariants & Key Components Documented (KDoc)

- **`PillarProgressEngine`**: Encapsulates fidelity vs. time-window calculation rules, maintaining strict separation between active, sealed, and window-closed vessel states.
- **`WeeklyIntention`**: Enforces week-rollover bookmark continuity and amplifications without data loss.
- **`ScheduleShaper`**: Dynamically injects living weekly project titles, book progress (`p. cur/tot`), and research prompts into the fixed Rule of Life.
- **`FocusContextResolver` (in `FocusViewModel`)**: Implements priority cascade for auto-dictated focus intent (task → vow → prompt).
- **`GoldDustPillarContainer`**: Renders monastic particle and golden hairline canvas shaders.

---

## 3. Build & Regression Verification

- **Unit Tests**: `./gradlew testDebugUnitTest` passed cleanly across all subprojects.
- **Debug Assembly**: `./gradlew :app:assembleDebug` completed successfully with zero warnings or errors.
- **Device Verification**: Verified on `R83L31RAMKT` via ADB force-stop persistence tests, Horarium auto-scroll / live meridian updates, and pillar-specific deep work sealing ceremonies.
