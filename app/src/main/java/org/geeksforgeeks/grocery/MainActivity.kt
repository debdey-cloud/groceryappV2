package org.geeksforgeeks.grocery

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import org.geeksforgeeks.grocery.databinding.ActivityMainBinding
import org.geeksforgeeks.grocery.data.local.GroceryCategory
import org.geeksforgeeks.grocery.data.repo.GroceryRepository
import org.geeksforgeeks.grocery.data.repo.GroceryDatabase
import org.geeksforgeeks.grocery.data.local.GroceryItems
import org.geeksforgeeks.grocery.ui.CostHistoryActivity
import org.geeksforgeeks.grocery.ui.DialogListener
import org.geeksforgeeks.grocery.ui.GroceryItemDialog
import org.geeksforgeeks.grocery.ui.GroceryViewModel
import org.geeksforgeeks.grocery.ui.GroceryViewModelFactory

class MainActivity : AppCompatActivity() {

    lateinit var viewModel: GroceryViewModel
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val groceryRepository = GroceryRepository(GroceryDatabase(this))
        val factory = GroceryViewModelFactory(groceryRepository)

        // Initialised View Model
        viewModel = ViewModelProvider(this, factory)[GroceryViewModel::class.java]
        val txtEmpty = binding.txtEmpty
        val groceryAdapter = GroceryAdapter(viewModel) { item ->
            GroceryItemDialog(this, object : DialogListener {
                override fun onAddButtonClicked(item: GroceryItems) {}
                override fun onEditButtonClicked(item: GroceryItems) {
                    viewModel.update(item)
                }
            }, item).show()
        }
        val rvList = binding.rvList
        rvList.layoutManager = LinearLayoutManager(this)
        rvList.adapter = groceryAdapter
        rvList.itemAnimator = androidx.recyclerview.widget.DefaultItemAnimator()

        // To display all items in recycler view
        val txtNoMatches = binding.txtNoMatches
        viewModel.items.observe(this) {
            groceryAdapter.submitList(it)
            val filtering = viewModel.query.isNotBlank() || viewModel.category != null
            txtEmpty.visibility = if (it.isEmpty() && !filtering) View.VISIBLE else View.GONE
            txtNoMatches.visibility = if (it.isEmpty() && filtering) View.VISIBLE else View.GONE
        }

        // Search field (restored from the ViewModel after rotation)
        val etSearch = binding.etSearch
        etSearch.setText(viewModel.query)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = viewModel.setQuery(s?.toString().orEmpty())
        })

        // Category filter chips: "All" plus each category
        val chipGroup = binding.chipGroup
        val labels = listOf<String?>(null) + GroceryCategory.values().map { it.label }
        labels.forEach { label ->
            val chip = Chip(this).apply {
                text = label ?: getString(R.string.filter_all)
                isCheckable = true
                id = View.generateViewId()
                tag = label
                isChecked = label == viewModel.category
            }
            chipGroup.addView(chip)
        }
        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) }
            viewModel.setCategory(chip?.tag as String?)
        }

        // Total comes from the DAO SUM query
        viewModel.total.observe(this) {
            binding.txtTotal.text = getString(R.string.total_cost_label, it)
        }

        viewModel.remaining.observe(this) {
            binding.txtRemaining.text = getString(R.string.remaining_cost_label, it)
        }

        // Show write failures as a message instead of crashing
        viewModel.error.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        binding.btnSaveSnapshot.setOnClickListener {
            viewModel.saveSnapshot()
            Toast.makeText(this, R.string.snapshot_saved, Toast.LENGTH_SHORT).show()
        }
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, CostHistoryActivity::class.java))
        }

        // on ClickListener on button to open dialog box
        binding.btnAdd.setOnClickListener {
            GroceryItemDialog(this, object : DialogListener {
                override fun onAddButtonClicked(item: GroceryItems) {
                    viewModel.insert(item)
                }
            }).show()
        }
    }
}