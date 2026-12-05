<!--
Sync Impact Report
- Version change: 1.0.0 → 1.1.0 (MINOR: new/expanded guidance)
- Amendment (story TS-4b7bd8-65e5): (1) allow View Binding (new Principle 6; removed from
  "What We Intentionally Avoid"); (2) allow a fixed built-in category list (feature-creep
  clause narrowed).
- Trade-off: View Binding adds no dependency/size; the fixed category list keeps scope small
  (no user-defined categories). The original "avoid" entries no longer apply because the
  approved target state requires both features.
- Principles 1-5 unchanged. Follow-up: none. Ships in the same PR as the features (plan Complexity Tracking).
-->
# Grocery List Android App Constitution

## Project Mission & Core Identity

This is a single-purpose Android grocery list application that prioritizes simplicity,
offline-first functionality, and maintainability. It serves individual users who need a fast,
reliable way to track grocery items and costs without cloud dependencies or complex features.
The codebase is intentionally kept minimal to ensure any developer can understand the entire
system in under an hour.

## Core Principles

### 1. Strict MVVM Layer Separation
**Rationale**: Prevents tight coupling and ensures testability of business logic independent of
the Android framework.

**Must**:
- All database operations MUST flow through Repository → DAO.
- ViewModels MUST NOT hold references to Context, View, or Activity.
- UI components MUST only observe LiveData; they never access the database directly.

**Must Not**:
- Pass Android framework types (Context, View, Fragment) to ViewModels.
- Perform database operations directly in Activities or Adapters.
- Create circular dependencies between layers.

### 2. Offline-First Data Persistence
**Rationale**: The app must function without network connectivity; Room is the single source
of truth.

**Must**:
- All user data MUST persist in the Room database.
- Database schema changes MUST include a migration strategy and a version increment.
- Use application Context (not Activity Context) for database instances to prevent leaks.

**Must Not**:
- Add network dependencies or cloud sync without explicit architectural review.
- Store user data in SharedPreferences or files (Room only).
- Create multiple database instances or bypass the singleton pattern.

### 3. Mandatory Testing for Data Layer
**Rationale**: Data integrity is critical; bugs in persistence logic corrupt user data.

**Must**:
- Write unit tests for all Repository methods.
- Write instrumented tests for all DAO operations.
- Test database migrations before merging schema changes.

**Must Not**:
- Merge data layer changes without corresponding tests.
- Skip migration testing when incrementing the database version.
- Use the production database for testing (use an in-memory database).

### 4. Coroutine-Based Async Operations
**Rationale**: Coroutines provide structured concurrency and prevent ANR (Application Not
Responding) errors.

**Must**:
- Mark all database write operations as `suspend` functions.
- Use an appropriate coroutine scope (prefer `viewModelScope` over `GlobalScope`).
- Handle coroutine cancellation gracefully.

**Must Not**:
- Perform database operations on the main thread.
- Use callbacks or RxJava for async operations (Coroutines only).
- Ignore coroutine exceptions (add try-catch where appropriate).

### 6. View Binding for UI Classes (added in 1.1.0)
**Rationale**: Compile-time view safety supports the crash-free goal. View Binding is an Android
Gradle Plugin feature: no dependency and no APK size cost.

**Must**:
- Use View Binding in Activities, Adapters and Dialogs instead of `findViewById`.

**Must Not**:
- Add a third-party binding or DI library for this purpose.

### 5. Minimal Dependency Policy
**Rationale**: Each dependency increases APK size, build time, and maintenance burden.

**Must**:
- Justify any new dependency with clear rationale (why AndroidX/Kotlin stdlib is insufficient).
- Prefer AndroidX libraries over third-party alternatives.
- Document dependency purpose in build.gradle.kts comments.

**Must Not**:
- Add dependencies for convenience without architectural justification.
- Include multiple libraries that solve the same problem.
- Add dependencies that require significant configuration or boilerplate.

## Architectural Boundaries & Trade-offs

### What We Optimize For
- **Simplicity over abstraction**: Manual dependency injection via factories, not Hilt/Dagger.
- **Offline reliability**: Zero network dependencies, Room as single source of truth.
- **Fast comprehension**: Any developer should understand the full architecture in <1 hour.
- **Minimal APK size**: Only essential dependencies (Room, Coroutines, Glide, Material).

### What We Intentionally Avoid
- **Cloud sync or backend**: Keeps app simple and privacy-focused.
- **Complex DI frameworks**: Manual factories are sufficient for this scale.
- **Feature creep**: Resist adding sharing, reminders or free-form tagging unless the core use
  case demands it. A fixed, built-in category list (no user-defined categories) is allowed
  (amendment 1.1.0).

### Current Technical Debt (Acknowledged)
- `GlobalScope` usage (migrate to `viewModelScope` when refactoring).
- No input validation in dialog (acceptable for MVP, add when UX issues arise).
- findViewById instead of View Binding (to be resolved by the View Binding migration, amendment 1.1.0).

## Governance

### Before Planning Any Feature
1. Read this constitution and verify the plan doesn't violate any "Must Not" rules.
2. If adding dependencies, document justification in the PR description.
3. If changing the database schema, include a migration strategy and increment the version.

### When Reviewing Code
- Block PRs that violate layer separation (e.g., Context in ViewModel).
- Block data layer changes without tests.
- Block new dependencies without clear justification.
- Flag but don't block UI layer changes without tests.

### Amending This Constitution
- Amendments require explicit discussion of trade-offs.
- Document why the original principle no longer applies.
- Update AGENTS.md if an amendment changes the development workflow.
- Principles can only be relaxed if project scope fundamentally changes (e.g., adding a backend).
- Versioning: MAJOR for removals/redefinitions, MINOR for new or expanded guidance,
  PATCH for clarifications.

### Emergency Exceptions
If a principle must be violated for a critical bug fix or security patch:
1. Document the violation in code comments with `// CONSTITUTION EXCEPTION: <reason>`.
2. Create a follow-up issue to resolve the violation.
3. Add the exception to the "Current Technical Debt" section above.

**Version**: 1.1.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-05
