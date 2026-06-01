package com.group3.splurge.data.repository

/**
 * All app data is scoped to the signed-in Firebase [uid].
 *
 * **Room** Categories store [user_id] directly. Expenses and budgets
 * are scoped via JOIN on `categories.user_id`. Repositories expose
 * `*ForUser(userId)` queries; ViewModels subscribe to [AuthRepository.currentUserIdFlow].
 *
 * **Firestore** Mirrors the same layout so cloud and local stay aligned:
 * - `users/{uid}/categories/{categoryId}`
 * - `users/{uid}/expenses/{expenseId}`
 * - `users/{uid}/budgets/{budgetId}`
 *
 * Never read or write collection roots without `{uid}`. Sync only the active
 * user's subtree when [AuthRepository.getCurrentUser] is non-null.
 */
object UserDataScope {
    fun firestoreCategoriesPath(uid: String) = "users/$uid/categories"
    fun firestoreExpensesPath(uid: String) = "users/$uid/expenses"
    fun firestoreBudgetsPath(uid: String) = "users/$uid/budgets"
}
