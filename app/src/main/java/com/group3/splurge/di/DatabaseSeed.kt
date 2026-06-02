package com.group3.splurge.di

import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Room onCreate seed data aligned with Supabase Auth test accounts.
 *
 * user1 — user1@gmail.com — 843df96c-aaff-4eec-b77f-92c6e354444b
 * user2 — user2@gmail.com — d3cc2e04-37f9-4f3a-a336-d694d6db1ad8
 *
 * Category ids (insert order): user1 -> 1–4, user2 -> 5–8.
 */
internal object DatabaseSeed {

    const val USER1_ID = "843df96c-aaff-4eec-b77f-92c6e354444b"
    const val USER2_ID = "d3cc2e04-37f9-4f3a-a336-d694d6db1ad8"

    // user1
    const val CAT1_GROCERIES = 1
    const val CAT2_TRANSPORT = 2
    const val CAT3_DINING = 3
    const val CAT4_HEALTH = 4

    // user2
    const val CAT5_HOUSING = 5
    const val CAT6_GROCERIES = 6
    const val CAT7_ENTERTAINMENT = 7
    const val CAT8_SAVINGS = 8

    fun run(db: SupportSQLiteDatabase) {
        statements().forEach { (sql, label) ->
            try {
                db.execSQL(sql)
                android.util.Log.d("SeedDebug", "$label ✅")
            } catch (e: Exception) {
                android.util.Log.e("SeedDebug", "$label ❌ ${e.message}")
            }
        }
    }

    private fun statements(): List<Pair<String, String>> = buildList {
        addAll(usersAndCategories())
        addAll(user1Expenses())
        addAll(user2Expenses())
        addAll(user1Budgets())
        addAll(user2Budgets())
    }

    private fun usersAndCategories(): List<Pair<String, String>> = listOf(
        userSql(USER1_ID, "user1@gmail.com", "user1") to "user1",
        userSql(USER2_ID, "user2@gmail.com", "user2") to "user2",
        categorySql(USER1_ID, "Groceries", "GROCERIES", "#FFEA580C") to "u1_cat_groceries",
        categorySql(USER1_ID, "Transport", "TRANSPORT", "#FF2563EB") to "u1_cat_transport",
        categorySql(USER1_ID, "Dining", "DINING", "#FFDB2777") to "u1_cat_dining",
        categorySql(USER1_ID, "Health", "HEALTH", "#FF16A34A") to "u1_cat_health",
        categorySql(USER2_ID, "Housing", "HOUSING", "#FF4F46E5") to "u2_cat_housing",
        categorySql(USER2_ID, "Groceries", "GROCERIES", "#FFEA580C") to "u2_cat_groceries",
        categorySql(USER2_ID, "Entertainment", "ENTERTAINMENT", "#FF9333EA") to "u2_cat_entertainment",
        categorySql(USER2_ID, "Savings", "SAVINGS", "#FF059669") to "u2_cat_savings",
    )

    private fun user1Expenses(): List<Pair<String, String>> = buildList {
        val groceryAmounts2025 = listOf(520, 485, 610, 540, 575, 490, 530, 560, 505, 620, 495, 545)
        for (month in 1..12) {
            add(
                expenseSql(
                    CAT1_GROCERIES,
                    groceryAmounts2025[month - 1].toDouble(),
                    2025,
                    month,
                    12,
                    "Groceries ${monthName(month)} 2025",
                    "NEVER"
                ) to "u1_gro_2025_$month"
            )
        }
        val groceryAmounts2026 = listOf(510, 495, 580, 525, 550)
        for (month in 1..5) {
            add(
                expenseSql(
                    CAT1_GROCERIES,
                    groceryAmounts2026[month - 1].toDouble(),
                    2026,
                    month,
                    10,
                    "Groceries ${monthName(month)} 2026",
                    "NEVER"
                ) to "u1_gro_2026_$month"
            )
        }

        val transportMonths2025 = listOf(1, 3, 5, 7, 9, 11)
        transportMonths2025.forEachIndexed { i, month ->
            add(
                expenseSql(CAT2_TRANSPORT, 95.0 + i * 15, 2025, month, 8, "Fuel ${monthName(month)} 2025") to
                    "u1_trans_2025_$month"
            )
        }
        for (month in 1..5) {
            add(
                expenseSql(CAT2_TRANSPORT, 110.0 + month * 5, 2026, month, 6, "Fuel ${monthName(month)} 2026") to
                    "u1_trans_2026_$month"
            )
        }

        listOf(
            Triple(2025, 2, 18) to Triple(320.0, "Birthday dinner", CAT3_DINING),
            Triple(2025, 6, 22) to Triple(185.0, "Lunch meeting", CAT3_DINING),
            Triple(2025, 11, 30) to Triple(410.0, "Year-end celebration", CAT3_DINING),
            Triple(2026, 1, 14) to Triple(240.0, "Team lunch", CAT3_DINING),
            Triple(2026, 4, 5) to Triple(175.0, "Coffee catch-up", CAT3_DINING),
        ).forEach { (date, expense) ->
            val (year, month, day) = date
            val (amount, desc, cat) = expense
            add(expenseSql(cat, amount, year, month, day, desc) to "u1_dining_${year}_$month")
        }

        for (month in 1..12) {
            add(
                expenseSql(CAT4_HEALTH, 350.0, 2025, month, 1, "Gym ${monthName(month)} 2025", "MONTHLY") to
                    "u1_health_2025_$month"
            )
        }
        for (month in 1..5) {
            add(
                expenseSql(CAT4_HEALTH, 350.0, 2026, month, 1, "Gym ${monthName(month)} 2026", "MONTHLY") to
                    "u1_health_2026_$month"
            )
        }
        addAll(user1EarlyJune2026())
    }

    private fun user1EarlyJune2026(): List<Pair<String, String>> = listOf(
        expenseSql(CAT1_GROCERIES, 565.0, 2026, 6, 1, "Weekend grocery run") to "u1_jun1_groceries",
        expenseSql(CAT2_TRANSPORT, 125.0, 2026, 6, 1, "Fuel top-up") to "u1_jun1_transport",
        expenseSql(CAT3_DINING, 195.0, 2026, 6, 2, "Brunch with friends") to "u1_jun2_dining",
        expenseSql(CAT4_HEALTH, 350.0, 2026, 6, 2, "Gym session") to "u1_jun2_health",
    )

    private fun user2Expenses(): List<Pair<String, String>> = buildList {
        for (month in 1..12) {
            add(
                expenseSql(CAT5_HOUSING, 8500.0, 2025, month, 1, "Rent ${monthName(month)} 2025", "MONTHLY") to
                    "u2_rent_2025_$month"
            )
        }
        for (month in 1..5) {
            add(
                expenseSql(CAT5_HOUSING, 8700.0, 2026, month, 1, "Rent ${monthName(month)} 2026", "MONTHLY") to
                    "u2_rent_2026_$month"
            )
        }

        val grocery2025 = listOf(640, 590, 710, 655, 680, 600, 625, 670, 615, 700, 605, 650)
        for (month in 1..12) {
            add(
                expenseSql(
                    CAT6_GROCERIES,
                    grocery2025[month - 1].toDouble(),
                    2025,
                    month,
                    15,
                    "Shop ${monthName(month)} 2025"
                ) to "u2_gro_2025_$month"
            )
        }
        for (month in 1..5) {
            add(
                expenseSql(CAT6_GROCERIES, 620.0 + month * 10, 2026, month, 14, "Shop ${monthName(month)} 2026") to
                    "u2_gro_2026_$month"
            )
        }

        val entertainment = listOf(
            2025 to listOf(1 to 199.0, 4 to 89.0, 7 to 450.0, 10 to 120.0, 12 to 280.0),
            2026 to listOf(2 to 199.0, 3 to 350.0, 5 to 150.0),
        )
        entertainment.forEach { (year, entries) ->
            entries.forEach { (month, amount) ->
                add(
                    expenseSql(
                        CAT7_ENTERTAINMENT,
                        amount,
                        year,
                        month,
                        20,
                        "Entertainment ${monthName(month)} $year",
                        if (amount == 199.0) "MONTHLY" else "NEVER"
                    ) to "u2_ent_${year}_$month"
                )
            }
        }

        listOf(
            Triple(2025, 3, 1) to 1500.0,
            Triple(2025, 6, 1) to 1200.0,
            Triple(2025, 9, 1) to 2000.0,
            Triple(2025, 12, 1) to 2500.0,
            Triple(2026, 3, 1) to 1000.0,
        ).forEach { (date, amount) ->
            val (year, month, day) = date
            add(
                expenseSql(CAT8_SAVINGS, amount, year, month, day, "Savings deposit Q${quarter(month)} $year") to
                    "u2_save_${year}_$month"
            )
        }
        addAll(user2EarlyJune2026())
    }

    private fun user2EarlyJune2026(): List<Pair<String, String>> = listOf(
        expenseSql(CAT5_HOUSING, 8700.0, 2026, 6, 1, "Rent Jun 2026", "MONTHLY") to "u2_jun1_rent",
        expenseSql(CAT6_GROCERIES, 680.0, 2026, 6, 1, "Monthly shop") to "u2_jun1_groceries",
        expenseSql(CAT7_ENTERTAINMENT, 220.0, 2026, 6, 2, "Cinema night") to "u2_jun2_entertainment",
        expenseSql(CAT8_SAVINGS, 500.0, 2026, 6, 2, "Extra savings top-up") to "u2_jun2_savings",
    )

    private fun user1Budgets(): List<Pair<String, String>> = buildList {
        for (month in 1..12) {
            add(budgetSql(CAT1_GROCERIES, 400.0, 700.0, 2025, month) to "u1_bud_gro_2025_$month")
            if (month % 2 == 1) {
                add(budgetSql(CAT2_TRANSPORT, 200.0, 500.0, 2025, month) to "u1_bud_trans_2025_$month")
            }
        }
        for (month in 1..5) {
            add(budgetSql(CAT1_GROCERIES, 450.0, 750.0, 2026, month) to "u1_bud_gro_2026_$month")
            add(budgetSql(CAT2_TRANSPORT, 250.0, 600.0, 2026, month) to "u1_bud_trans_2026_$month")
            add(budgetSql(CAT4_HEALTH, 300.0, 400.0, 2026, month) to "u1_bud_health_2026_$month")
        }
        add(budgetSql(CAT3_DINING, 150.0, 500.0, 2026, 5) to "u1_bud_dining_2026_5")
        add(budgetSql(CAT1_GROCERIES, 450.0, 750.0, 2026, 6) to "u1_bud_gro_2026_6")
        add(budgetSql(CAT2_TRANSPORT, 250.0, 600.0, 2026, 6) to "u1_bud_trans_2026_6")
        add(budgetSql(CAT3_DINING, 150.0, 500.0, 2026, 6) to "u1_bud_dining_2026_6")
        add(budgetSql(CAT4_HEALTH, 300.0, 400.0, 2026, 6) to "u1_bud_health_2026_6")
    }

    private fun user2Budgets(): List<Pair<String, String>> = buildList {
        for (month in 1..12) {
            add(budgetSql(CAT5_HOUSING, 8000.0, 9000.0, 2025, month) to "u2_bud_rent_2025_$month")
            add(budgetSql(CAT6_GROCERIES, 500.0, 800.0, 2025, month) to "u2_bud_gro_2025_$month")
        }
        for (month in 1..5) {
            add(budgetSql(CAT5_HOUSING, 8200.0, 9500.0, 2026, month) to "u2_bud_rent_2026_$month")
            add(budgetSql(CAT6_GROCERIES, 550.0, 850.0, 2026, month) to "u2_bud_gro_2026_$month")
            add(budgetSql(CAT7_ENTERTAINMENT, 200.0, 600.0, 2026, month) to "u2_bud_ent_2026_$month")
        }
        add(budgetSql(CAT8_SAVINGS, 1000.0, 3000.0, 2026, 5) to "u2_bud_save_2026_5")
        add(budgetSql(CAT5_HOUSING, 8200.0, 9500.0, 2026, 6) to "u2_bud_rent_2026_6")
        add(budgetSql(CAT6_GROCERIES, 550.0, 850.0, 2026, 6) to "u2_bud_gro_2026_6")
        add(budgetSql(CAT7_ENTERTAINMENT, 200.0, 600.0, 2026, 6) to "u2_bud_ent_2026_6")
        add(budgetSql(CAT8_SAVINGS, 1000.0, 3000.0, 2026, 6) to "u2_bud_save_2026_6")
    }

    private fun userSql(userId: String, email: String, displayName: String) =
        "INSERT INTO users (user_id, email, display_name) VALUES ('$userId', '$email', '$displayName')"

    private fun categorySql(userId: String, name: String, icon: String, color: String) =
        "INSERT INTO categories (user_id, name, icon, color) VALUES ('$userId', '$name', '$icon', '$color')"

    private fun expenseSql(
        categoryId: Int,
        value: Double,
        year: Int,
        month: Int,
        day: Int,
        description: String,
        recurrence: String = "NEVER"
    ): String {
        val ms = millis(year, month, day)
        return "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) " +
            "VALUES ($categoryId, $value, $ms, $ms, '$description', NULL, '$recurrence')"
    }

    private fun budgetSql(
        categoryId: Int,
        minValue: Double,
        maxValue: Double,
        year: Int,
        month: Int
    ) = "INSERT INTO budgets (category_id, min_value, max_value, year, month) " +
        "VALUES ($categoryId, $minValue, $maxValue, $year, $month)"

    private fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    private fun monthName(month: Int): String = when (month) {
        1 -> "Jan"
        2 -> "Feb"
        3 -> "Mar"
        4 -> "Apr"
        5 -> "May"
        6 -> "Jun"
        7 -> "Jul"
        8 -> "Aug"
        9 -> "Sep"
        10 -> "Oct"
        11 -> "Nov"
        12 -> "Dec"
        else -> "M$month"
    }

    private fun quarter(month: Int): Int = (month - 1) / 3 + 1
}
