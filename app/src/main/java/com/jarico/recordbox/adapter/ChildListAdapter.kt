package com.jarico.recordbox.adapter

import android.app.AlertDialog
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.jarico.recordbox.R
import com.jarico.recordbox.model.ChildItem
import android.graphics.BitmapFactory
import java.io.File

class ChildListAdapter(
    private val onCameraClick: (Int) -> Unit,
    private val onTextChanged: (Int) -> Unit,
    private val onDeleteClick: (Int) -> Unit,  // 新增删除回调
    private val updateItemInActivityList: (Int, ChildItem) -> Unit
) : RecyclerView.Adapter<ChildListAdapter.ViewHolder>() {

    private val items = mutableListOf<ChildItem>()

    fun updateItems(newItems: List<ChildItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_child_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val serialNumberTextView: TextView = itemView.findViewById(R.id.serialNumberTextView)
        private val titleEditText: EditText = itemView.findViewById(R.id.titleEditText)
        private val counterEditText: EditText = itemView.findViewById(R.id.counterEditText)
        private val incrementButton: Button = itemView.findViewById(R.id.incrementButton)
        private val decrementButton: Button = itemView.findViewById(R.id.decrementButton)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)  // 删除按钮
        private val cameraButton: ImageButton = itemView.findViewById(R.id.cameraButton)
        private val imageView: ImageView = itemView.findViewById(R.id.imageView)

        fun bind(item: ChildItem, position: Int) {
            serialNumberTextView.text = item.serialNumber.toString()
            titleEditText.setText(item.title)

            // 移除旧的文本监听器（如果有）
            titleEditText.removeTextChangedListener(titleTextWatcher)
            counterEditText.removeTextChangedListener(counterTextWatcher)

            // 设置计数器值
            counterEditText.setText(item.itemCount.toString())

            // 设置文本变化监听器
            titleEditText.addTextChangedListener(titleTextWatcher)
            counterEditText.addTextChangedListener(counterTextWatcher)

            // 计数器增加按钮点击事件
            incrementButton.setOnClickListener {
                var currentValue = counterEditText.text.toString().toIntOrNull() ?: 0
                currentValue++
                counterEditText.setText(currentValue.toString())
                val updatedItem = items[adapterPosition].copy(itemCount = currentValue)
                items[adapterPosition] = updatedItem
                updateItemInActivityList(adapterPosition, updatedItem)  // 同步到外部列表
                onTextChanged(adapterPosition) // 通知Activity保存更改
            }

            // 计数器减少按钮点击事件
            decrementButton.setOnClickListener {
                var currentValue = counterEditText.text.toString().toIntOrNull() ?: 0
                if (currentValue > 0) {
                    currentValue--
                    counterEditText.setText(currentValue.toString())
                    val updatedItem = items[adapterPosition].copy(itemCount = currentValue)
                    items[adapterPosition] = updatedItem
                    updateItemInActivityList(adapterPosition, updatedItem)  // 同步到外部列表
                    onTextChanged(adapterPosition) // 通知Activity保存更改
                }
            }

            // 删除按钮点击事件
            deleteButton.setOnClickListener {
                onDeleteClick(adapterPosition) // 通知Activity删除项目
            }

            // 相机按钮点击事件 - 始终显示
            cameraButton.visibility = View.VISIBLE
            cameraButton.setOnClickListener {
                onCameraClick(position)
            }

            // 显示图片
            if (item.imageUrl.isNotEmpty()) {
                val imageFile = File(item.imageUrl)
                if (imageFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
                    imageView.setImageBitmap(bitmap)
                    imageView.visibility = View.VISIBLE

                    // 设置图片点击监听器以实现放大功能
                    imageView.setOnClickListener {
                        showImageDialog(bitmap)
                    }
                } else {
                    imageView.visibility = View.GONE
                }
            } else {
                imageView.visibility = View.GONE
            }
        }

        // 文本监听器，用于实时更新数据
        private val titleTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val updatedItem = items[position].copy(title = s.toString())
                    items[position] = updatedItem
                    updateItemInActivityList(position, updatedItem)  // 同步到外部列表
                    onTextChanged(position) // 通知Activity保存更改
                }
            }
        }

        private val counterTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val count = s.toString().toIntOrNull() ?: 0
                    val updatedItem = items[position].copy(itemCount = count)
                    items[position] = updatedItem
                    updateItemInActivityList(position, updatedItem)  // 同步到外部列表
                    onTextChanged(position) // 通知Activity保存更改
                }
            }
        }

        // 显示图片对话框（用于放大）
        private fun showImageDialog(bitmap: android.graphics.Bitmap) {
            val dialogView = ImageView(itemView.context).apply {
                setImageBitmap(bitmap)
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                setPadding(16, 16, 16, 16)
            }

            AlertDialog.Builder(itemView.context)
                .setView(dialogView)
                .setTitle("查看图片")
                .setPositiveButton("关闭") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        // 更新数据的方法
        fun updateItem(position: Int, item: ChildItem) {
            items[position] = item
        }
    }
}