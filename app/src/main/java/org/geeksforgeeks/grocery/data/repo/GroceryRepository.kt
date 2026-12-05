package org.geeksforgeeks.grocery.data.repo

import androidx.lifecycle.LiveData
import org.geeksforgeeks.grocery.R
import org.geeksforgeeks.grocery.data.local.CostHistory
import org.geeksforgeeks.grocery.data.local.GroceryItems
import kotlin.coroutines.cancellation.CancellationException

class GroceryRepository(private val db: GroceryDatabase) {

    /** Runs a write; maps any failure to [DbResult.Failure] but never swallows cancellation. */
    private suspend fun write(messageRes: Int, block: suspend () -> Unit): DbResult =
        try {
            block()
            DbResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DbResult.Failure(messageRes)
        }

    suspend fun insert(item: GroceryItems): DbResult =
        write(R.string.error_save_failed) { db.getGroceryDao().insert(item) }

    suspend fun update(item: GroceryItems): DbResult =
        write(R.string.error_update_failed) {
            if (db.getGroceryDao().update(item) == 0) error("item no longer exists")
        }

    suspend fun delete(item: GroceryItems): DbResult =
        write(R.string.error_delete_failed) { db.getGroceryDao().delete(item) }

    suspend fun setPurchased(id: Int, purchased: Boolean): DbResult =
        write(R.string.error_update_failed) {
            if (db.getGroceryDao().setPurchased(id, purchased) == 0) error("item no longer exists")
        }

    /** Saves the current list total (0 for an empty list) with the given timestamp. */
    suspend fun saveSnapshot(now: Long = System.currentTimeMillis()): DbResult =
        write(R.string.error_snapshot_failed) {
            val total = db.getGroceryDao().totalNow()
            db.costHistoryDao().insert(CostHistory(now, total))
        }

    suspend fun deleteSnapshot(h: CostHistory): DbResult =
        write(R.string.error_delete_failed) { db.costHistoryDao().delete(h) }

    /** Snapshots, newest first. */
    fun history(): LiveData<List<CostHistory>> = db.costHistoryDao().all()

    fun allGroceryItems() = db.getGroceryDao().getAllGroceryItems()

    /** Search by name (case-insensitive; `%`, `_`, `\` are literal) and optional category. */
    fun items(query: String, category: String?): LiveData<List<GroceryItems>> =
        db.getGroceryDao().search(escapeLike(query.trim()), category)

    fun total(): LiveData<Long> = db.getGroceryDao().total()

    fun remaining(): LiveData<Long> = db.getGroceryDao().remaining()

    private fun escapeLike(s: String) =
        s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
