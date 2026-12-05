package org.geeksforgeeks.grocery.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.geeksforgeeks.grocery.R
import org.geeksforgeeks.grocery.databinding.ActivityCostHistoryBinding
import org.geeksforgeeks.grocery.data.repo.GroceryDatabase
import org.geeksforgeeks.grocery.data.repo.GroceryRepository

/** Lists saved cost snapshots (newest first); each can be deleted. Works fully offline. */
class CostHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityCostHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = getString(R.string.cost_history_title)

        val factory = GroceryViewModelFactory(GroceryRepository(GroceryDatabase(this)))
        val viewModel = ViewModelProvider(this, factory)[GroceryViewModel::class.java]

        val adapter = CostHistoryAdapter(listOf()) { viewModel.deleteSnapshot(it) }
        val rv = binding.rvHistory
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
        val empty = binding.txtNoHistory

        viewModel.history.observe(this) {
            adapter.list = it
            adapter.notifyDataSetChanged()
            empty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    }
}
