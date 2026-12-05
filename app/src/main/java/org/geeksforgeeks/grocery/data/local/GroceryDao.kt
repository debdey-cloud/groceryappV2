package org.geeksforgeeks.grocery.data.local

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface GroceryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GroceryItems)

    @Delete
    suspend fun delete(item: GroceryItems)

    /** Returns rows changed (0 = the item no longer exists). */
    @Update
    suspend fun update(item: GroceryItems): Int

    @Query("SELECT * FROM grocery_items")
    fun getAllGroceryItems(): LiveData<List<GroceryItems>>

    /**
     * Case-insensitive name search with optional category filter.
     * [query] is a LIKE pattern already escaped with '\' (see repository); empty matches all.
     */
    @Query(
        "SELECT * FROM grocery_items WHERE itemName LIKE '%' || :query || '%' ESCAPE '\\' " +
            "AND (:category IS NULL OR category = :category) ORDER BY itemName COLLATE NOCASE"
    )
    fun search(query: String, category: String?): LiveData<List<GroceryItems>>

    /** Returns rows changed. */
    @Query("UPDATE grocery_items SET purchased = :purchased WHERE id = :id")
    suspend fun setPurchased(id: Int, purchased: Boolean): Int

    @Query("SELECT COALESCE(SUM(itemQuantity * itemPrice), 0) FROM grocery_items")
    fun total(): LiveData<Long>

    /** One-shot total, used when saving a cost snapshot. */
    @Query("SELECT COALESCE(SUM(itemQuantity * itemPrice), 0) FROM grocery_items")
    suspend fun totalNow(): Long

    @Query("SELECT COALESCE(SUM(itemQuantity * itemPrice), 0) FROM grocery_items WHERE purchased = 0")
    fun remaining(): LiveData<Long>
}
