package com.group3.splurge.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.group3.splurge.data.local.database.SplurgeDatabase
import com.group3.splurge.data.local.entities.Category
import com.group3.splurge.data.local.entities.User
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryDaoTest {

    private lateinit var database: SplurgeDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var userDao: UserDao

    @Before
    fun setup() {
        // Create an in-memory database config so that data is not persisted between tests
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SplurgeDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        
        categoryDao = database.categoryDao()
        userDao = database.userDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    // Test 1 --> Test Category Insertion and Retrieval
    @Test
    fun insertAndReadCategory_Success() = runTest {

        // Create a mock user in the DB (for fk constraint)
        val mockUser = User(userId = "user_123", email = "test@example.com", displayName = "Test User")
        userDao.insertUser(mockUser)

        // Insert a category
        val newCategory = Category(
            categoryId = 1,
            userId = "user_123",
            name = "Food",
            icon = "FOOD",
            color = "#FFFFFF"
        )

        // insert category using the DAO
        categoryDao.insertCategory(newCategory)

        // ensure the insertion returns the category we inserted

        val categoriesList = categoryDao.getUserCategories("user_123").first()
        
        assertTrue(categoriesList.isNotEmpty())
        assertEquals(newCategory.name, categoriesList[0].name)
        assertEquals(newCategory.userId, categoriesList[0].userId)
    }

    // Test 2 --> Category Deletion
    @Test
    fun deleteCategory_Success() = runTest {

        val mockUser = User(userId = "user_456", email = "test2@example.com", displayName = "User Two")

        userDao.insertUser(mockUser)

        val newCategory = Category(
            categoryId = 10,
            userId = "user_456",
            name = "Rent",
            icon = "HOME",
            color = "#000000"
        )

        categoryDao.insertCategory(newCategory)
        
        // Check it was inserted
        var count = categoryDao.getUserCategories("user_456").first().size
        assertEquals(1, count)

        // Use DAO to delete
        categoryDao.deleteCategory(newCategory)

        // Reread from db and check it was deleted
        count = categoryDao.getUserCategories("user_456").first().size
        assertEquals(0, count)
    }

    // Test 3 --> Check all categories can be retrieved
    @Test
    fun getAllCategories_Success() = runTest {

        val mockUser1 = User(userId = "user_A", email = "A@example.com", displayName = "User A")
        val mockUser2 = User(userId = "user_B", email = "B@example.com", displayName = "User B")
        userDao.insertUser(mockUser1)
        userDao.insertUser(mockUser2)

        categoryDao.insertCategory(Category(100, "user_A", "Food A", "ICON", "#FFF"))
        categoryDao.insertCategory(Category(101, "user_B", "Food B", "ICON", "#000"))

        val allCategories = categoryDao.getAllCategories().first()
        assertEquals(2, allCategories.size)
    }

    // Test 4 --> Check category by user can be retrieved
    @Test
    fun getCategoryById_Success() = runTest {
        val mockUser = User(userId = "user_C", email = "C@example.com", displayName = "User C")
        userDao.insertUser(mockUser)

        val targetCategory = Category(999, "user_C", "Target Category", "TARGET", "#123")
        categoryDao.insertCategory(targetCategory)

        val fetchedCategory = categoryDao.getCategoryForUser(999, "user_C")

        assertEquals(targetCategory.name, fetchedCategory?.name)
        assertEquals(targetCategory.icon, fetchedCategory?.icon)
    }

    // Test 5 --> Check User Isolation (User A shouldn't see User B's categories)
    @Test
    fun getUserCategories_Isolation_Success() = runTest {
        val mockUserA = User(userId = "user_1", email = "1@example.com", displayName = "User 1")
        val mockUserB = User(userId = "user_2", email = "2@example.com", displayName = "User 2")
        userDao.insertUser(mockUserA)
        userDao.insertUser(mockUserB)

        categoryDao.insertCategory(Category(1, "user_1", "User 1 Category", "ICON", "#111"))
        categoryDao.insertCategory(Category(2, "user_2", "User 2 Category", "ICON", "#222"))

        // Fetching categories for user_1
        val user1Categories = categoryDao.getUserCategories("user_1").first()

        assertEquals(1, user1Categories.size)
        assertEquals("User 1 Category", user1Categories[0].name)
    }

    // Test 6 --> Check Foreign Key CASCADE Deletion (Deleting a User deletes their Categories)
    @Test
    fun deleteUser_CascadesToCategories_Success() = runTest {
        val mockUser = User(userId = "user_delete_me", email = "delete@example.com", displayName = "Delete Me")
        userDao.insertUser(mockUser)

        categoryDao.insertCategory(Category(300, "user_delete_me", "Orphan Category", "TRASH", "#000"))

        // Validate category exists
        var count = categoryDao.getUserCategories("user_delete_me").first().size
        assertEquals(1, count)

        // delete the User
        userDao.deleteUser("user_delete_me")

        // Read the categories back and check it also got deleted
        count = categoryDao.getAllCategories().first().size
        assertEquals(0, count)
    }
}
