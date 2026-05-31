package com.group3.splurge.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.dao.UserDao
import com.group3.splurge.data.local.database.SplurgeDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/*
Tells Hilt how to build the Room database (as a singleton -> one instance for the whole app)
and how to extract each DAO from it. Every DAO the app uses gets a @Provides function
*/

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val seedCallback = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            listOf(
                "INSERT INTO users (user_id, email, display_name) VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'test1@splurge.com', 'splurgeOne')" to "user1",
                "INSERT INTO users (user_id, email, display_name) VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'test2@splurge.com', 'splurgeTwo')" to "user2",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Groceries', 'GROCERIES', '#FFEA580C')" to "cat1",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Transport', 'TRANSPORT', '#FF2563EB')" to "cat2",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Dining', 'DINING', '#FFDB2777')" to "cat3",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Health', 'HEALTH', '#FF16A34A')" to "cat4",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Housing', 'HOUSING', '#FF4F46E5')" to "cat5",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Groceries', 'GROCERIES', '#FFEA580C')" to "cat6",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Entertainment', 'ENTERTAINMENT', '#FF9333EA')" to "cat7",
                "INSERT INTO categories (user_id, name, icon, color) VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Savings', 'SAVINGS', '#FF059669')" to "cat8",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (1, 450.00, ${System.currentTimeMillis()}, ${System.currentTimeMillis()}, 'Weekly grocery run', NULL, 'WEEKLY')" to "exp1",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (2, 120.00, ${System.currentTimeMillis() - 86400000}, ${System.currentTimeMillis() - 86400000}, 'Uber to work', NULL, 'NEVER')" to "exp2",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (3, 280.00, ${System.currentTimeMillis() - 172800000}, ${System.currentTimeMillis() - 172800000}, 'Dinner with friends', NULL, 'NEVER')" to "exp3",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (4, 350.00, ${System.currentTimeMillis() - 259200000}, ${System.currentTimeMillis() - 259200000}, 'Gym membership', NULL, 'MONTHLY')" to "exp4",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (5, 8500.00, ${System.currentTimeMillis()}, ${System.currentTimeMillis()}, 'Monthly rent', NULL, 'MONTHLY')" to "exp5",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (6, 620.00, ${System.currentTimeMillis() - 86400000}, ${System.currentTimeMillis() - 86400000}, 'Checkers shop', NULL, 'NEVER')" to "exp6",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (7, 199.00, ${System.currentTimeMillis() - 172800000}, ${System.currentTimeMillis() - 172800000}, 'Netflix subscription', NULL, 'MONTHLY')" to "exp7",
                "INSERT INTO expenses (category_id, value, created_at, date, description, photo_url, recurrence) VALUES (8, 1000.00, ${System.currentTimeMillis() - 259200000}, ${System.currentTimeMillis() - 259200000}, 'Emergency fund deposit', NULL, 'MONTHLY')" to "exp8",
                "INSERT INTO budgets (category_id, min_value, max_value, year, month) VALUES (1, 1000.00, 2000.00, 2026, 4)" to "budget1",
                "INSERT INTO budgets (category_id, min_value, max_value, year, month) VALUES (2, 300.00, 800.00, 2026, 4)" to "budget2",
                "INSERT INTO budgets (category_id, min_value, max_value, year, month) VALUES (5, 7000.00, 9000.00, 2026, 4)" to "budget3",
                "INSERT INTO budgets (category_id, min_value, max_value, year, month) VALUES (7, 200.00, 500.00, 2026, 4)" to "budget4",
            ).forEach { (sql, label) ->
                try {
                    db.execSQL(sql)
                    android.util.Log.d("SeedDebug", "$label ✅")
                } catch (e: Exception) {
                    android.util.Log.e("SeedDebug", "$label ❌ ${e.message}")
                }
            }
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SplurgeDatabase {
        return Room.databaseBuilder(
            context,
            SplurgeDatabase::class.java,
            "splurge_db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .addCallback(seedCallback)
            .build()
    }

    @Provides
    fun provideUserDao(db: SplurgeDatabase): UserDao = db.userDao()

    @Provides
    fun provideCategoryDao(db: SplurgeDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideExpenseDao(db: SplurgeDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideBudgetDao(db: SplurgeDatabase): BudgetDao = db.budgetDao()
}