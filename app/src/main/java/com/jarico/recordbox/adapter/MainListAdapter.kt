package com.jarico.recordbox.adapter

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jarico.recordbox.R
import com.jarico.recordbox.database.AppDatabaseHelper
import com.jarico.recordbox.model.MainListItem
import java.text.SimpleDateFormat
import java.util.Date

class MainListAdapter(
    private val onItemClick: (MainListItem) -> Unit,
    private val onDeleteClick: (MainListItem) -> Unit
) : RecyclerView.Adapter<MainListAdapter.ViewHolder>() {

    private val items = mutableListOf<MainListItem>()

    fun updateItems(newItems: List<MainListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_main_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)

        fun bind(item: MainListItem) {
            dateTextView.text = item.date
            itemView.setOnClickListener {
                onItemClick(item)
            }

            deleteButton.setOnClickListener {
                showDeleteConfirmationDialog(itemView.context, item)
            }
        }

        private fun showDeleteConfirmationDialog(context: android.content.Context, item: MainListItem) {
            AlertDialog.Builder(context)
                .setTitle("删除确认")
                .setMessage("确定要删除 ${item.date} 的记录吗？此操作将同时删除其下的所有子项目。")
                .setPositiveButton("删除") { _, _ ->
                    onDeleteClick(item)
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }
}