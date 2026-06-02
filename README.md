# Splurge Finance

## About the App

---

**For a full demo, please watch this video:** https://youtu.be/lBWyrnXiogM?si=WAD5m-eZ8YGhB2oB

**Splurge Finance** is a budget tracking app for Android phones and devices. The app follows a KISS (Keep It Simple, Stupid!) philosophy,
making it easy for users to understand. The app is designed to save both the user's money **and** their time. Splurge Finance provides
the following features:
 - Custom expense category creation.
 - Expense creation and storage.
 - Creation of budgets with goals.
 - Monthly summaries and useful metrics, allowing users to understand their financial habits.
 - Storing of receipts, allowing users to validate expenses.
 - A beautiful and minimalist UI, ensuring that users of all technical ability can use the app.

## Technical Breakdown

---

### File Tree
Below is the general structure of the repository, not that not all files are listed here.
```
com.group3.splurge/
│
├── SplurgeApplication.kt        — Hilt entry point. First thing the app runs. Activates dependency injection.
├── MainActivity.kt               — Single Activity. Hosts the NavHost and bottom nav bar. No screen UI lives here.
│
├── data/                          — All data storage and retrieval. No UI code touches this.
│   │
│   ├── local/                     — On-device storage (Room/SQLite).
│   │   ├── entity/                — Table definitions. One file = one database table.
│   │   │   ├── User.kt            — Users table (id, username, email, passwordHash)
│   │   │   ├── Category.kt        — Categories table (id, name, icon, colour, userId)
│   │   │   ├── Expense.kt         — Expenses table (id, amount, date, description, categoryId, photoPath, recurrence, userId)
│   │   │   ├── Budget.kt          — Budgets table (id, categoryId, maxGoal, month, year, userId)
│   │   │   └── ...                — Add new entity here if a feature needs a new table
│   │   │
│   │   ├── dao/                   — Database queries. One DAO per entity. Room generates the implementation.
│   │   │   ├── ExpenseDao.kt      — insert, getByDateRange, getTotalByCategory, delete
│   │   │   └── ...                — One per entity, same pattern
│   │   │
│   │   ├── converters/            — Type converters for Room (e.g. OffsetDateTime <-> Long)
│   │   │   └── DateConverters.kt  — Converts dates to timestamps for SQLite storage
│   │   │   └── ...
│   │   │
│   │   └── database/              — The database class that registers all entities and DAOs.
│   │       └── SplurgeDatabase.kt — One file. Lists all entities, exposes all DAOs. Add new ones here when created.
│   │
│   ├── remote/                    — Cloud data (Supabase Postgres / PostgREST when synced).
│   │   ├── supabase/              — Remote API wrappers (future sync layer)
│   │   └── model/                 — Remote DTOs if they differ from Room entities
│   │
│   └── repository/                — Single source of truth per data type. ViewModels only talk to these.
│       ├── AuthRepository.kt      — Supabase Auth (email, Google ID token) + local User row in Room.
│       ├── ExpenseRepository.kt   — Expense CRUD, date filtering, category totals.
│       └── ...                    — One per data domain, same pattern
│
├── di/                            — Hilt dependency injection recipes.
│   ├── DatabaseModule.kt          — Room database and DAO providers.
│   └── SupabaseModule.kt          — Supabase client (URL + anon key from local.properties).
│
├── ui/                            — Everything the user sees. No data access here.
│   │
│   ├── theme/                     — Visual identity. Colours, fonts, Material 3 mapping.
│   │   ├── Color.kt               — Every colour value in the app. Never hardcode hex in a screen.
│   │   ├── Theme.kt               — SplurgeTheme composable. Maps colours to Material 3 roles.
│   │   └── Type.kt                — Font family and typography scale (sizes, weights).
│   │
│   ├── components/                — Reusable UI pieces shared across 2+ screens.
│   │   ├── SplurgeTextField.kt    — Styled text input used on auth, add expense, add budget, etc.
│   │   ├── BottomNavBar.kt        — 4-tab navigation bar (Home, Expenses, Budgets, Medals).
│   │   └── ...                    — Add here if a UI piece is used on more than one screen
│   │
│   └── screens/                   — Full-page screens, grouped by feature. One folder per feature.
│       ├── auth/
│       │   ├── LoginScreen.kt     — Email + password form, sign in button
│       │   └── SignupScreen.kt    — Registration form
│       ├── home/
│       │   └── HomeScreen.kt      — Dashboard: budget summary, weekly chart, recent expenses
│       ├── expense/
│       │   ├── ExpenseOverviewScreen.kt  — Expense list, donut chart, category breakdown
│       │   ├── AddExpenseScreen.kt       — Expense creation form
│       │   └── ...
│       ├── budget/
│       │   ├── BudgetListScreen.kt       — All budgets with progress bars
│       │   └── ...
│       ├── achievement/
│       │   └── AchievementScreen.kt      — Streak, XP, badge grid
│       └── splash/
│           └── SplashScreen.kt           — Logo, session check, routes to login or home
│
├── viewmodel/                    — Business Logic layer. Holds screen state, validates input, calls repositories.
│   ├── AuthViewModel.kt          — Login/register logic, session management
│   ├── ExpenseViewModel.kt       — Expense CRUD, filtering, totals
│   └── ...                       — One per feature area
│
├── navigation/                    — App route map.
│   ├── Screen.kt                  — Sealed class defining every route string (e.g. "login", "home", "add_expense")
│   └── NavGraph.kt                — Maps each route to its screen composable. The full app map in one file.
│
└── util/                          — Helper functions used across multiple features.
    ├── DateUtils.kt               — Date range calculations (thisWeek, thisMonth, etc.)
    ├── CurrencyFormatter.kt       — Formats Double to "R 1,450.00"
    └── ...


TEST FILES
──────────

app/src/test/java/com/group3/splurge/           — UNIT TESTS (no emulator needed, fast)
├── viewmodel/
│   └── AuthViewModelTest.kt                     — Example: test login validation
├── repository/
│   └── ExpenseRepositoryTest.kt                 — Example: test with mocked DAO
└── util/
    └── PasswordValidatorTest.kt                 — Example: test edge cases

app/src/androidTest/java/com/group3/splurge/    — INSTRUMENTED TESTS (runs on emulator, slower)
└── dao/
    └── ExpenseDaoTest.kt                        — Example: test queries against real in-memory database
```

---

### Repository Rules

1. **Always pull from `main` before starting new work.** This prevents merge conflicts.
2. **Commit often.** Small commits are easier to review and revert. Don't sit on 500 lines of uncommitted changes.
3. **App must build before you push.** Run the app in the emulator. If it crashes, fix it before pushing.
4. 
---

### How the Architecture Works

The app uses **MVVM + Repository** — every feature flows through the same 5 layers, each with one job:

| Layer | Folder | What it does | Only talks to |
|-------|--------|-------------|---------------|
| **Screen** | `ui/screens/` | Shows UI, captures taps, displays state | ViewModel |
| **ViewModel** | `viewmodel/` | Holds state, validates input, runs logic | Repository |
| **Repository** | `data/repository/` | Single source of truth. Decides where data comes from | DAO |
| **DAO** | `data/local/dao/` | SQL queries. Room auto-generates the implementation | Database |
| **Entity** | `data/local/entity/` | Defines what a table row looks like | Nothing — just a definition |

Supporting layers:

| Layer | Folder | What it does |
|-------|--------|-------------|
| **Database** | `data/local/database/` | Ties all entities and DAOs together. One file for the whole app. |
| **DI** | `di/` | Hilt recipes — tells Hilt how to build and provide the database and DAOs. |
| **Navigation** | `navigation/` | Defines all screen routes (`Screen.kt`) and maps them to composables (`NavGraph.kt`). |
| **Theme** | `ui/theme/` | Colours, fonts, Material 3 mapping. Every screen uses this, never hardcode values. |
| **Components** | `ui/components/` | Reusable UI blocks shared across multiple screens. |
| **Utilities** | `util/` | Pure helper functions (date math, formatting, validation). |

**Key rule:** Each layer only talks to the one directly below it. Screens never touch DAOs. ViewModels never touch the database.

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
Repository          — calls dao.insertSomething()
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
       ↓
ExpenseDao               → INSERT INTO expenses VALUES (...)
       ↓
SplurgeDatabase          → row written to SQLite
       ↓
ExpenseViewModel         → updates StateFlow → clears form
       ↓
AddExpenseScreen          → recomposes → shows success, form resets
```

## References
Ankiersztajn, M. (2023) “Kotlin mapOf operator,” Medium, 5 December. Available at: https://medium.com/@michalankiersztajn/kotlin-mapof-operator-1339328daef9 (Accessed: April 29, 2026).

Eum, J. (2024) Designing effective compose uis for enhancing previews, Medium. Available at: https://proandroiddev.com/designing-effective-uis-for-enhancing-compose-previews-daa8565e109f (Accessed: April 29, 2026).

Wafula, A. (2023) “Getting started with bottom sheets in android using kotlin part 1(Beginner friendly),” Medium, 26 April. Available at: https://arnoldwafula.medium.com/getting-started-with-bottom-sheets-in-android-using-kotlin-part-1-beginner-friendly-a4ae903c01d6 (Accessed: April 29, 2026).

Android Developers (2024) *Room Persistence Library*. Available at: https://developer.android.com/training/data-storage/room (Accessed: 29 April 2026).

Jetpack Compose Documentation (2024) *Compose UI Toolkit*. Available at: https://developer.android.com/jetpack/compose (Accessed: 29 April 2026).

Investopedia (2023) *Budgeting Basics and Financial Planning*. Available at: https://www.investopedia.com/budgeting-and-savings-4427755 (Accessed: 29 April 2026).

Android (n.d.). Jetpack Compose UI App Development Toolkit. [online] Android Developers. Available at: https://developer.android.com/compose.Android.

Developers. (n.d.). Referencing complex data using Room. [online] Available at: https://developer.android.com/training/data-storage/room/referencing-data [Accessed 22 Apr. 2026].

Banes, C. (2017). Room + Time. [online] Medium. Available at: https://medium.com/androiddevelopers/room-time-2b4cf9672b98 [Accessed 22 Apr. 2026].

GitHub. (n.d.). automated-build-android-app-with-github-action - GitHub Marketplace. [online] Available at: https://github.com/marketplace/actions/automated-build-android-app-with-github-action [Accessed 29 Apr. 2026].

Google (2023). Material Design. [online] Material Design. Available at: https://m3.material.io/ [Accessed 26 Apr. 2026].