package com.group3.splurge.di

import android.content.Context
import androidx.room.Room
import com.group3.splurge.data.local.dao.BudgetDao
import com.group3.splurge.data.local.dao.CategoryDao
import com.group3.splurge.data.local.dao.ExpenseDao
import com.group3.splurge.data.local.dao.UserAchievementDao
import com.group3.splurge.data.local.dao.UserActivityDao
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

    // Seed disabled — re-enable when test accounts / demo data are needed again.
    // private val seedCallback = object : RoomDatabase.Callback() {
    //     override fun onCreate(db: SupportSQLiteDatabase) {
    //         super.onCreate(db)
    //         DatabaseSeed.run(db)
    //     }
    //
    //     override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
    //         super.onDestructiveMigration(db)
    //         DatabaseSeed.run(db)
    //     }
    // }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SplurgeDatabase {
        return Room.databaseBuilder(
            context,
            SplurgeDatabase::class.java,
            "splurge_db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            // .addCallback(seedCallback)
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

    @Provides
    fun provideUserAchievementDao(db: SplurgeDatabase): UserAchievementDao = db.userAchievementDao()

    @Provides
    fun provideUserActivityDao(db: SplurgeDatabase): UserActivityDao = db.userActivityDao()
}