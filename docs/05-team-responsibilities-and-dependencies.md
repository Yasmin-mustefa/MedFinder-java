# MedFinder — Team Responsibilities and Dependencies

| | |
|---|---|
| **Document** | 05 — Team Responsibilities and Dependencies |
| **Version** | 1.3 (same responsibilities; schedule reset recorded in document 04) |
| **Date** | 12 December 2026 |
| **Depends on** | 03 Architecture and Folder Structure (class owners), 04 Implementation Plan (task IDs and dates) |

---

## 1. Purpose

This document answers two questions for every member: **what am I responsible for**, and **who needs my work, and whose work do I need**. Task IDs (T01 …) and file names refer to documents 03 and 04.

## 2. Team

| Code | Name | GitHub | Role | Classes | ≈ Lines of code | Reviewed by |
|---|---|---|---|---|---|---|
| P1 | Worku Wondoson | @worku404 | Project manager; data-access core, search engine, integration; lead presenter | 14 | 460 | P2 |
| P2 | Tensaye Daniel | @Tensaye-Daniel | AI integration lead; configuration; customer and AI menus | 10 | 415 | P1 |
| P3 | Wubet Tamrat | @wubettamrat525-prog | Business services, console helper, abstract `Menu`; presentation material | 7 | 405 | P2 |
| P4 | Tesnim Abdi | @tesnimabdi16-netizen | Model, exceptions, freshness, pharmacist menu; testing | 18 (many small) | 510 | P3 |
| P5 | Yamsin Mustefa | @Amuni | Sample data, four file repositories, locality and catalogue services, start and administrator menus, test cases, user manual | 8 + data | 335 + data | P3 |
| | | | **Total** | **57** | **≈ 2,100–2,200** | |

Lines are actual code, without Javadoc, comments, blank lines or tests. Every member must be able to explain the OOP and chapter concepts in their own classes (Section 4 lists them; document 02, Section 15.2 has the full table).

## 3. Responsibility Summary

R = responsible, S = supports, V = reviews.

| Area | R | S | V | Backup |
|---|---|---|---|---|
| Repository, build, branch rules, README | P1 | — | P2 | P2 |
| Exceptions (except `AiServiceException`), enums, model classes, `Pharmacy` status rules | P4 | P1 | P3 | P1 |
| `FreshnessClassifier` | P4 | P3 | P3 | P1 |
| `TextSimilarity`, `SearchService`, `SearchResult` | P1 | P3 | P2 | P3 |
| `PasswordHasher` | P3 | P1 | P2 | P2 |
| `CsvFile`, `RowMapper`, repository interfaces, `FileUserRepository`, `SeedDataCopier` | P1 | — | P2 | P2 |
| `FilePharmacyRepository`, `FileStockRepository`, `FileMedicineRepository`, `FileLocalityRepository` | P5 | P1, P4 | P3 | P4 |
| `LocalityService`, `CatalogueService` | P5 | P4 | P3 | P4 |
| `AppConfig` | P2 | P1 | P1 | P1 |
| `AppContext`, `Main` | P1 | — | P2 | P2 |
| `Session`, `AuthService`, `PharmacyService`, `InventoryService` | P3 | P2 | P2 | P2 |
| AI package (6 classes) and `AiServiceException` | P2 | P1 | P1 | P1 |
| `ConsoleHelper`, abstract `Menu` | P3 | P1 | P2 | P1 |
| `CustomerMenu`, `AiModeMenu` | P2 | P3 | P1 | P3 |
| `StartMenu`, `AdministratorMenu` | P5 | P3 | P3 | P4 |
| `PharmacistMenu` | P4 | P3 | P3 | P3 |
| Sample data | P5 | P3, P4 | P1 | P4 |
| Test case document, manual testing | P5, P4 | P1 | P1 | P3 |
| Integration, defect list, tuning | P1 | all | — | P3 |
| User manual | P5 | P3 | P1 | P3 |
| Slides and demonstration script | P3 | P1 | P1 | P1 |
| Presentation (lead) | P1 | P3 | — | P3 |
| Instructor communication, schedule, risks, scope | P1 | — | — | P3 |

## 4. Individual Responsibilities

### 4.1 P1 — Worku Wondoson (Project Manager, Data Access Core, Search)

**Mission:** keep the structure sound, build the data-access pattern and the search engine, integrate everything, and present the result.

| Responsibility | Tasks and files |
|---|---|
| Foundation | T01, T02: repository, Maven, packaging, README stub |
| Data access core | T06, T07, T13: 5 repository interfaces, `CsvFile`, `RowMapper`, `FileUserRepository` |
| Search engine | T17, T29: `TextSimilarity`, `SearchService`, `SearchResult` |
| Wiring | T21: `AppContext`, `Main`, `SeedDataCopier` |
| Integration and release | T38, T41, T43, T46, T47, T48 |
| Management | Daily check-in, merging, schedule and risks, instructor communication (confirm submission expectations and unchanged v1.2 scope on 13 Dec), cut decisions |

**Concepts to explain:** interfaces and a class implementing two interfaces (`FileUserRepository`); generic interface with a `default` method (`RowMapper`); checked `IOException`, try-with-resources, exception translation (`CsvFile`); 2D arrays and nested loops (`TextSimilarity`); static methods; `Comparator` and immutable `SearchResult`; composition and constructor injection (`AppContext`); `try … finally` (`Main`).

**Needs from others:** model, exceptions, repository interfaces, CSV core, `FreshnessClassifier` and `PasswordHasher` are already merged; `AppConfig` (P2, 15 Dec); four file repositories (P5, 18–19 Dec); AI contracts (P2, 14 Dec, for review).

**Provides to others:** project skeleton, repository interfaces, CSV core, `FileUserRepository` pattern and model/freshness/security foundation are already available; `TextSimilarity` (16 Dec), `AppContext` (20 Dec), `SearchService` (23 Dec), followed by integration/review support.

### 4.2 P2 — Tensaye Daniel (AI Integration Lead, Customer-Facing Menus)

**Mission:** make AI mode turn a request into keywords and a sub-city reliably, fall back gracefully, and build the customer's screens.

| Responsibility | Tasks and files |
|---|---|
| Choice and proof of concept | T22: choose the LLM service, obtain keys, first working call |
| AI contracts | T23: `LlmClient`, `AiOutcome`, `AiServiceException` |
| Settings | T16: `AppConfig`, `config.properties.example` |
| AI components | T25, T26, T27, T30: `HttpLlmClient`, `PromptBuilder`, `system-prompt.txt`, `AiResponseParser`, `AiAssistantService`, with tests and `FakeLlmClient` |
| Menus | T35, T36: `CustomerMenu`, `AiModeMenu` |
| Hardening | T42: twenty prepared requests, prompt adjustments |
| Review | Reviews P1's and P3's pull requests; backup for P3's services |

**Concepts to explain:** interface and polymorphism (`LlmClient` with `HttpLlmClient` and the fake); multi-catch and exception chaining (`HttpLlmClient`); `StringBuilder` (`PromptBuilder`); immutable class with static factory methods and a nested enum (`AiOutcome`); `public static final` constants and `import static` (`AppConfig`); custom exception (`AiServiceException`); `Menu` subclasses overriding abstract methods.

**Needs from others:** exception base class is already merged; `ConsoleHelper` and `Menu` (P3, 14–15 Dec); `CatalogueService` and `LocalityService` (P5, 20–21 Dec); `SearchService` (P1, 23 Dec; signature fixed in HLD 4.7).

**Provides to others:** AI contracts (14 Dec); `AppConfig` (15 Dec) to P1, P3 and P5; an empty `CustomerMenu` (22 Dec) so `StartMenu` can compile; working `AiAssistantService` (23 Dec); full customer/AI menus (25–26 Dec). The 17 Dec progress demo reports existing work only.

### 4.3 P3 — Wubet Tamrat (Services, Console Foundation, Presentation)

**Mission:** implement the business rules that make roles, verification and stock correct, give every menu author a solid console foundation, and prepare the presentation.

| Responsibility | Tasks and files |
|---|---|
| Console foundation | T10, T10b: `ConsoleHelper`, abstract `Menu` |
| Security helper | T11: `PasswordHasher` |
| Services | T19, T20, T28: `Session`, `AuthService`, `PharmacyService`, `InventoryService` |
| Presentation | T44 (polish), T45, T47 |
| Support | Reviews P4's and P5's pull requests; pair sessions with P4 and P5 |

**Concepts to explain:** abstract class and Template Method with a `final` method (`Menu.run()`); ordered catch blocks, subclass before superclass (`Menu`); `AutoCloseable` and method overloading (`ConsoleHelper`); `Scanner` and `NumberFormatException`; `instanceof` pattern matching as a justified downcast (`AuthService.requirePharmacist`); heterogeneous `List<User>` (`listUsers`); composition (`AuthService` has a `Session`); `throw` of custom exceptions in services.

**Needs from others:** model, exceptions, repository interfaces, `FileUserRepository`, `FreshnessClassifier` and `PasswordHasher` are already merged; `LocalityService` (P5, 21 Dec).

**Provides to others:** `PasswordHasher` is already merged; `ConsoleHelper` (14 Dec) and `Menu` (15 Dec) for all menu authors; `AuthService` (18 Dec); `PharmacyService` (22 Dec); `InventoryService` (24 Dec); final slides and script (28 Dec).

### 4.4 P4 — Tesnim Abdi (Model, Exceptions, Pharmacist Menu, Testing)

**Mission:** provide the shared building blocks every other member compiles against, and the pharmacist's screens.

| Responsibility | Tasks and files |
|---|---|
| Exceptions | T03: `MedFinderException`, `ValidationException`, `AuthorizationException`, `NotFoundException`, `DataStorageException` |
| Model | T04, T05a, T05b: `Role`, `PharmacyStatus`, `Freshness`, `MatchLevel`, `Location`, `User`, `Pharmacist`, `Administrator`, `Medicine`, `Pharmacy`, `StockRecord`, with `LocationTest` and `PharmacyTest` |
| Logic | T08: `FreshnessClassifier` with tests |
| Pharmacist interface | T34: `PharmacistMenu` |
| Testing | T39 (with P5), T40 |

**Concepts to explain:** abstract class with an abstract method and subclasses calling `super(...)` (`User`); overriding `toString`, `equals`, `hashCode` with `@Override`; `final` class and `final` fields (`Location`); encapsulation and invariants (`Pharmacy` status methods, no setters); constructor overloading and `this(...)` chaining (`StockRecord`, `Medicine`); exception hierarchy with four constructors (`MedFinderException`); enums with fields; a pure static function (`FreshnessClassifier`).

**Needs from others:** project skeleton, model, exceptions, repositories, `FreshnessClassifier` and console foundation are already merged or scheduled first; repositories from P5 (18–19 Dec), `LocalityService` and `CatalogueService` (20–21 Dec), `PharmacyService` (P3, 22 Dec) and `InventoryService` (P3, 24 Dec).

**Provides to others:** exceptions, enums, model, `Location`, `MatchLevel`, `FreshnessClassifier` and status validation are already merged. Support P5's repository work (18–19 Dec), then implement `PharmacistMenu` by 26 Dec; execute acceptance scenarios with P5 on 27 Dec and fix owned defects by 28 Dec.

**Reset-window plan:** review task dependencies and pair with P3/P5 from 13 Dec; support the critical repository handoff first. Escalate a blocker on the same day.

### 4.5 P5 — Yamsin Mustefa (Data, Four Repositories, Locality and Catalogue, Two Menus, Test Cases)

**Mission:** supply the data the whole system runs on and the repositories that read it, two services and two menus, and the test scenarios that decide acceptance.

| Responsibility | Tasks and files |
|---|---|
| Sample data | T12: all five seed files |
| Repositories | T14, T15: `FilePharmacyRepository`, `FileStockRepository`, `FileMedicineRepository`, `FileLocalityRepository` (each following P1's `FileUserRepository` pattern) |
| Services | T24, T24b: `CatalogueService`, `LocalityService` |
| Menus | T32, T33: `StartMenu`, `AdministratorMenu` |
| Testing and documentation | T37, T39, T44 (draft) |

**Concepts to explain:** implementing two interfaces in one class and overriding interface methods (file repositories); reading and converting CSV values (`Integer.parseInt`, `Double.parseDouble`, `Instant.parse`); `switch` on an enum to choose the next menu, with dynamic dispatch of `run()` (`StartMenu`); string methods and similarity matching (`LocalityService.matchDistrict`); polymorphic printing of a `List<User>` (`AdministratorMenu`).

**Needs from others:** `PasswordHasher`, column layouts, `CsvFile`, the `FileUserRepository` pattern and `AuthService` dependencies are ready/scheduled; `TextSimilarity` (P1, 16 Dec); `ConsoleHelper` and `Menu` (P3, 14–15 Dec); `AuthService` (P3, 18 Dec); `PharmacyService` (P3, 22 Dec); empty `CustomerMenu` (P2, 22 Dec).

**Provides to others:** seed data (15 Dec); `FileMedicineRepository` and `FileLocalityRepository` (18 Dec); `FilePharmacyRepository` and `FileStockRepository` (19 Dec); `CatalogueService` (20 Dec); `LocalityService` (21 Dec); `StartMenu` (24 Dec); `AdministratorMenu` and test scenarios (25 Dec); scenario results (27 Dec).

**Reset-window plan:** finish all five seed files first, then copy the merged P1 repository pattern. Pair with P3 and P4 from 13 Dec; alert P1 the same day if a dependency slips.

## 5. Who Depends on Whom

Each row reads: *the person on the left needs this from the person in the third column*.

| Who needs it | What | From | Due |
|---|---|---|---|
| Everyone | Project skeleton, build, branch rules | P1 | Done pre-reset |
| P1, P2, P3, P5 | Exceptions, model, `Location`, `MatchLevel` | P4 | Done pre-reset |
| P3, P5 | Repository interfaces | P1 | Done pre-reset |
| P5 | `PasswordHasher` (seed hashes) | P3 | Done pre-reset |
| P1, P3, P4 | `FreshnessClassifier` | P4 | Done pre-reset |
| P5 | `CsvFile` and `RowMapper` | P1 | Done pre-reset |
| P1, P3, P5 | Validated model and `Pharmacy` status rules | P4 | Done pre-reset |
| P1, P3 | Seed data | P5 | 15 Dec |
| All menu authors | `ConsoleHelper` | P3 | 14 Dec |
| All menu authors | Abstract `Menu` | P3 | 15 Dec |
| P5 | `FileUserRepository` pattern | P1 | Done 12 Dec |
| P1 (review) | AI contracts | P2 | 14 Dec |
| P1, P3, P5 | `AppConfig` | P2 | 15 Dec |
| P5 (`LocalityService`) | `TextSimilarity` | P1 | 16 Dec |
| P1, P3 | Four remaining file repositories | P5; P4 supports | 18–19 Dec |
| P3, P2, P4 | `LocalityService` | P5 | 21 Dec |
| P2, P4 | `CatalogueService` | P5 | 20 Dec |
| P5 | `AuthService`, `Session` | P3 | 18 Dec |
| P1 | `AppContext`, `SeedDataCopier` | P1 | 20 Dec |
| P4, P5 | `PharmacyService` | P3 | 22 Dec |
| P5 | Empty `CustomerMenu` | P2 | 22 Dec |
| P4 | `InventoryService` | P3 | 24 Dec |
| P2 | `SearchService` | P1 | 23 Dec |
| All | Menu completion / feature milestone M3 | All owners | 26 Dec |
| P5, P4 | Acceptance runs and results | P5, P4; P1 integrates | 27 Dec |
| Everyone | Code complete and Must defects closed (M4) | All owners; P1 coordinates | 28 Dec |

### Dependency Picture

```text
COMPLETED BASELINE (verified through 12 Dec)
 P4 model/exceptions/freshness ─┬─► P1 repository interfaces, CSV core, T13 pattern
 P3 PasswordHasher ─────────────┘
 P2 T22 LLM proof of concept

13–21 DEC: FOUNDATION AND DATA
 P3 T10 (14 Dec) ─► T10b (15 Dec) ─► all menus
 P2 T23/T16 (14–15 Dec) ─┐
 P1 T17 (16 Dec) ─────────┼─► P5 T24b (21 Dec)
 P5 T12 (15 Dec) ─► T14/T15 (18–19 Dec) ─► P1 T29 (23 Dec)
 P1 T13 + T16 + T12 ─► T21 (20 Dec); P3 T19 (18 Dec) ─► P3 T20 (22 Dec)

22–26 DEC: SEARCH AND MENUS
 P1 T29 + P5 T24/T24b ─► P2 T35 empty handoff (22 Dec) ─► P5 T32 (24 Dec); full T35 due 25 Dec
 P2 T25–T27 ─► T30 (23 Dec) ─► P2 T36 (26 Dec)
 P3 T20 ─► P3 T28 (24 Dec) ─► P4 T34 (26 Dec)
 P3 T20 + T19 ─► P5 T33 (25 Dec)
 all core components ─► M3 feature target (26 Dec)

27–31 DEC: VERIFICATION AND DELIVERY
 M3 ─► T38/T39/T41/T42 ─► T40/T46 code complete (28 Dec)
 T45 ─► T47 rehearsal (29–30 Dec) ─► T48 final completion (31 Dec)
```

### Critical Path
**Critical Path**

**Completed baseline (T05a/T06/T07/T13) → T12 seed data and T14/T15 repositories → T17/T16 → T24b and T21 → T29 SearchService → T35/T36 customer and AI menus → T38/T39 integration and acceptance → T40 fixes → T46 code-complete release on 28 Dec.**

Any delay on this chain threatens the 28 Dec code-complete target. The most sensitive remaining handoffs are **seed data (15 Dec)**, **P5's repositories (18–19 Dec)**, **LocalityService (21 Dec)** and **SearchService (23 Dec)**. The final project completion/submission date remains **31 Dec**.

### Who Is Depended On Most

| Person | Why | Protection |
|---|---|---|
| P4 | Model and exceptions are needed by everyone in the first week | Skeleton first, validation later; P1 reviews the same day; P3 pairs |
| P3 | `ConsoleHelper`, `Menu` and services are needed by all menu authors | Console foundation first; P2 is the backup |
| P1 | File repository pattern and `SearchService` feed several people | P1 takes no new tasks after Week 3; P3 is the backup for search |
| P5 | Four file repositories feed `SearchService` and every service | They copy one finished pattern (`FileUserRepository`); P4 supports in Week 2 (P4's Week 2 is free); P1 reviews quickly |
| P2 | Customer and AI menus are on the critical path at the end | Empty `CustomerMenu` due 22 Dec; full customer/AI menus due 25–26 Dec; P3 is the backup |

## 6. Collaboration Rules

1. **One owner per file.** Only the owner edits a file. Others ask the owner, or open a pull request that the owner reviews.
2. **Contracts are fixed.** Names, inputs, outputs and exceptions in document 02, Section 4, and the class names in document 03 change only after the whole team agrees; P1 records the change.
3. **Early versions beat late perfect versions.** A class that compiles, with correct operation names and simple behaviour, is delivered first.
4. **Blocked for more than one working day → tell P1.**
5. **Reviews within one working day.**
6. **`main` always builds.** Nobody merges a change that breaks `mvn clean test`.
7. **Honest status.** "Not finished, here is what remains" is always acceptable at the check-in.
8. **Share knowledge.** Every member must be able to explain, at the presentation, the part they built, the chapter concepts in it (Section 4), and how it connects to its neighbours.

## 7. If Something Goes Wrong

| Situation | Action |
|---|---|
| A member is absent for more than two days | P1 reassigns open tasks to the backup owners in Section 3 |
| A task is behind by more than two days | P1 splits it, pairs someone in, or applies the cut order of document 04, Section 11 |
| The AI service cannot be used | P2 keeps all AI tests on `FakeLlmClient`; the fallback still demonstrates normal search; plan B demonstration prepared |
| The instructor does not accept the v1.2 scope | P1 restores the smallest removed item first (document 04, Section 10) and re-plans with the team |
| Two members need to change the same file | The owner makes the change; the other gives exact wording in the pull request |
| Disagreement on a design question | P1 decides after hearing both sides; the decision is written into the relevant document |
