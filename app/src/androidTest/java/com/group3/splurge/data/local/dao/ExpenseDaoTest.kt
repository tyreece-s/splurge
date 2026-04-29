package com.group3.splurge.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.group3.splurge.data.local.database.SplurgeDatabase
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.OffsetDateTime

@RunWith(AndroidJUnit4::class)
class ExpenseDaoTest {

    private lateinit var database: SplurgeDatabase
    private lateinit var userDao: UserDao
    private lateinit var categoryDao: CategoryDao
    private lateinit var expenseDao: ExpenseDao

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
        expenseDao = database.expenseDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    private suspend fun seedUserAndCategory(): Category {
        val user = User("user_exp", "exp@example.com", "Exp User")
        userDao.insertUser(user)
        val category = Category(10, "user_exp", "Test Cat", "ICON", "#FFF")
        categoryDao.insertCategory(category)
        return category
    }

    @Test
    fun insertAndReadExpense_Success() = runTest {
        val category = seedUserAndCategory()
        val now = OffsetDateTime.now()

        val expense = Expense(
            expenseId = 1,
            categoryId = category.categoryId,
            value = 150.0,
            createdAt = now,
            description = "Test Expense",
            photoUrl = null,
            recurrence = Recurrence.NEVER
        )
        
        expenseDao.insertExpense(expense)

        val fetchedExpense = expenseDao.getExpense(1)
        assertNotNull(fetchedExpense)
        assertEquals(150.0, fetchedExpense?.value)
        assertEquals("Test Expense", fetchedExpense?.description)
    }

    @Test
    fun updateExpense_Success() = runTest {
        val category = seedUserAndCategory()
        val now = OffsetDateTime.now()

        val expense = Expense(
            expenseId = 2,
            categoryId = category.categoryId,
            value = 200.0,
            createdAt = now,
            description = "Old Desc",
            photoUrl = null,
            recurrence = Recurrence.NEVER
        )
        expenseDao.insertExpense(expense)

        val updatedExpense = expense.copy(value = 500.0, description = "New Desc")
        expenseDao.updateExpense(updatedExpense)

        val fetched = expenseDao.getExpense(2)
        assertEquals(500.0, fetched?.value)
        assertEquals("New Desc", fetched?.description)
    }

    @Test
    fun deleteExpense_Success() = runTest {
        val category = seedUserAndCategory()
        val now = OffsetDateTime.now()

        val expense = Expense(
            expenseId = 3,
            categoryId = category.categoryId,
            value = 10.0,
            createdAt = now,
            description = "To Delete",
            photoUrl = null,
            recurrence = Recurrence.NEVER
        )
        expenseDao.insertExpense(expense)
        assertNotNull(expenseDao.getExpense(3))

        expenseDao.deleteExpense(expense)
        assertNull(expenseDao.getExpense(3))
    }

    @Test
    fun getExpensesInCategory_Success() = runTest {
        val category = seedUserAndCategory()
        val now = OffsetDateTime.now()

        expenseDao.insertExpense(Expense(101, category.categoryId, 50.0, now, "Exp A", null, Recurrence.NEVER))
        expenseDao.insertExpense(Expense(102, category.categoryId, 75.0, now, "Exp B", null, Recurrence.NEVER))

        val catExpenses = expenseDao.getExpensesInCategory(category.categoryId).first()
        assertEquals(2, catExpenses.size)
    }

    @Test
    fun deleteCategory_CascadesToExpenses_Success() = runTest {
        val category = seedUserAndCategory()
        val now = OffsetDateTime.now()

        val expense = Expense(
            expenseId = 999,
            categoryId = category.categoryId,
            value = 300.0,
            createdAt = now,
            description = "Cascade Me",
            photoUrl = null,
            recurrence = Recurrence.DAILY
        )
        expenseDao.insertExpense(expense)

        // Verify expense exists
        assertNotNull(expenseDao.getExpense(999))

        // Delete parent category
        categoryDao.deleteCategory(category)

        // Verify expense was cascaded out of existence
        assertNull(expenseDao.getExpense(999))
    }
}
