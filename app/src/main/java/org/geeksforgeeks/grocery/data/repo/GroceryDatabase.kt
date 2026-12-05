package org.geeksforgeeks.grocery.data.repo

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import org.geeksforgeeks.grocery.data.local.CostHistory
import org.geeksforgeeks.grocery.data.local.CostHistoryDao
import org.geeksforgeeks.grocery.data.local.GroceryDao
import org.geeksforgeeks.grocery.data.local.GroceryItems

@Database(entities = [GroceryItems::class, CostHistory::class], version = 2, exportSchema = true)
abstract class GroceryDatabase : RoomDatabase() {

    abstract fun getGroceryDao(): GroceryDao
    abstract fun costHistoryDao(): CostHistoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE grocery_items ADD COLUMN category TEXT NOT NULL DEFAULT 'Other'")
                db.execSQL("ALTER TABLE grocery_items ADD COLUMN purchased INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_grocery_items_itemName ON grocery_items(itemName)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_grocery_items_category ON grocery_items(category)")
                db.execSQL("CREATE TABLE IF NOT EXISTS cost_history (id INTEGER PRIMARY KEY AUTOINCREMENT, savedAt INTEGER NOT NULL, total INTEGER NOT NULL)")
            }
        }

        @Volatile
        private var instance: GroceryDatabase? = null
        private val LOCK = Any()

        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: createDatabase(context).also {
                instance = it
            }
        }

        private fun createDatabase(context: Context) =
            Room.databaseBuilder(context.applicationContext, GroceryDatabase::class.java, "GroceryDatabase.db")
                .addMigrations(MIGRATION_1_2).build()
    }
}
