package org.geeksforgeeks.grocery.ui

/** Pure input validation for the add/edit item form. Never throws. */
object ItemValidator {
    const val MAX_NAME_LENGTH = 100
    const val MAX_QUANTITY = 9_999
    const val MAX_PRICE = 9_999_999

    enum class Field { NAME, QUANTITY, PRICE }

    data class Result(
        val name: String,
        val quantity: Int?,
        val price: Int?,
        val errors: Set<Field>
    ) {
        val isValid: Boolean get() = errors.isEmpty()
    }

    fun validate(name: String?, qty: String?, price: String?): Result {
        val errors = mutableSetOf<Field>()
        val cleanName = name.orEmpty().trim()
        if (cleanName.isEmpty() || cleanName.length > MAX_NAME_LENGTH) errors.add(Field.NAME)

        val q = parsePositive(qty, MAX_QUANTITY)
        if (q == null) errors.add(Field.QUANTITY)
        val p = parsePositive(price, MAX_PRICE)
        if (p == null) errors.add(Field.PRICE)
        return Result(cleanName, q, p, errors)
    }

    /** Whole number in 1..max, or null (blank, non-numeric, zero, negative, overflow). */
    private fun parsePositive(text: String?, max: Int): Int? {
        val v = text.orEmpty().trim().toLongOrNull() ?: return null
        return if (v in 1..max.toLong()) v.toInt() else null
    }
}
