package org.geeksforgeeks.grocery.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.geeksforgeeks.grocery.data.repo.GroceryDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Verifies Migration(1,2) keeps existing rows and matches the exported v2 schema. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        GroceryDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    private fun migrateWithRows(count: Int) {
        helper.createDatabase(dbName, 1).apply {
            beginTransaction()
            try {
                for (i in 1..count) {
                    execSQL("INSERT INTO grocery_items (itemName, itemQuantity, itemPrice) VALUES ('item$i', $i, ${i * 2})")
                }
                setTransactionSuccessful()
            } finally {
                endTransaction()
            }
            close()
        }
        // validateDroppedTables = true checks the result against schemas/.../2.json
        val db = helper.runMigrationsAndValidate(dbName, 2, true, GroceryDatabase.MIGRATION_1_2)
        db.query("SELECT COUNT(*), MIN(category), MAX(purchased) FROM grocery_items").use {
            it.moveToFirst()
            assertEquals(count, it.getInt(0))
            if (count > 0) {
                assertEquals("Other", it.getString(1))
                assertEquals(0, it.getInt(2))
            }
        }
        db.query("SELECT COUNT(*) FROM cost_history").use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
    }

    @Test
    fun migrate1To2_emptyDatabase() = migrateWithRows(0)

    @Test
    fun migrate1To2_keeps1000Rows() = migrateWithRows(1000)
}
