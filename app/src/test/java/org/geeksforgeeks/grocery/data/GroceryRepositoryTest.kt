package org.geeksforgeeks.grocery.data

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.room.DatabaseConfiguration
import androidx.room.InvalidationTracker
import androidx.sqlite.db.SupportSQLiteOpenHelper
import kotlinx.coroutines.test.runTest
import org.geeksforgeeks.grocery.data.local.GroceryDao
import org.geeksforgeeks.grocery.data.local.GroceryItems
import org.geeksforgeeks.grocery.data.local.CostHistory
import org.geeksforgeeks.grocery.data.local.CostHistoryDao
import org.geeksforgeeks.grocery.data.repo.DbResult
import org.geeksforgeeks.grocery.data.repo.GroceryDatabase
import org.geeksforgeeks.grocery.data.repo.GroceryRepository
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test

/** Baseline repository tests on schema v1, using an in-memory fake DAO (no Android runtime). */
class GroceryRepositoryTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private class FakeDao : GroceryDao {
        val store = mutableListOf<GroceryItems>()
        val live = MutableLiveData<List<GroceryItems>>(emptyList())

        override suspend fun insert(item: GroceryItems) {
            failure?.let { throw it }
            store.add(item)
            live.value = store.toList()
        }

        override suspend fun delete(item: GroceryItems) {
            failure?.let { throw it }
            store.remove(item)
            live.value = store.toList()
        }

        override fun getAllGroceryItems(): LiveData<List<GroceryItems>> = live

        var failure: Exception? = null
        var updateRows = 1
        var purchasedRows = 1
        var lastQuery: String? = null
        var lastCategory: String? = null

        override suspend fun update(item: GroceryItems): Int {
            failure?.let { throw it }
            return updateRows
        }

        override fun search(query: String, category: String?): LiveData<List<GroceryItems>> {
            lastQuery = query
            lastCategory = category
            return live
        }

        override suspend fun setPurchased(id: Int, purchased: Boolean): Int {
            failure?.let { throw it }
            return purchasedRows
        }

        var totalNowValue = 0L
        override suspend fun totalNow(): Long = totalNowValue
        override fun total(): LiveData<Long> = MutableLiveData(7L)
        override fun remaining(): LiveData<Long> = MutableLiveData(3L)
    }

    private class FakeHistoryDao : CostHistoryDao {
        val store = mutableListOf<CostHistory>()
        val live = MutableLiveData<List<CostHistory>>(emptyList())
        var failure: Exception? = null

        override suspend fun insert(h: CostHistory) {
            failure?.let { throw it }
            store.add(h)
            live.value = store.sortedByDescending { it.savedAt }
        }

        override suspend fun delete(h: CostHistory) {
            failure?.let { throw it }
            store.remove(h)
            live.value = store.sortedByDescending { it.savedAt }
        }

        override fun all(): LiveData<List<CostHistory>> = live
    }

    private class FakeDatabase(
        private val dao: GroceryDao,
        private val historyDao: CostHistoryDao
    ) : GroceryDatabase() {
        override fun getGroceryDao(): GroceryDao = dao
        override fun costHistoryDao(): CostHistoryDao = historyDao
        override fun createOpenHelper(config: DatabaseConfiguration): SupportSQLiteOpenHelper =
            throw UnsupportedOperationException()
        override fun createInvalidationTracker(): InvalidationTracker =
            throw UnsupportedOperationException()
        override fun clearAllTables() = Unit
    }

    private val dao = FakeDao()
    private val historyDao = FakeHistoryDao()
    private val repo = GroceryRepository(FakeDatabase(dao, historyDao))

    @Test
    fun saveSnapshot_storesCurrentTotal_includingZeroForEmptyList() = runTest {
        assertEquals(DbResult.Success, repo.saveSnapshot(1000L))
        dao.totalNowValue = 250L
        repo.saveSnapshot(2000L)
        assertEquals(listOf(250L, 0L), repo.history().value?.map { it.total })
    }

    @Test
    fun history_isNewestFirst_andDeleteRemovesOne() = runTest {
        dao.totalNowValue = 10L
        repo.saveSnapshot(1000L)
        dao.totalNowValue = 20L
        repo.saveSnapshot(2000L)
        val newest = repo.history().value!!.first()
        assertEquals(20L, newest.total)
        assertEquals(DbResult.Success, repo.deleteSnapshot(newest))
        assertEquals(listOf(10L), repo.history().value?.map { it.total })
    }

    @Test
    fun snapshot_failures_mapToFailure() = runTest {
        historyDao.failure = RuntimeException("disk full")
        assertTrue(repo.saveSnapshot(1L) is DbResult.Failure)
        assertTrue(repo.deleteSnapshot(CostHistory(1L, 1L)) is DbResult.Failure)
    }

    @Test
    fun insert_addsItemToList() = runTest {
        repo.insert(GroceryItems("Milk", 2, 50))
        assertEquals(listOf("Milk"), repo.allGroceryItems().value?.map { it.itemName })
    }

    @Test
    fun delete_removesItemFromList() = runTest {
        val milk = GroceryItems("Milk", 2, 50)
        repo.insert(milk)
        repo.insert(GroceryItems("Eggs", 12, 80))
        repo.delete(milk)
        assertEquals(listOf("Eggs"), repo.allGroceryItems().value?.map { it.itemName })
    }

    @Test
    fun list_isEmptyInitially() {
        assertEquals(emptyList<GroceryItems>(), repo.allGroceryItems().value)
    }

    @Test
    fun insert_success_returnsSuccess() = runTest {
        assertEquals(DbResult.Success, repo.insert(GroceryItems("Milk", 2, 50)))
    }

    @Test
    fun insert_failure_mapsToFailure() = runTest {
        dao.failure = RuntimeException("disk full")
        assertTrue(repo.insert(GroceryItems("Milk", 2, 50)) is DbResult.Failure)
    }

    @Test
    fun delete_failure_mapsToFailure() = runTest {
        dao.failure = RuntimeException("boom")
        assertTrue(repo.delete(GroceryItems("Milk", 2, 50)) is DbResult.Failure)
    }

    @Test
    fun update_success_andMissingItem() = runTest {
        assertEquals(DbResult.Success, repo.update(GroceryItems("Milk", 2, 50)))
        dao.updateRows = 0
        assertTrue(repo.update(GroceryItems("Milk", 2, 50)) is DbResult.Failure)
    }

    @Test
    fun update_failure_mapsToFailure() = runTest {
        dao.failure = IllegalStateException("x")
        assertTrue(repo.update(GroceryItems("Milk", 2, 50)) is DbResult.Failure)
    }

    @Test
    fun update_failure_keepsPreviousValues() = runTest {
        val milk = GroceryItems("Milk", 2, 50)
        repo.insert(milk)
        dao.failure = RuntimeException("disk full")
        assertTrue(repo.update(GroceryItems("Milk", 9, 99)) is DbResult.Failure)
        assertEquals(2, repo.allGroceryItems().value?.single()?.itemQuantity)
    }

    @Test
    fun setPurchased_successAndMissing() = runTest {
        assertEquals(DbResult.Success, repo.setPurchased(1, true))
        dao.purchasedRows = 0
        assertTrue(repo.setPurchased(1, true) is DbResult.Failure)
    }

    @Test
    fun write_rethrowsCancellation() = runTest {
        dao.failure = CancellationException("cancelled")
        try {
            repo.insert(GroceryItems("Milk", 2, 50))
            fail("CancellationException must propagate")
        } catch (e: CancellationException) {
            // expected
        }
    }

    @Test
    fun items_escapesWildcardsAndPassesCategory() {
        repo.items(" 50%_off\\ ", "Dairy")
        assertEquals("50\\%\\_off\\\\", dao.lastQuery)
        assertEquals("Dairy", dao.lastCategory)
    }

    @Test
    fun totalAndRemaining_delegateToDao() {
        assertEquals(7L, repo.total().value)
        assertEquals(3L, repo.remaining().value)
    }
}
