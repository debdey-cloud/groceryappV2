package org.geeksforgeeks.grocery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.graphics.Paint
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import org.geeksforgeeks.grocery.databinding.ItemGroceryBinding
import org.geeksforgeeks.grocery.data.local.GroceryCategory
import org.geeksforgeeks.grocery.data.local.GroceryItems
import org.geeksforgeeks.grocery.ui.GroceryViewModel

class GroceryAdapter(
    private val viewModel: GroceryViewModel,
    private val onEdit: (GroceryItems) -> Unit
) :
    ListAdapter<GroceryItems, GroceryAdapter.GroceryViewHolder>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<GroceryItems>() {
            override fun areItemsTheSame(a: GroceryItems, b: GroceryItems) = a.id == b.id
            override fun areContentsTheSame(a: GroceryItems, b: GroceryItems) = a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroceryViewHolder {
        val b = ItemGroceryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GroceryViewHolder(b)
    }

    override fun onBindViewHolder(holder: GroceryViewHolder, position: Int) {
        val currentPosition = getItem(position)
        holder.txtItemName.text = currentPosition.itemName.lowercase()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

        holder.txtItemPrice.text = "Price: ₹${currentPosition.itemPrice}"
        holder.txtItemQuantity.text = "Quantity: ${currentPosition.itemQuantity}"
        Glide.with(holder.itemView.context)
            .load(GroceryCategory.imageFor(currentPosition.itemName, currentPosition.category))
            .into(holder.imgItemImage)

        holder.ibDelete.setOnClickListener {
            viewModel.delete(currentPosition)
        }

        // Purchased state: checkbox, strike-through and dimmed row
        holder.cbPurchased.setOnCheckedChangeListener(null)
        holder.cbPurchased.isChecked = currentPosition.purchased
        holder.cbPurchased.setOnCheckedChangeListener { _, _ -> viewModel.togglePurchased(currentPosition) }
        val flags = holder.txtItemName.paintFlags
        holder.txtItemName.paintFlags =
            if (currentPosition.purchased) flags or Paint.STRIKE_THRU_TEXT_FLAG
            else flags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        holder.itemView.alpha = if (currentPosition.purchased) 0.5f else 1f

        holder.ibEdit.setOnClickListener { onEdit(currentPosition) }

        // Total cost is shown in the screen header (DAO SUM), not per row
        holder.txtItemTotalCost.visibility = View.GONE
        holder.txtTotalCostTitle.visibility = View.GONE
    }

    // ViewHolder backed by View Binding
    inner class GroceryViewHolder(b: ItemGroceryBinding) : RecyclerView.ViewHolder(b.root) {
        val txtItemName: TextView = b.txtItemName
        val txtItemPrice: TextView = b.txtItemPrice
        val txtItemQuantity: TextView = b.txtItemQuantity
        val txtItemTotalCost: TextView = b.txtItemTotalCost
        val txtTotalCostTitle: TextView = b.txtTotalCostTitle
        val imgItemImage: ImageView = b.imgItemImage
        val ibDelete: ImageButton = b.ibDelete
        val cbPurchased: CheckBox = b.cbPurchased
        val ibEdit: ImageButton = b.ibEdit
    }
}
