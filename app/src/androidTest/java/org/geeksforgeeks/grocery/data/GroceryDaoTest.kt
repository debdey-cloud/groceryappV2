package org.geeksforgeeks.grocery.data

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.geeksforgeeks.grocery.data.local.GroceryDao
import org.geeksforgeeks.grocery.data.local.GroceryItems
import org.geeksforgeeks.grocery.data.repo.GroceryRepository
import org.geeksforgeeks.grocery.data.repo.GroceryDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Baseline DAO tests on schema v1 using an in-memory database. */
@RunWith(AndroidJUnit4::class)
class GroceryDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var db: GroceryDatabase
    private lateinit var dao: GroceryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, GroceryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.getGroceryDao()
    }

    @After
    fun tearDown() = db.close()

    private fun <T> LiveData<T>.awaitValue(): T {
        var value: T? = null
        val latch = CountDownLatch(1)
        val observer = Observer<T> { value = it; latch.countDown() }
        observeForever(observer)
        assertTrue(latch.await(2, TimeUnit.SECONDS))
        removeObserver(observer)
        @Suppress("UNCHECKED_CAST")
        return value as T
    }

    @Test
    fun emptyDatabase_returnsEmptyList() {
        assertTrue(dao.getAllGroceryItems().awaitValue().isEmpty())
    }

    @Test
    fun insert_thenList_returnsItem() = runBlocking {
        dao.insert(GroceryItems("Milk", 2, 50))
        val items = dao.getAllGroceryItems().awaitValue()
        assertEquals(1, items.size)
        assertEquals("Milk", items[0].itemName)
        assertEquals(2, items[0].itemQuantity)
        assertEquals(50, items[0].itemPrice)
    }

    @Test
    fun delete_removesItem() = runBlocking {
        dao.insert(GroceryItems("Milk", 2, 50))
        dao.insert(GroceryItems("Eggs", 12, 80))
        val milk = dao.getAllGroceryItems().awaitValue().first { it.itemName == "Milk" }
        dao.delete(milk)
        val names = dao.getAllGroceryItems().awaitValue().map { it.itemName }
        assertEquals(listOf("Eggs"), names)
    }

    @Test
    fun update_changesRow_andReportsMissing() = runBlocking {
        dao.insert(GroceryItems("Milk", 2, 50))
        val milk = dao.getAllGroceryItems().awaitValue().first()
        milk.itemQuantity = 5
        assertEquals(1, dao.update(milk))
        assertEquals(5, dao.getAllGroceryItems().awaitValue().first().itemQuantity)
        dao.delete(milk)
        assertEquals(0, dao.update(milk))
    }

    @Test
    fun search_isCaseInsensitive_andFiltersByCategory() = runBlocking {
        dao.insert(GroceryItems("Milk", 1, 10, "Dairy"))
        dao.insert(GroceryItems("Milkshake", 1, 10, "Beverages"))
        dao.insert(GroceryItems("Bread", 1, 10, "Bakery"))
        assertEquals(2, dao.search("MILK", null).awaitValue().size)
        assertEquals(listOf("Milk"), dao.search("milk", "Dairy").awaitValue().map { it.itemName })
        assertEquals(3, dao.search("", null).awaitValue().size)
        assertTrue(dao.search("zzz", null).awaitValue().isEmpty())
    }

    @Test
    fun search_treatsWildcardsLiterally() = runBlocking {
        dao.insert(GroceryItems("50% off", 1, 10))
        dao.insert(GroceryItems("Apple", 1, 10))
        val repo = GroceryRepository(db)
        assertEquals(listOf("50% off"), repo.items("%", null).awaitValue().map { it.itemName })
        assertTrue(repo.items("_", null).awaitValue().isEmpty())
    }

    @Test
    fun setPurchased_total_andRemaining() = runBlocking {
        dao.insert(GroceryItems("Milk", 2, 50))
        dao.insert(GroceryItems("Eggs", 1, 30))
        assertEquals(130L, dao.total().awaitValue())
        val milk = dao.getAllGroceryItems().awaitValue().first { it.itemName == "Milk" }
        assertEquals(1, dao.setPurchased(milk.id!!, true))
        assertEquals(30L, dao.remaining().awaitValue())
        assertEquals(130L, dao.total().awaitValue())
        assertEquals(0, dao.setPurchased(9999, true))
    }

    @Test
    fun defaults_areOtherAndNotPurchased() = runBlocking {
        dao.insert(GroceryItems("Milk", 2, 50))
        val item = dao.getAllGroceryItems().awaitValue().first()
        assertEquals("Other", item.category)
        assertEquals(false, item.purchased)
    }
}
