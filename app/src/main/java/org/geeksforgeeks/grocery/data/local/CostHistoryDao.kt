package org.geeksforgeeks.grocery.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CostHistoryDao {
    @Insert
    suspend fun insert(h: CostHistory)

    @Delete
    suspend fun delete(h: CostHistory)

    @Query("SELECT * FROM cost_history ORDER BY savedAt DESC")
    fun all(): LiveData<List<CostHistory>>
}
