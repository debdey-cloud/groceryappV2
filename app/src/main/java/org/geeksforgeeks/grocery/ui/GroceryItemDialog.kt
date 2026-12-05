package org.geeksforgeeks.grocery.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatDialog
import org.geeksforgeeks.grocery.data.local.GroceryCategory
import org.geeksforgeeks.grocery.data.local.GroceryItems
import org.geeksforgeeks.grocery.R
import org.geeksforgeeks.grocery.databinding.GrocerydialogBinding

class GroceryItemDialog(
    context: Context,
    private var dialogListener: DialogListener,
    private val editItem: GroceryItems? = null
) : AppCompatDialog(context) {
    private lateinit var etItemName : EditText
    private lateinit var etItemQuantity : EditText
    private lateinit var etItemPrice : EditText
    private lateinit var spCategory : Spinner
    private lateinit var tvSave : TextView
    private lateinit var tvCancel : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        val binding = GrocerydialogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        etItemName = binding.etItemName
        etItemQuantity = binding.etItemQuantity
        etItemPrice = binding.etItemPrice
        spCategory = binding.spCategory
        val categories = GroceryCategory.values()
        spCategory.adapter = ArrayAdapter(
            context, android.R.layout.simple_spinner_dropdown_item, categories.map { it.label }
        )
        spCategory.setSelection(GroceryCategory.fromLabel(editItem?.category).ordinal)
        tvSave = binding.tvSave
        tvCancel = binding.tvCancel

        if (editItem != null) {
            binding.tvTitle.text = context.getString(R.string.edit_item)
            etItemName.setText(editItem.itemName)
            etItemQuantity.setText(editItem.itemQuantity.toString())
            etItemPrice.setText(editItem.itemPrice.toString())
        }

        // Validate input; on error keep the form open and show per-field errors
        tvSave.setOnClickListener {
            val r = ItemValidator.validate(
                etItemName.text?.toString(),
                etItemQuantity.text?.toString(),
                etItemPrice.text?.toString()
            )
            etItemName.error = if (ItemValidator.Field.NAME in r.errors)
                context.getString(R.string.error_invalid_name) else null
            etItemQuantity.error = if (ItemValidator.Field.QUANTITY in r.errors)
                context.getString(R.string.error_invalid_quantity) else null
            etItemPrice.error = if (ItemValidator.Field.PRICE in r.errors)
                context.getString(R.string.error_invalid_price) else null
            if (!r.isValid) return@setOnClickListener

            tvSave.isEnabled = false // prevent double submit while the write is in flight
            if (editItem != null) {
                val updated = GroceryItems(r.name, r.quantity!!, r.price!!, selectedCategory(), editItem.purchased)
                updated.id = editItem.id
                dialogListener.onEditButtonClicked(updated)
            } else {
                dialogListener.onAddButtonClicked(GroceryItems(r.name, r.quantity!!, r.price!!, selectedCategory()))
            }
            dismiss()
        }

        // On click listener on cancel text to close dialog box
        tvCancel.setOnClickListener {
            cancel()
        }
    }

    private fun selectedCategory(): String =
        GroceryCategory.values()[spCategory.selectedItemPosition.coerceAtLeast(0)].label
}
