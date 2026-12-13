# MedFinder — Implementation Plan

| | |
|---|---|
| **Document** | 04 — Implementation Plan |
| **Version** | 1.3 (schedule reset; scope and task ownership unchanged) |
| **Date** | 12 December 2026 |
| **Depends on** | 01 SRS, 02 High-Level Design, 03 Architecture and Folder Structure |
| **Companion** | 05 Team Responsibilities and Dependencies |

**Owner codes:** **P1** Worku Wondoson (project manager) · **P2** Tensaye Daniel · **P3** Wubet Tamrat · **P4** Tesnim Abdi · **P5** Yamsin Mustefa.

---

## 1. Purpose

This plan turns the requirements and design into work: which phase the project is in, the schedule, every task with its owner, supporting person, predecessors, due date and completion criteria, how the team reviews, tests and integrates, what could go wrong, and what to cut if time runs short.

**Size target (v1.2):** 57 Java classes, about **2,000–2,400 lines of code** (about 2,800–3,200 with Javadoc, comments and blank lines), tests not counted. That is about 400–500 lines per member.

## 2. Development Lifecycle

| Phase | Purpose | Status | Output |
|---|---|---|---|
| 1. Planning | Confirm scope, task owners, dependencies and dates | **Reset on 12 Dec**; final instructor details to confirm | This plan |
| 2. Requirements | What the system must do | **Complete (v1.3; scope unchanged)** | Document 01 (SRS) |
| 3. Design | Layers, components, data, algorithms, AI | **Complete (v1.3; design unchanged)** | Documents 02 and 03 |
| 4. Implementation | Complete remaining production code | **13–28 Dec 2026** | Source code and local tests |
| 5. Testing | Verify requirements and acceptance scenarios | Runs alongside implementation; final acceptance pass 26–28 Dec | Test results and fixes |
| 6. Progress demonstration | Report only the work completed by the demonstration date | **17 Dec 2026 afternoon** | Progress update; no new feature is promised for this demo |
| 7. Final delivery | Package, document and submit the completed project | **31 Dec 2026**; code-complete target 28 Dec | Release, manual, test results and presentation material |
| 8. Contingency | Resolve only release-blocking issues | **29–30 Dec 2026** | Final handoff readiness |

## 3. Planning Checklist (open items)

| Item | Status | Owner | Due |
|---|---|---|---|
| Confirm final submission format and time with the instructor | **Confirm** | P1 | 13 Dec |
| Confirm the already-approved v1.2 product scope remains unchanged | **Confirm** | P1 | 13 Dec |
| Confirm command-line app is acceptable | **Confirm** | P1 | 13 Dec |
| Confirm AI keys are available to members who need them; never commit keys | **Confirm** | P2 | 14 Dec |
| Create the GitHub repository and invite all members | **Done before reset** | P1 | — |
| Install Java 17+, Maven and an editor; confirm `mvn -v` works | **Done; `mvn test` verified 12 Dec** | everyone | — |
| Agree on local time for any scheduled Telegram announcements | **Open; manifest leaves send time unset** | P1 | 13 Dec |

**Planning baseline:** implementation starts **Sunday 13 December 2026**. The Dec 17 afternoon demonstration shows completed progress only. Target code completion is **Monday 28 December**; retain **29–30 December** as contingency and complete/submit by **Thursday 31 December 2026**.

## 4. Schedule Overview

| Phase / milestone | Dates | Theme and exit condition |
|---|---|---|
| Planning and kickoff | Sun 13 Dec | Confirm availability, instructor submission details, task ownership and dependency handoffs |
| Progress demonstration | Thu 17 Dec, afternoon | Show only work already completed; explicitly distinguish completed foundation from unfinished application features |
| M2 — Core data and services | Fri 18 – Wed 23 Dec | Seed data, repositories, configuration, authentication, locality/catalogue, search and AI components integrated in dependency order |
| M3 — Menus and feature completion | Thu 24 – Sat 26 Dec | Customer, pharmacist, administrator and AI menus integrated; target every Must workflow usable by 26 Dec |
| M4 — Verification and code complete | Sun 27 – Mon 28 Dec | Acceptance/regression run, defect fixes, README/manual/slides, release candidate; no planned feature work after 28 Dec |
| Contingency and rehearsal | Tue 29 – Wed 30 Dec | Resolve release blockers and rehearse; do not use as planned feature-development days |
| Final completion | Thu 31 Dec | Submit/complete the project |

After M3 (26 Dec), prioritize verification and Must-defect fixes over new features. M4 code completion and release candidate are due 28 Dec.

## 5. Work Breakdown

Effort is in working days for one person (estimate). "Pred." lists tasks that must be finished (or have a usable early version) first.

### 5.1 Completed foundation and remaining setup (through 16 Dec)

| ID | Task | Owner | Support | Pred. | Effort | Due | Done when |
|---|---|---|---|---|---|---|---|
| T01 | Repository, Maven project, `.gitignore`, package folders, README stub, branch rules | P1 | — | — | 0.5 | Done pre-reset | Everyone can clone and run `mvn clean test` |
| T02 | Gson and JUnit 5; packaging into `target/medfinder.jar` | P1 | — | T01 | 0.5 | Done pre-reset | `java -jar` starts a placeholder |
| T03 | Exceptions: `MedFinderException` (unchecked, four constructors) and `ValidationException`, `AuthorizationException`, `NotFoundException`, `DataStorageException` | P4 | P1 | T01 | 0.5 | Done pre-reset | All compile; each calls `super(...)` |
| T04 | Enums `Role`, `PharmacyStatus`, `Freshness`, `MatchLevel` (with labels and values); `final class Location` with `matchLevel`, `equals`, `hashCode` | P4 | P1 | T01 | 1 | Done pre-reset | `Location` immutable with value equality |
| T05a | Model skeleton: `User` (abstract), `Pharmacist`, `Administrator`, `Medicine`, `Pharmacy`, `StockRecord` with fields and constructors (including `this(...)` chaining) | P4 | P1 | T03, T04 | 1 | Done pre-reset | Others can compile against them |
| T05b | Model validation and `Pharmacy` status methods; `LocationTest`, `PharmacyTest` | P4 | P3 | T05a | 1.5 | Done pre-reset | Every disallowed transition (BR-11) throws `ValidationException` |
| T06 | Repository interfaces (5) | P1 | — | T05a | 0.5 | Done pre-reset | Match HLD 4.9 |
| T07 | `CsvFile` (read by header into `List<Map<String,String>>`, safe write, quoting; try-with-resources; `throws IOException`) and `RowMapper<T>` with `default mapAll` | P1 | — | T01 | 1.5 | Done pre-reset | Round trip with commas and quotes; columns in a different order read correctly; a malformed row is skipped with a warning |
| T08 | `FreshnessClassifier` (static) with boundary tests | P4 | P3 | T04 | 0.5 | Done pre-reset | Tests at 12 h and 48 h pass |
| T10 | `ConsoleHelper` (`implements AutoCloseable`; overloaded `readInt`/`readText`; yes/no; numbered-list choice; aligned table; catches `NumberFormatException`) | P3 | P1 | T01 | 1.5 | 14 Dec | Demonstrated with a small test menu |
| T10b | Abstract `Menu`: `final run()` with `do … while`, abstract `title()`, `showOptions()`, `handle(int)`, ordered catch blocks (HLD 9) | P3 | P1 | T10, T03 | 0.5 | 15 Dec | The T10 test menu is rewritten as a subclass and works |
| T11 | `PasswordHasher` (salted SHA-256) with a quick check | P3 | P1 | T01 | 0.5 | Done pre-reset | Hash differs per call; verify works; wrong password fails |
| T12 | Seed data: all five files (11 sub-cities, 12 pharmacies, 13 users, ≥ 40 medicines, ≥ 30 stock rows with `ageHours`) | P5 | P3 (hashes), P4 (format) | T11 | 2 | 15 Dec | Columns exactly as HLD 5.1; sub-city list confirmed |
| T13 | `FileUserRepository implements UserRepository, RowMapper<User>` (sets the pattern for all file repositories) | P1 | — | T05a, T06, T07 | 1 | Done 12 Dec | Loads seed users as `Pharmacist`/`Administrator`; saves and reloads |
| T22 | LLM service chosen; key obtained; a small Java program sends one request and prints the answer | P2 | P1 | — | 1 | Done pre-reset | Real answer received from Java |
| T23 | AI contracts: `LlmClient`, `AiOutcome` (nested `Kind`, factories), `AiServiceException` | P2 | P1 | T03 | 0.5 | 14 Dec | Reviewed by P1 |

### 5.2 Data access, services and engines (14–24 Dec)

| ID | Task | Owner | Support | Pred. | Effort | Due | Done when |
|---|---|---|---|---|---|---|---|
| T14 | `FilePharmacyRepository` and `FileStockRepository` (each also implements `RowMapper`) | P5 | P1, P4 | T13, T12 | 2 | 19 Dec | Load seed, save, reload |
| T15 | `FileMedicineRepository` and `FileLocalityRepository` | P5 | P4 | T13, T12 | 1 | 18 Dec | `findDistricts("Addis Ababa")` returns 11 sub-cities |
| T16 | `AppConfig` (settings, environment override, `public static final` constants) and example settings file | P2 | P1 | T01 | 1 | 15 Dec | Settings and environment override work |
| T17 | `TextSimilarity` (static; `int[][]` Levenshtein) with tests ("amoxcillin" example) | P1 | — | T01 | 1 | 16 Dec | All sample cases pass |
| T19 | `Session` and `AuthService` (`requirePharmacist` with `instanceof` pattern, `requireAdministrator`, `listUsers`) | P3 | P2 | T05b, T06, T11 | 1.5 | 18 Dec | Every refusal in HLD 4.2 checked |
| T20 | `PharmacyService` (register, update, resubmit, approve, reject, withdraw, list pending/verified; licence unique ignoring case and spaces) | P3 | P2 | T19, T24b | 1.5 | 22 Dec | Every transition in BR-11 works, including Verified → Pending after a licence or sub-city edit |
| T21 | `AppContext`, `Main` (`try … finally`), `SeedDataCopier` (`ageHours` → `lastConfirmedAt`) | P1 | — | T13, T16, T12 | 1 | 20 Dec | A fresh run loads files and shows Fresh, Aging and Stale records |
| T24 | `CatalogueService` (`listActive`, `findById`) | P5 | P4 | T15 | 0.5 | 20 Dec | Works with the seed data |
| T24b | `LocalityService` (`districts`, `toLocation`, `matchDistrict` using `TextSimilarity`) | P5 | P1 | T15, T16, T17 | 0.5 | 21 Dec | Unknown sub-city refused; "bole" and "Bolle" match Bole |
| T25 | `HttpLlmClient`: request, 15 s timeout, multi-catch → `AiServiceException` | P2 | P1 | T22, T23 | 1 | 19 Dec | Timeout and no-network give `AiServiceException` |
| T26 | `system-prompt.txt` and `PromptBuilder` | P2 | P1 | T23 | 0.5 | 19 Dec | Valid JSON for ten sample requests |
| T27 | `AiResponseParser` with tests (SEARCH with/without sub-city, UNSUPPORTED, fenced, invalid, six keywords) | P2 | P1 | T23 | 1 | 21 Dec | All sample cases pass |

### 5.3 Search, AI orchestration and inventory (21–24 Dec)

| ID | Task | Owner | Support | Pred. | Effort | Due | Done when |
|---|---|---|---|---|---|---|---|
| T28 | `InventoryService` (add, edit, remove, reconfirm selected/all) | P3 | P2 | T20, T08 | 1.5 | 24 Dec | Every refusal in HLD 4.5 checked |
| T29 | `SearchService` (HLD 7.3, one `Comparator`) and `SearchResult` | P1 | P3 | T14, T15, T17, T08 | 2 | 23 Dec | Correct order: in stock first, same sub-city first, score, price, name; unverified excluded |
| T30 | `AiAssistantService` with `AiAssistantServiceTest` using `FakeLlmClient` | P2 | P1 | T25, T26, T27 | 1 | 23 Dec | Every row of HLD 8.4 gives the right outcome |

### 5.4 Console layer (23–26 Dec)

| ID | Task | Owner | Support | Pred. | Effort | Due | Done when |
|---|---|---|---|---|---|---|---|
| T32 | `StartMenu` (customer entry without login, login with `switch` on role, pharmacist registration, exit) | P5 | P3 | T10b, T19, T21, T35 (empty menu) | 1 | 24 Dec | AT-16, AT-18 and the login flows work |
| T33 | `AdministratorMenu` (pending list, review with licence, approve, reject with reason, withdraw from the Verified list, list users) | P5 | P3 | T10b, T20, T19 | 1.5 | 25 Dec | AT-01 to AT-04 admin parts, AT-19, AT-20 work |
| T34 | `PharmacistMenu` (status and reason, register/edit pharmacy with sub-city list, resubmit, stock list/add/edit/remove, reconfirm selected or all, catalogue) | P4 | P3 | T10b, T20, T24b, T28 | 2.5 | 26 Dec | AT-01 to AT-06, AT-21, AT-22 work |
| T35 | `CustomerMenu` (search by name, results table with match level, catalogue, set/clear sub-city). Merge an empty menu by 22 Dec so `StartMenu` can open it | P2 | P3 | T10b, T24, T24b, T29 | 1.5 | 25 Dec | AT-07 to AT-10 work |
| T36 | `AiModeMenu` (flow F5: configured check, keywords, sub-city resolution, per-keyword results, unsupported, fallback) | P2 | P3 | T29, T30, T24b, T35 | 1.5 | 26 Dec | AT-11 to AT-15 work |

### 5.5 Integration, verification and delivery (25–31 Dec)

| ID | Task | Owner | Support | Pred. | Effort | Due | Done when |
|---|---|---|---|---|---|---|---|
| T37 | `test-cases.md`: every AT scenario as numbered steps with expected result | P5 | P1 | T12 | 1 | 25 Dec | Reviewed by P1 |
| T38 | First end-to-end run on a clean checkout; defect list | P1 | all | Menus and core services | 1 | 26 Dec | Defects logged with owner |
| T39 | Execute all scenarios on available team computers; record results | P5, P4 | P1 | T37, T38 | 2 | 27 Dec | Results table filled |
| T40 | Fix Must defects (each owner in their own files); finish code freeze | all | — | T38, T39 | 3 | 28 Dec | No open Must defect |
| T41 | Check the result order with the sample data; adjust constants if needed | P1 | P5 | T38 | 0.5 | 27 Dec | Orders look sensible in AT-07 to AT-11 |
| T42 | AI hardening: prompt adjustments from real answers; 20 test requests (searches with and without sub-city, misspelt sub-city, dose question, nonsense) | P2 | P3 | T36 | 1 | 27 Dec | No AI text displayed; failures fall back correctly |
| T43 | README complete (build, run, settings, demo accounts, reset data) | P1 | — | T21 | 0.5 | 27 Dec | A new person can run the program from the README alone |
| T44 | User manual `user-manual.md` (per role) | P5 draft, P3 polish | — | Menus | 1.5 | 27 Dec | Covers every menu |
| T45 | Final presentation slides and demonstration script, including chapter coverage (HLD 15.2) | P3 | P1 | M3 | 2 | 28 Dec | Approved by P1 |
| T46 | Release candidate; reset `data`; tag v1.0 | P1 | P5 | T40 | 0.5 | 28 Dec | Clean clone runs the demo with correct freshness labels |
| T47 | Rehearsal (twice, timed); every member explains their own classes and their chapter concepts | P1, P3 | all | T45, T46 | 0.5 | 29–30 Dec | Fits the allowed time |
| T48 | Final submission/package completion | P1 | — | T46, T47 | 0.5 | 31 Dec | Confirmed by the instructor |

## 6. Date-based team plan

| Window | P1 — Worku | P2 — Tensaye | P3 — Wubet | P4 — Tesnim | P5 — Yamsin |
|---|---|---|---|---|---|
| 13–17 Dec | T17; plan integrations | T23, T16 | T10, T10b | Review and support handoffs | T12; begin T15 |
| 18–21 Dec | T21; support repositories | T29 preparation | T19; start T20 | Support T14/T15 | T14, T15, T24, T24b |
| 22–26 Dec | T29, integration T38 prep | T25–T27, T30, T35, T36 | T20, T28 | T34; support T39 preparation | T32, T33, T37 |
| 27–28 Dec | T38, T41, T43, T40, T46 | T42, fixes | T44 polish, T45 | T39, T40 | T39, T44, T46 support |
| 29–31 Dec | T47, T48 | Support/rehearsal | T47 | Release-blocking fixes only | Final data/package support |

Completed before this reset: T01–T08, T11, T22 and T13. The Dec 17 progress demonstration reports only this completed work; it is not a feature-completion milestone. All owners continue review and merge work throughout.

## 7. Working Practices

### 7.1 Daily and Weekly Rhythm

- **Daily check-in** (10 minutes): what I finished, what I do next, what blocks me. A blocker lasting more than one working day is escalated to P1.
- **Pair sessions:** P4 with P3 and P5 with P3 twice a week (45 minutes).
- **Daily review (13–28 Dec):** P1 checks blockers and dependency handoffs. A task slipping more than one day is split, paired or escalated immediately; do not move code-complete past 28 Dec without a team decision.

### 7.2 Code Review

| Author | Reviewer |
|---|---|
| P1 | P2 |
| P2 | P1 |
| P3 | P2 |
| P4 | P3 |
| P5 | P3 |

A reviewer checks: the task's "Done when"; the dependency rules of document 03, Section 4; naming and comment conventions; no empty catch blocks; no secrets; `mvn clean test` passes. Reviews are answered within one working day. P1 merges.

### 7.3 Definition of Done (every task)

1. Code follows the conventions of document 03.
2. Public classes and methods have Javadoc comments.
3. Unit tests exist for the classes listed in NFR-06 and pass.
4. A teammate has reviewed it and the pull request is merged to `main`.
5. The owner has run the program once and used the new feature.

### 7.4 Early Handoffs Between Members

| What | From | To | When |
|---|---|---|---|
| Repository interfaces, model skeleton, CSV core and `FileUserRepository` pattern | P1, P4 | everyone | Done before reset; T13 merged 12 Dec |
| `Location`, `MatchLevel`, `FreshnessClassifier`, `PasswordHasher` | P3, P4 | P1, P5 and service/menu owners | Done before reset |
| AI contracts (`LlmClient`, `AiOutcome`) | P2 | P1, P3, P5 | 14 Dec |
| `ConsoleHelper` | P3 | all menu authors | 14 Dec |
| Abstract `Menu` | P3 | all menu authors | 15 Dec |
| Seed data | P5 | P1, P3, P4, all feature owners | 15 Dec |
| `AppConfig` | P2 | P1, P3, P5 | 15 Dec |
| `TextSimilarity` | P1 | P5 (`LocalityService`) | 16 Dec |
| `FileMedicineRepository`, `FileLocalityRepository` | P5 | service and menu owners | 18 Dec |
| `FilePharmacyRepository`, `FileStockRepository` | P5 | P1 and P3 | 19 Dec |
| `AuthService` and `AppContext` | P3, P1 | P5, all menu authors | 18–20 Dec |
| Catalogue and locality services | P5 | P2, P3, P4 | 20–21 Dec |
| `SearchService` | P1 | P2, P3 | 23 Dec |
| All menus and AI orchestration | P2, P3, P4, P5 | P1 integration | 24–26 Dec |

## 8. Testing Strategy

| Level | What | Who | When |
|---|---|---|---|
| Unit | `TextSimilarity`, `FreshnessClassifier`, `Location`, `Pharmacy`, `AiResponseParser`, `AiAssistantService` | Each author | With the code |
| Integration | Services with file repositories and real seed data | P1 | 26 Dec |
| System / acceptance | Scenarios AT-01 to AT-22 following `test-cases.md` | P5, P4, with P1 | 27 Dec |
| AI behaviour | 20 prepared requests; fallback with the network disconnected | P2, P3 | 27 Dec |
| Regression | Re-run all scenarios after the last fix | P5 | 28 Dec |

Defects are recorded as GitHub issues with: scenario ID, steps, expected and actual result, owner.

## 9. Integration Plan

1. Members continue to work against the agreed interfaces; every merge must keep `main` buildable.
2. **17 Dec:** progress demonstration covers completed work only; it is not evidence that planned features are implemented.
3. **20–23 Dec:** finish data repositories, services and search in dependency order; P1 begins integration as soon as each interface is available.
4. **24–26 Dec (M3):** merge menus and reach feature completion; first end-to-end run is scheduled for 26 Dec.
5. **27–28 Dec (M4):** acceptance/regression checks, Must-defect fixes and release candidate; no new features after M3.

## 10. Risks and Responses

| Risk | Likelihood | Effect | Response |
|---|---|---|---|
| Instructor does not accept the agreed v1.2 scope | Medium | Rework | P1 confirms submission expectations and scope on 13 Dec; do not add scope without instructor/team approval |
| LLM service unavailable or key not obtained | Medium | AI mode cannot be demonstrated | T22 proof of concept is complete; confirm each required local key by 14 Dec; keep `FakeLlmClient` tests and prepare the offline fallback during T42 (27 Dec) |
| LLM answers in an unexpected shape | High | Parsing failures | Strict validation and fallback; prompt tuning in T42 |
| LLM returns a sub-city spelling not in the list | Medium | Wrong ordering | `matchDistrict` tolerance; otherwise the customer picks from the list (AT-12) |
| A dependency task slips inside the compressed window | High | Blocks downstream owners | Deliver a compile-ready skeleton first, pair the owner with the listed supporter, and escalate to P1 the same day |
| Members with less Java experience are blocked | Medium | Delays | Pair sessions; small tasks; reviews within one day |
| Merge conflicts | Medium | Lost time | Small pull requests; one owner per class; update `main` daily |
| Seed data ages | Low | Labels wrong | Ages converted on first run; reset by deleting `data` |
| Member cannot explain the OOP concepts in their code | Medium | Lower marks | Use HLD 15.2; T47 rehearsals on 29–30 Dec focus on production code, not unit-test details |
| Secret key committed by mistake | Low | Key misuse | `.gitignore`; review rule; revoke and replace |
| Absence of a member | Low | Gap | Backup owners in document 05 |

## 11. Cut Order if Time Runs Short

Cut in this order, stopping as soon as the schedule is safe:

1. FR-ACC-09 (list users) — but keep the `List<User>` polymorphism example somewhere else if cut.
2. FR-SRC-07 (result limit) and FR-AI-14 (keyword limit).
3. FR-DAT-03 (skipping malformed lines) and FR-DAT-04 (safe write; write directly instead).

**Must requirements are not cut.** The AI search and the fallback are never cut. If a Must is at risk, P1 reduces its scope (for example, fewer sample medicines) rather than skipping it.

## 12. Delivery Checklist

| Item | Owner |
|---|---|
| Source code tagged v1.0 on `main`, builds from a clean clone by 28 Dec | P1 |
| `docs/` folder with documents 01 to 05, user manual and test results | P1, P5 |
| README with build, run, settings and demonstration accounts | P1 |
| Presentation slides and demonstration script | P3 |
| Sample data reset; demonstration accounts working | P5 |
| AI mode tested on the presentation computer; plan B (disconnect the network and show the fallback) | P2 |
| Final presentation rehearsed twice on 29–30 Dec | P1, P3 |
| Demonstration computer prepared: Java, settings file and key, `data` folder reset | P1 |

### Suggested Demonstration Order (about 10 minutes)

1. The problem in one slide (patients visiting pharmacies in vain).
2. Architecture in one slide (layers and where the AI sits).
3. Live: log in as pharmacist, register a pharmacy by choosing a sub-city (Pending); log in as administrator, view the licence, approve; pharmacist adds stock.
4. Live: a customer, without logging in, searches with a spelling mistake; sets sub-city Bole; results show "Same sub-city" first; freshness labels explained.
5. Live: AI mode — "I need amoxicillin and paracetamol, I live in Bole": keywords and sub-city shown, results per medicine with Bole first. Then a dose question showing the fixed "AI mode only finds medicines" message.
6. Live: disconnect the network; the AI request falls back to normal search.
7. OOP and chapter highlights (HLD 15.2): explain only production-code concepts that are implemented and ready to show. Unit tests are internal verification aids and are not part of the instructor-facing presentation. Show "add a region" as a data-only change only if that flow is implemented.
