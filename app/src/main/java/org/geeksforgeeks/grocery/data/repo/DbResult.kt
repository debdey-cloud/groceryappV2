package org.geeksforgeeks.grocery.data.repo

import androidx.annotation.StringRes

/** Outcome of a repository write: either success or a failure carrying a user-facing message. */
sealed class DbResult {
    object Success : DbResult()
    data class Failure(@StringRes val messageRes: Int) : DbResult()
}
