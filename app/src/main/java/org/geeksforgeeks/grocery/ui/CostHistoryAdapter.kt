package org.geeksforgeeks.grocery.ui

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.geeksforgeeks.grocery.R
import org.geeksforgeeks.grocery.data.local.CostHistory
import java.util.Date

class CostHistoryAdapter(
    var list: List<CostHistory>,
    private val onDelete: (CostHistory) -> Unit
) : RecyclerView.Adapter<CostHistoryAdapter.Holder>() {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val date: TextView = view.findViewById(R.id.txtSnapshotDate)
        val total: TextView = view.findViewById(R.id.txtSnapshotTotal)
        val delete: ImageButton = view.findViewById(R.id.ibDeleteSnapshot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_cost_history, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val h = list[position]
        val ctx = holder.itemView.context
        holder.date.text = DateFormat.getMediumDateFormat(ctx).format(Date(h.savedAt)) + " " +
            DateFormat.getTimeFormat(ctx).format(Date(h.savedAt))
        holder.total.text = ctx.getString(R.string.total_cost_label, h.total)
        holder.delete.setOnClickListener { onDelete(h) }
    }

    override fun getItemCount() = list.size
}
