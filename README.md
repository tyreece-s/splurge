# Splurge Finance

## Quickstart + Info

---

### File Tree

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
│   ├── remote/                    — Cloud data sources. EMPTY until Part 3 (Firebase).
│   │   ├── firebase/              — Firebase Auth and Firestore service wrappers (Part 3)
│   │   └── model/                 — Remote data shapes if they differ from local entities (Part 3)
│   │
│   └── repository/                — Single source of truth per data type. ViewModels only talk to these.
│       ├── UserRepository.kt      — Auth logic. Room only for Part 2, Room + Firebase for Part 3.
│       ├── ExpenseRepository.kt   — Expense CRUD, date filtering, category totals.
│       └── ...                    — One per data domain, same pattern
│
├── di/                            — Hilt dependency injection recipes.
│   └── DatabaseModule.kt          — Tells Hilt how to build the Room database and provide each DAO.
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

### Git Workflow

We use one protected branch (`main`) and one working branch (`feature`). All changes go through Pull Requests.

#### First Time — Clone the Repo

```bash
git clone https://github.com/EMKNDW/prog7313-g1-2026-poe-group-3.git
cd prog7313-g1-2026-poe-group-3
```

#### Starting Work — Pull Latest, Switch to Feature

```bash
# 1. Make sure you're on main
git checkout main

# 2. Pull the latest code from GitHub
git pull origin main

# 3. Switch to the feature branch
git checkout feature

# 4. Merge latest main into feature so you're up to date
git merge main
```

#### While Working — Commit Often

```bash
# Stage your changes
git add .

# Commit with a descriptive message e.g.
git commit -m "feat: add expense creation form with validation"
```

#### Done Working — Push and Create PR

```bash
# Push your commits to GitHub
git push origin feature
```

Then go to GitHub:
1. You'll see a banner saying "feature had recent pushes — Compare & pull request"
2. Click it
3. Set the target branch to `main`
4. Write a short description of what you built/changed
5. Request a review from a teammate
6. Once approved, merge the PR on GitHub

#### After PR is Merged — Start the Cycle Again

```bash
# Switch back to main
git checkout main

# Pull the merged changes
git pull origin main

# Switch back to feature
git checkout feature

# Merge main into feature to stay current
git merge main

# Continue working...
```

#### Rules

1. **Never push directly to `main`.** Everything goes through a Pull Request.
2. **Always pull from `main` before starting new work.** This prevents merge conflicts.
3. **Commit often.** Small commits are easier to review and revert. Don't sit on 500 lines of uncommitted changes.
4. **App must build before you push.** Run the app in the emulator. If it crashes, fix it before pushing.
5. **No hardcoded strings in UI.** Use string resources (`strings.xml`).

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

### Data Flow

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

---

### Where Do I Put Things?

#### Adding a new screen
1. Create folder: `ui/screens/yourfeature/`
2. Create `YourScreen.kt` inside it
3. Add route to `navigation/Screen.kt`
4. Add `composable()` block in `navigation/NavGraph.kt`

#### Adding a new database table
1. Create entity: `data/local/entity/YourEntity.kt`
2. Create DAO: `data/local/dao/YourEntityDao.kt`
3. Register both in `data/local/database/SplurgeDatabase.kt`
4. Add `@Provides` function in `di/DatabaseModule.kt`

#### Adding feature logic
1. Create repository: `data/repository/YourRepository.kt` (use `@Inject constructor`)
2. Create ViewModel: `viewmodel/YourViewModel.kt` (use `@HiltViewModel`)
3. Screen gets it via `hiltViewModel<YourViewModel>()` — Hilt handles the rest

#### Adding a reusable UI component
1. Create it in `ui/components/YourComponent.kt`
2. Import and use from any screen

#### Writing a test
- Pure logic (ViewModel, util, validation) → `app/src/test/java/.../`
- Needs Android (DAO, Room, UI) → `app/src/androidTest/java/.../`

---

### Build Order

Features depend on each other. Build in this order:

```
1. Foundation (done)  → Hilt, Room, Theme, Navigation, BottomNavBar
2. Auth               → UserRepository, AuthViewModel, Login + Signup screens
3. Categories         → CategoryRepository, CategoryViewModel, AddCategory screen
4. Expenses           → depends on Categories
5. Budgets            → depends on Categories
6. Home Dashboard     → depends on Expenses + Budgets
7. Achievements       → depends on Expenses (XP triggers on expense creation)
8. Polish & Testing   → bug fixes, remaining tests, CI/CD, demo video
```
