package com.group3.splurge.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.group3.splurge.data.local.converters.DateConverters
import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.dao.UserAchievementDao
import com.group3.splurge.data.local.dao.UserActivityDao
import com.group3.splurge.data.local.dao.UserDao
import com.group3.splurge.data.local.entities.Budget
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.User
import com.group3.splurge.data.local.entities.UserAchievement
import com.group3.splurge.data.local.entities.UserActivity

/*
TODO:
 1. When Entities Change
 --> Update version = x, to version = y,
 --> Add to entities list entities = [..User::class,<here>]
 --> Add new Dao function e.g. abstract fun newDao(): NewDao
 --> DatabaseModule.kt — add a new provider function at the bottom for Dao
 2. When New TypeConverter --> @TypeConverters(.., NewConverters::class)
 3. If done after data added:
 -> Option 1 --> Reset the Database (best choice, simpler)
    SplurgeDatabase.kt  → update version
    DatabaseModule.kt   → add .fallbackToDestructiveMigration(dropAllTables = true) before .build()
 -> Option 2 --> Write a Migration
    SplurgeDatabase.kt  → update version + write MIGRATION_1_2 in companion object
    DatabaseModule.kt   → add .addMigrations(SplurgeDatabase.MIGRATION_1_2) before .build()
*/

/*
This class ties the entire database together.
- @Database --> tells Room which tables exist (entities list) and what version the schema is on.
- abstract functions --> expose each DAO.
- @TypeConverters --> registers the converters globally
*/

@Database(
    entities = [
        User::class,
        Category::class,
        Expense::class,
        Budget::class,
        UserAchievement::class,
        UserActivity::class
    ],
    version = 9,
    exportSchema = false
)
@TypeConverters(DateConverters::class)
abstract class SplurgeDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun userAchievementDao(): UserAchievementDao
    abstract fun userActivityDao(): UserActivityDao
}