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

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val seedCallback = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            // USERS
            db.execSQL("""
                INSERT INTO users (user_id, email, display_name)
                VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'test1@splurge.com', 'splurgeOne')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO users (user_id, email, display_name)
                VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'test2@splurge.com', 'splurgeTwo')
            """.trimIndent())

            // CATEGORIES (user 1)
            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Groceries', 'GROCERIES', '#FFEA580C')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Transport', 'TRANSPORT', '#FF2563EB')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Dining', 'DINING', '#FFDB2777')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('7fp8BT7hQRcsWZntyJxZZfmgX0g1', 'Health', 'HEALTH', '#FF16A34A')
            """.trimIndent())

            // CATEGORIES (user 2)
            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Housing', 'HOUSING', '#FF4F46E5')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Groceries', 'GROCERIES', '#FFEA580C')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Entertainment', 'ENTERTAINMENT', '#FF9333EA')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO categories (user_id, name, icon, color)
                VALUES ('C2oL7JvQleVNL0vE2N0HHGDanEi1', 'Savings', 'SAVINGS', '#FF059669')
            """.trimIndent())

            // EXPENSES (user 1)
            // category_id 1 = Groceries, 2 = Transport, 3 = Dining, 4 = Health
            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (1, 450.00, ${System.currentTimeMillis()}, 'Weekly grocery run', NULL, 'WEEKLY')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (2, 120.00, ${System.currentTimeMillis() - 86400000}, 'Uber to work', NULL, 'NEVER')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (3, 280.00, ${System.currentTimeMillis() - 172800000}, 'Dinner with friends', NULL, 'NEVER')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (4, 350.00, ${System.currentTimeMillis() - 259200000}, 'Gym membership', NULL, 'MONTHLY')
            """.trimIndent())

            // EXPENSES (user 2)
            // category_id 5 = Housing, 6 = Groceries, 7 = Entertainment, 8 = Savings
            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (5, 8500.00, ${System.currentTimeMillis()}, 'Monthly rent', NULL, 'MONTHLY')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (6, 620.00, ${System.currentTimeMillis() - 86400000}, 'Checkers shop', NULL, 'NEVER')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (7, 199.00, ${System.currentTimeMillis() - 172800000}, 'Netflix subscription', NULL, 'MONTHLY')
            """.trimIndent())

            db.execSQL("""
                INSERT INTO expenses (category_id, value, created_at, description, photo_url, recurrence)
                VALUES (8, 1000.00, ${System.currentTimeMillis() - 259200000}, 'Emergency fund deposit', NULL, 'MONTHLY')
            """.trimIndent())

            // BUDGETS (user 1)
            db.execSQL("""
                INSERT INTO budgets (category_id, value, year, month)
                VALUES (1, 2000.00, 2026, 4)
            """.trimIndent())

            db.execSQL("""
                INSERT INTO budgets (category_id, value, year, month)
                VALUES (2, 800.00, 2026, 4)
            """.trimIndent())

            // BUDGETS (user 2)
            db.execSQL("""
                INSERT INTO budgets (category_id, value, year, month)
                VALUES (5, 9000.00, 2026, 4)
            """.trimIndent())

            db.execSQL("""
                INSERT INTO budgets (category_id, value, year, month)
                VALUES (7, 500.00, 2026, 4)
            """.trimIndent())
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