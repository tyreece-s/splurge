package com.group3.splurge.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.group3.splurge.data.local.database.SplurgeDatabase
import com.group3.splurge.data.local.entities.Budget
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BudgetDaoTest {

    private lateinit var database: SplurgeDatabase
    private lateinit var userDao: UserDao
    private lateinit var categoryDao: CategoryDao
    private lateinit var budgetDao: BudgetDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SplurgeDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        userDao = database.userDao()
        categoryDao = database.categoryDao()
        budgetDao = database.budgetDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    private suspend fun seedUserAndCategory(): Category {
        val user = User("user_budg", "budget@example.com", "Budget User")
        userDao.insertUser(user)
        val category = Category(10, "user_budg", "Test Cat Budg", "ICON", "#FFF")
        categoryDao.insertCategory(category)
        return category
    }

    @Test
    fun insertAndReadBudget_Success() = runTest {
        val category = seedUserAndCategory()

        val budget = Budget(
            budgetId = 1,
            categoryId = category.categoryId,
            minValue = 0.0,
            maxValue = 1000.0,
            year = 2026,
            month = 4
        )
        
        budgetDao.insertBudget(budget)

        val fetchedBudget = budgetDao.getBudget(1)
        assertNotNull(fetchedBudget)
        assertEquals(1000.0, fetchedBudget.maxValue, 0.001)
        assertEquals(2026, fetchedBudget.year)
    }

    @Test
    fun updateBudget_Success() = runTest {
        val category = seedUserAndCategory()

        val budget = Budget(
            budgetId = 2,
            categoryId = category.categoryId,
            minValue = 0.0,
            maxValue = 500.0,
            year = 2026,
            month = 4
        )
        budgetDao.insertBudget(budget)

        val updatedBudget = budget.copy(maxValue = 1500.0, year = 2027)
        budgetDao.updateBudget(updatedBudget)

        val fetched = budgetDao.getBudget(2)
        assertEquals(1500.0, fetched.maxValue, 0.001)
        assertEquals(2027, fetched.year)
    }

    @Test
    fun deleteBudget_Success() = runTest {
        val category = seedUserAndCategory()

        val budget = Budget(
            budgetId = 3,
            categoryId = category.categoryId,
            minValue = 10.0,
            maxValue = 500.0,
            year = 2026,
            month = 5
        )
        budgetDao.insertBudget(budget)
        assertNotNull(budgetDao.getBudget(3))

        budgetDao.deleteBudget(budget)
        
        // Assert delete manually since getBudget doesn't return nullable in the current DAO
        // So we test list count instead for safety if getBudget throws exception
        val categoriesCount = budgetDao.getAllBudgets().first().size
        assertEquals(0, categoriesCount)
    }

    @Test
    fun getBudgetsForCategory_Success() = runTest {
        val category = seedUserAndCategory()

        budgetDao.insertBudget(Budget(101, category.categoryId, 0.0, 200.0, 2026, 6))
        budgetDao.insertBudget(Budget(102, category.categoryId, 0.0, 400.0, 2026, 7))

        val catBudgets = budgetDao.getBudgetsForCategory(category.categoryId).first()
        assertEquals(2, catBudgets.size)
    }

    @Test
    fun deleteCategory_CascadesToBudgets_Success() = runTest {
        val category = seedUserAndCategory()

        val budget = Budget(
            budgetId = 999,
            categoryId = category.categoryId,
            minValue = 0.0,
            maxValue = 888.0,
            year = 2026,
            month = 8
        )
        budgetDao.insertBudget(budget)

        // Validate existence inside list
        assertTrue(budgetDao.getAllBudgets().first().isNotEmpty())

        // Delete parent category
        categoryDao.deleteCategory(category)

        // Verify budget was cascaded out of existence
        val budgetsAfterCascade = budgetDao.getAllBudgets().first()
        assertEquals(0, budgetsAfterCascade.size)
    }
}
