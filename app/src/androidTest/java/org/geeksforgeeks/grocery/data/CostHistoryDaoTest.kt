package org.geeksforgeeks.grocery.data

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.geeksforgeeks.grocery.data.local.CostHistory
import org.geeksforgeeks.grocery.data.local.CostHistoryDao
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

@RunWith(AndroidJUnit4::class)
class CostHistoryDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var db: GroceryDatabase
    private lateinit var dao: CostHistoryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, GroceryDatabase::class.java)
            .allowMainThreadQueries().build()
        dao = db.costHistoryDao()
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
    fun all_isNewestFirst() = runBlocking {
        dao.insert(CostHistory(1000L, 10L))
        dao.insert(CostHistory(3000L, 30L))
        dao.insert(CostHistory(2000L, 20L))
        assertEquals(listOf(30L, 20L, 10L), dao.all().awaitValue().map { it.total })
    }

    @Test
    fun delete_removesOnlyThatSnapshot() = runBlocking {
        dao.insert(CostHistory(1000L, 0L))
        dao.insert(CostHistory(2000L, 20L))
        val first = dao.all().awaitValue().last()
        assertEquals(0L, first.total)
        dao.delete(first)
        assertEquals(listOf(20L), dao.all().awaitValue().map { it.total })
    }
}
