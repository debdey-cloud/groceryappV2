package org.geeksforgeeks.grocery.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.geeksforgeeks.grocery.data.local.CostHistory
import org.geeksforgeeks.grocery.data.local.GroceryItems
import org.geeksforgeeks.grocery.data.repo.DbResult
import org.geeksforgeeks.grocery.data.repo.GroceryRepository

class GroceryViewModel(private val repository: GroceryRepository) : ViewModel() {

    private val _error = MutableLiveData<Event<Int>>()

    /** One-shot user-facing error message resource ids. */
    val error: LiveData<Event<Int>> = _error

    private fun run(block: suspend () -> DbResult) {
        viewModelScope.launch {
            val result = block()
            if (result is DbResult.Failure) _error.value = Event(result.messageRes)
        }
    }

    fun insert(item: GroceryItems) = run { repository.insert(item) }

    fun update(item: GroceryItems) = run { repository.update(item) }

    fun delete(item: GroceryItems) = run { repository.delete(item) }

    fun togglePurchased(item: GroceryItems) {
        val id = item.id ?: return
        run { repository.setPurchased(id, !item.purchased) }
    }

    // Search/filter state lives in the ViewModel, so it survives rotation.
    private val _query = MutableLiveData("")
    private val _category = MutableLiveData<String?>(null)

    val query: String get() = _query.value.orEmpty()
    val category: String? get() = _category.value

    fun setQuery(q: String) { if (_query.value != q) _query.value = q }

    /** null = all categories. */
    fun setCategory(c: String?) { if (_category.value != c) _category.value = c }

    private val criteria = MediatorLiveData<Pair<String, String?>>().apply {
        fun update() { value = Pair(_query.value.orEmpty(), _category.value) }
        addSource(_query) { update() }
        addSource(_category) { update() }
    }

    /** Items matching the current query and category. */
    val items: LiveData<List<GroceryItems>> =
        criteria.switchMap { (q, c) -> repository.items(q, c) }

    val total: LiveData<Long> = repository.total()

    /** Sum of unpurchased items. */
    val remaining: LiveData<Long> = repository.remaining()

    fun saveSnapshot() = run { repository.saveSnapshot() }

    fun deleteSnapshot(h: CostHistory) = run { repository.deleteSnapshot(h) }

    val history: LiveData<List<CostHistory>> = repository.history()

    fun allGroceryItems() = repository.allGroceryItems()
}
