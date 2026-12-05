package org.geeksforgeeks.grocery.ui

import org.geeksforgeeks.grocery.ui.ItemValidator.Field
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemValidatorTest {
    private fun errors(n: String?, q: String?, p: String?) = ItemValidator.validate(n, q, p).errors

    @Test fun valid_input_passes_and_trims() {
        val r = ItemValidator.validate("  Milk ", "2", "50")
        assertTrue(r.isValid)
        assertEquals("Milk", r.name)
        assertEquals(2, r.quantity)
        assertEquals(50, r.price)
    }

    @Test fun blank_name() = assertEquals(setOf(Field.NAME), errors("", "1", "1"))
    @Test fun spaces_only_name() = assertEquals(setOf(Field.NAME), errors("   ", "1", "1"))
    @Test fun null_inputs() = assertEquals(Field.values().toSet(), errors(null, null, null))
    @Test fun non_numeric() = assertEquals(setOf(Field.QUANTITY, Field.PRICE), errors("a", "abc", "1.5"))
    @Test fun zero() = assertEquals(setOf(Field.QUANTITY, Field.PRICE), errors("a", "0", "0"))
    @Test fun negative() = assertEquals(setOf(Field.QUANTITY, Field.PRICE), errors("a", "-1", "-5"))
    @Test fun overflow() = assertEquals(
        setOf(Field.QUANTITY, Field.PRICE), errors("a", "99999999999999999999", "10000000")
    )
    @Test fun quantity_limit() {
        assertTrue(ItemValidator.validate("a", "9999", "1").isValid)
        assertEquals(setOf(Field.QUANTITY), errors("a", "10000", "1"))
    }
    @Test fun price_limit() {
        assertTrue(ItemValidator.validate("a", "1", "9999999").isValid)
        assertEquals(setOf(Field.PRICE), errors("a", "1", "10000000"))
    }
    @Test fun emoji_name_is_valid() = assertTrue(ItemValidator.validate("🍎 Apple", "1", "1").isValid)
    @Test fun long_name() {
        assertTrue(ItemValidator.validate("a".repeat(100), "1", "1").isValid)
        assertEquals(setOf(Field.NAME), errors("a".repeat(101), "1", "1"))
    }
}
