# Splurge Finance

## About the App

---

**For a full demo, please watch this video:** <!-- TODO: Replace with POE P3 video link -->

**Splurge Finance** is a budget tracking app for Android phones and devices. The app follows a KISS (Keep It Simple, Stupid!) philosophy,
making it easy for users to understand. The app is designed to save both the user's money **and** their time. Splurge Finance provides
the following features:
 - Custom expense category creation.
 - Expense creation and storage.
 - Creation of budgets with goals.
 - Monthly summaries and useful metrics, allowing users to understand their financial habits.
 - Storing of receipts (photos), allowing users to validate expenses.
 - A gamification system with achievements and activity tracking.
 - Cloud sync via Supabase — data is accessible across sessions and survives reinstalls.
 - Full offline support — Room is the source of truth; changes sync when connectivity returns.
 - A beautiful and minimalist UI, ensuring that users of all technical ability can use the app.

## Technical Breakdown

---

### File Tree
Below is the general structure of the repository. Not all files are listed here.
```
com.group3.splurge/
│
├── SplurgeApplication.kt        — Hilt entry point. Restores user session on startup for offline access.
├── MainActivity.kt               — Single Activity. Hosts NavHost, bottom nav, foreground sync, connectivity trigger.
│
├── data/                          — All data storage, retrieval, and sync. No UI code touches this.
│   │
│   ├── local/                     — On-device storage (Room/SQLite). Source of truth for offline use.
│   │   ├── entities/              — Table definitions. One file = one database table.
│   │   │   ├── User.kt            — Users table (userId, email, displayName)
│   │   │   ├── Category.kt        — Categories table (categoryId, userId, name, icon, color)
│   │   │   ├── Expense.kt         — Expenses table (expenseId, categoryId, value, date, description, photoUrl, recurrence)
│   │   │   ├── Budget.kt          — Budgets table (budgetId, categoryId, minValue, maxValue, year, month)
│   │   │   ├── UserAchievement.kt — Achievement progress (achievementId, userId, achievementKey, progress, timeAchieved)
│   │   │   └── UserActivity.kt    — Daily activity tracking (id, userId, activityDate)
│   │   │
│   │   ├── dao/                   — Database queries. One DAO per entity. Room generates the implementation.
│   │   │   ├── ExpenseDao.kt      — CRUD + user-scoped queries via INNER JOIN on categories
│   │   │   ├── CategoryDao.kt     — User-scoped categories, count, latest owner fallback
│   │   │   ├── BudgetDao.kt       — User-scoped budgets via category JOIN
│   │   │   ├── UserDao.kt         — User insert/update (no CASCADE), email lookup
│   │   │   ├── UserAchievementDao.kt — Achievement upsert and user queries
│   │   │   └── UserActivityDao.kt — Activity upsert and user queries
│   │   │
│   │   ├── converters/            — Type converters for Room (e.g. OffsetDateTime <-> Long)
│   │   │   └── DateConverters.kt  — Converts dates to timestamps for SQLite storage
│   │   │
│   │   └── database/              — The database class that registers all entities and DAOs.
│   │       └── SplurgeDatabase.kt — Lists all entities, exposes all DAOs (version 9).
│   │
│   ├── remote/                    — Cloud data layer (Supabase PostgREST + Storage).
│   │   ├── ReceiptPhotoUploader.kt — Uploads local receipt images to Supabase Storage bucket.
│   │   ├── PhotoSync.kt           — Helpers: local path vs https URL, Coil display model.
│   │   └── model/                 — Remote DTOs (RemoteCategory, RemoteExpense, RemoteBudget, etc.)
│   │
│   ├── repository/                — Single source of truth per data type. ViewModels only talk to these.
│   │   ├── AuthRepository.kt      — Supabase Auth (email + Google), session restore, shared user ID state.
│   │   ├── DataSyncRepository.kt  — Pull/push sync engine: merge remote ↔ local, conflict resolution, photo upload.
│   │   ├── ExpenseRepository.kt   — Expense CRUD + sync notification.
│   │   ├── CategoryRepository.kt  — Category CRUD + sync notification.
│   │   ├── BudgetRepository.kt    — Budget CRUD + sync notification.
│   │   ├── AchievementService.kt  — Achievement unlock logic (expense count, streaks, photos, etc.)
│   │   ├── UserAchievementRepository.kt — Achievement DAO wrapper.
│   │   ├── UserActivityRepository.kt   — Activity DAO wrapper.
│   │   └── UserDataScope.kt       — Table name constants for Supabase queries.
│   │
│   └── sync/                      — Connectivity and sync utilities.
│       ├── ConnectivitySyncTrigger.kt — Triggers sync when network returns (no restart needed).
│       ├── NetworkMonitor.kt          — Checks online status via ConnectivityManager.
│       ├── SyncPreferences.kt         — SharedPreferences: last user ID, email, pending upload flags.
│       └── AchievementUnlockNotifier.kt — SharedFlow for achievement toast events.
│
├── di/                            — Hilt dependency injection modules.
│   ├── DatabaseModule.kt          — Room database and DAO providers.
│   ├── SupabaseModule.kt          — Supabase client (URL + anon key from local.properties).
│   ├── CoroutineModule.kt         — Application-scoped CoroutineScope.
│   └── DatabaseSeed.kt            — Seed data (currently disabled; re-enable for demo/test accounts).
│
├── ui/                            — Everything the user sees. No data access here.
│   │
│   ├── theme/                     — Visual identity. Colours, fonts, Material 3 mapping.
│   │   ├── Color.kt               — Every colour value in the app.
│   │   ├── Theme.kt               — SplurgeTheme composable with dark/light support.
│   │   └── Type.kt                — Font family and typography scale.
│   │
│   ├── components/                — Reusable UI pieces shared across 2+ screens.
│   │   ├── common/                — Bottom nav, loading spinner, achievement toast host, top bars.
│   │   ├── expense/               — Expense row, date-grouped list.
│   │   ├── budget/                — Budget card, total budget card.
│   │   ├── charts/                — Spending bar chart, donut chart.
│   │   └── achievements/          — Achievement card, activity matrix.
│   │
│   ├── screens/                   — Full-page screens, grouped by feature.
│   │   ├── auth/                  — LoginScreen, SignupScreen (email + Google sign-in).
│   │   ├── home/                  — HomeScreen: dashboard, budget summary, recent expenses.
│   │   ├── expense/               — ExpenseOverview, AddExpense, EditExpense, ExpenseDetails.
│   │   ├── budget/                — BudgetIndex, BudgetCreate, BudgetEdit, BudgetDetails.
│   │   ├── category/              — AddCategoryScreen.
│   │   ├── achievements/          — AchievementsScreen (badges + activity matrix).
│   │   └── settings/              — SettingsScreen (display name, theme toggle, logout).
│   │
│   ├── models/                    — UI-only models (BudgetUiModel, AchievementUiModel, ActivityUiModel).
│   └── converters/                — Hex-to-color, icon-name-to-vector helpers.
│
├── viewmodel/                    — Business logic layer. Holds screen state, validates input, calls repositories.
│   ├── AuthViewModel.kt          — Login/register/Google logic, session management.
│   ├── HomeViewModel.kt          — Dashboard state: expenses, budgets, display name.
│   ├── ExpenseViewModel.kt       — Expense CRUD, filtering, category lists.
│   ├── BudgetViewModel.kt        — Budget CRUD, category lists, budget UI models.
│   ├── CategoryViewModel.kt      — Category creation.
│   └── AchievementsViewModel.kt  — Achievement + activity state.
│
├── navigation/                    — App route map.
│   ├── Screen.kt                  — Sealed class defining every route string.
│   └── NavGraph.kt                — Maps routes to composables. Session gate (login vs home).
│
└── util/                          — Helper functions used across multiple features.
    └── ...


TEST FILES
──────────

app/src/androidTest/java/com/group3/splurge/    — INSTRUMENTED TESTS (runs on emulator)
└── data/local/dao/
    ├── ExpenseDaoTest.kt                        — Expense queries against in-memory Room DB
    ├── CategoryDaoTest.kt                       — Category queries
    └── BudgetDaoTest.kt                         — Budget queries

```

---

### Repository Rules

1. **Always pull from `main` before starting new work.** This prevents merge conflicts.
2. **Commit often.** Small commits are easier to review and revert. Don't sit on 500 lines of uncommitted changes.
3. **App must build before you push.** Run the app in the emulator. If it crashes, fix it before pushing.

---

### How the Architecture Works

The app uses **MVVM + Repository + Offline-First Sync** — every feature flows through the same layers:

| Layer | Folder | What it does | Only talks to |
|-------|--------|-------------|---------------|
| **Screen** | `ui/screens/` | Shows UI, captures taps, displays state | ViewModel |
| **ViewModel** | `viewmodel/` | Holds state, validates input, runs logic | Repository |
| **Repository** | `data/repository/` | Single source of truth. Local CRUD + sync | DAO / DataSync |
| **DAO** | `data/local/dao/` | SQL queries. Room auto-generates the implementation | Database |
| **Entity** | `data/local/entities/` | Defines what a table row looks like | Nothing — just a definition |
| **Sync** | `data/sync/` + `DataSyncRepository` | Offline detection, connectivity triggers, Supabase push/pull | Supabase / DAO |

Supporting layers:

| Layer | Folder | What it does |
|-------|--------|-------------|
| **Database** | `data/local/database/` | Ties all entities and DAOs together. One file for the whole app. |
| **DI** | `di/` | Hilt recipes — provides database, DAOs, Supabase client, coroutine scope. |
| **Navigation** | `navigation/` | Defines all screen routes and maps them to composables. Session gate on cold start. |
| **Theme** | `ui/theme/` | Colours, fonts, Material 3 mapping (dark + light). |
| **Components** | `ui/components/` | Reusable UI blocks shared across multiple screens. |

**Key rule:** Each layer only talks to the one directly below it. Screens never touch DAOs. ViewModels never touch the database.

---

### Offline-First Sync Design

```
┌─────────────────────────────────────────────────────────────────┐
│                         ROOM (SQLite)                            │
│                   Source of truth for all UI                     │
└────────────────────────────────┬────────────────────────────────┘
                                 │
              ┌──────────────────┼──────────────────┐
              │ ONLINE           │ OFFLINE           │
              │ (Wi-Fi/data)     │ (airplane mode)   │
              ▼                  │                   ▼
┌─────────────────────────┐     │     ┌─────────────────────────┐
│  DataSyncRepository     │     │     │  App continues normally  │
│  - Pull remote → merge  │     │     │  - Reads/writes Room     │
│  - Push local → Supabase│     │     │  - Marks pending upload  │
│  - Upload receipts      │     │     │  - Sync on reconnect     │
└─────────────────────────┘     │     └─────────────────────────┘
                                │
              ConnectivitySyncTrigger — fires sync when network returns
```

- **Room is always the source of truth.** The app never blocks on network.
- **Sync triggers:** login, app foreground, connectivity restored, logout (upload pending).
- **Conflict strategy:** merge — local additions and remote additions are both kept via upsert.
- **Receipt photos:** stored locally on device; uploaded to Supabase Storage when online; Room keeps the local path for offline viewing.

---

#### Data Flow

Every user action follows this path down and back up:

```
USER TAPS SOMETHING
       ↓
Screen              — captures the tap, calls viewModel.doSomething()
       ↓
ViewModel           — validates input, calls repository.saveSomething()
       ↓
Repository          — calls dao.insertSomething() + notifies sync layer
       ↓
DAO                 — executes SQL against SQLite
       ↓
Database            — writes/reads on disk
       ↓
Result flows back up
       ↓
ViewModel           — updates StateFlow with new data
       ↓
Screen              — recomposes automatically (observes the StateFlow)
       ↓
USER SEES THE RESULT
```

**Example — user saves an expense:**

```
User fills in R450, picks "Food", taps Save
       ↓
AddExpenseScreen         → calls expenseViewModel.saveExpense(450, "Food", today)
       ↓
ExpenseViewModel         → validates: amount > 0? category selected? yes → calls repository
       ↓
ExpenseRepository        → calls expenseDao.insertExpense(expense)
                         → calls dataSync.notifyLocalDataChanged(userId)
                         → attempts dataSync.pushExpense() if online
       ↓
ExpenseDao               → INSERT INTO expenses VALUES (...)
       ↓
SplurgeDatabase          → row written to SQLite
       ↓
ExpenseViewModel         → StateFlow updates → UI recomposes
       ↓
AddExpenseScreen          → shows success, form resets
       ↓
(If offline, ConnectivitySyncTrigger uploads when network returns)
```

---

### Setup Instructions

1. Clone the repo.
2. Create `local.properties` in project root with:
   ```
   SUPABASE_URL=https://your-project.supabase.co
   SUPABASE_ANON_KEY=your-anon-key
   ```
3. Set up Supabase tables and RLS policies via the Supabase Dashboard.
4. Build & Run in Android Studio (API 26+).

---

## References
Ankiersztajn, M. (2023) "Kotlin mapOf operator," Medium, 5 December. Available at: https://medium.com/@michalankiersztajn/kotlin-mapof-operator-1339328daef9 (Accessed: April 29, 2026).

Eum, J. (2024) Designing effective compose uis for enhancing previews, Medium. Available at: https://proandroiddev.com/designing-effective-uis-for-enhancing-compose-previews-daa8565e109f (Accessed: April 29, 2026).

Wafula, A. (2023) "Getting started with bottom sheets in android using kotlin part 1(Beginner friendly)," Medium, 26 April. Available at: https://arnoldwafula.medium.com/getting-started-with-bottom-sheets-in-android-using-kotlin-part-1-beginner-friendly-a4ae903c01d6 (Accessed: April 29, 2026).

Android Developers (2024) *Room Persistence Library*. Available at: https://developer.android.com/training/data-storage/room (Accessed: 29 April 2026).

Jetpack Compose Documentation (2024) *Compose UI Toolkit*. Available at: https://developer.android.com/jetpack/compose (Accessed: 29 April 2026).

Investopedia (2023) *Budgeting Basics and Financial Planning*. Available at: https://www.investopedia.com/budgeting-and-savings-4427755 (Accessed: 29 April 2026).

Android (n.d.). Jetpack Compose UI App Development Toolkit. [online] Android Developers. Available at: https://developer.android.com/compose.

Android Developers. (n.d.). Referencing complex data using Room. [online] Available at: https://developer.android.com/training/data-storage/room/referencing-data [Accessed 22 Apr. 2026].

Banes, C. (2017). Room + Time. [online] Medium. Available at: https://medium.com/androiddevelopers/room-time-2b4cf9672b98 [Accessed 22 Apr. 2026].

GitHub. (n.d.). automated-build-android-app-with-github-action - GitHub Marketplace. [online] Available at: https://github.com/marketplace/actions/automated-build-android-app-with-github-action [Accessed 29 Apr. 2026].

Google (2023). Material Design. [online] Material Design. Available at: https://m3.material.io/ [Accessed 26 Apr. 2026].

Supabase Documentation (2024) *Supabase Auth, PostgREST, and Storage*. Available at: https://supabase.com/docs (Accessed: 3 June 2026).

Supabase (2024) *Row Level Security*. Available at: https://supabase.com/docs/guides/auth/row-level-security (Accessed: 3 June 2026).

Kotlin Documentation (2024) *Coroutines and Flow*. Available at: https://kotlinlang.org/docs/coroutines-overview.html (Accessed: 3 June 2026).
