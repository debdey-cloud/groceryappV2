package org.geeksforgeeks.grocery.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A saved snapshot of the list total. */
@Entity(tableName = "cost_history")
data class CostHistory(
    @ColumnInfo(name = "savedAt") val savedAt: Long,
    @ColumnInfo(name = "total") val total: Long
) {
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null
}
