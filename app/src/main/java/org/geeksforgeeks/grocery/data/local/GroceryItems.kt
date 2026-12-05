package org.geeksforgeeks.grocery.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Entity class: creates the grocery_items table.
@Entity(
    tableName = "grocery_items",
    indices = [Index(value = ["itemName"]), Index(value = ["category"])]
)
data class GroceryItems(

    @ColumnInfo(name = "itemName")
    var itemName: String,

    @ColumnInfo(name = "itemQuantity")
    var itemQuantity: Int,

    @ColumnInfo(name = "itemPrice")
    var itemPrice: Int,

    // One of GroceryCategory labels; 'Other' by default.
    @ColumnInfo(name = "category", defaultValue = "Other")
    var category: String = GroceryCategory.OTHER.label,

    @ColumnInfo(name = "purchased", defaultValue = "0")
    var purchased: Boolean = false
) {
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null
}
