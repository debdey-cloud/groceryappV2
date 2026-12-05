package org.geeksforgeeks.grocery.ui

/** One-shot LiveData payload: content can be consumed only once (e.g. error messages). */
class Event<out T>(private val content: T) {
    private var handled = false

    /** Returns the content once, then null. */
    fun getContentIfNotHandled(): T? =
        if (handled) null else { handled = true; content }

    fun peekContent(): T = content
}
