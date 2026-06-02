package com.group3.splurge.data.repository

/**
 * All app data is scoped to the signed-in Supabase Auth user [id].
 *
 * **Room** Categories store [user_id] directly. Expenses and budgets
 * are scoped via JOIN on `categories.user_id`. Repositories expose
 * `*ForUser(userId)` queries; ViewModels subscribe to [AuthRepository.currentUserIdFlow].
 *
 * **Supabase (Postgres)** — tables use `user_id` with RLS (`auth.uid() = user_id`).
 * Tables: `categories`, `expenses`, `budgets`, `user_achievements`, `user_activity`.
 */
object UserDataScope {
    const val CATEGORIES_TABLE = "categories"
    const val EXPENSES_TABLE = "expenses"
    const val BUDGETS_TABLE = "budgets"
    const val USER_ACHIEVEMENTS_TABLE = "user_achievements"
    const val USER_ACTIVITY_TABLE = "user_activity"
    const val PROFILES_TABLE = "profiles"
}
