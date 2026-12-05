package org.geeksforgeeks.grocery.data.local

import androidx.annotation.DrawableRes
import org.geeksforgeeks.grocery.R

/** Fixed list of grocery categories; each maps to a default image. */
enum class GroceryCategory(val label: String, @DrawableRes val imageRes: Int) {
    FRUITS("Fruits", R.drawable.apple),
    VEGETABLES("Vegetables", R.drawable.vegetables),
    DAIRY("Dairy", R.drawable.vegetables),
    BAKERY("Bakery", R.drawable.vegetables),
    MEAT("Meat", R.drawable.vegetables),
    BEVERAGES("Beverages", R.drawable.vegetables),
    SNACKS("Snacks", R.drawable.vegetables),
    HOUSEHOLD("Household", R.drawable.vegetables),
    OTHER("Other", R.drawable.vegetables);

    companion object {
        /** Predefined images by item name; falls back to the category image, then a default. */
        private val NAME_IMAGES = mapOf(
            "banana" to R.drawable.banana,
            "kiwi" to R.drawable.kiwi,
            "apple" to R.drawable.apple,
            "orange" to R.drawable.orange,
            "potato" to R.drawable.potato
        )

        @DrawableRes
        fun imageFor(name: String, category: String?): Int =
            NAME_IMAGES[name.trim().lowercase()] ?: fromLabel(category).imageRes

        /** Resolves a stored label; unknown values fall back to Other. */
        fun fromLabel(label: String?): GroceryCategory =
            values().firstOrNull { it.label == label } ?: OTHER
    }
}
