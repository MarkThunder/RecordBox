package com.jarico.recordbox

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jarico.recordbox.R
import com.jarico.recordbox.activity.ChildListActivity
import com.jarico.recordbox.adapter.MainListAdapter
import com.jarico.recordbox.database.AppDatabaseHelper
import com.jarico.recordbox.model.MainListItem
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MainListAdapter
    private lateinit var fabAddDate: FloatingActionButton
    private lateinit var dbHelper: AppDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_list)

        dbHelper = AppDatabaseHelper(this)

        initViews()
        setupRecyclerView()
        setupFab()

        // 加载数据
        loadData()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.mainRecyclerView)
        fabAddDate = findViewById(R.id.fabAddDate)
    }

    private fun setupRecyclerView() {
        adapter = MainListAdapter({ mainListItem ->
            // 点击主列表项，跳转到子列表 - 使用新实现
            val intent = Intent(this, ChildListActivity::class.java)
            intent.putExtra("MAIN_LIST_ID", mainListItem.id)
            intent.putExtra("DATE", mainListItem.date)
            startActivity(intent)
        }, { mainListItem ->
            // 删除主列表项
            showDeleteConfirmationDialog(mainListItem)
        })

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupFab() {
        fabAddDate.setOnClickListener {
            addNewDate()
        }
    }

    private fun showDeleteConfirmationDialog(item: MainListItem) {
        AlertDialog.Builder(this)
            .setTitle("删除确认")
            .setMessage("确定要删除 ${item.date} 的记录吗？此操作将同时删除其下的所有子项目。")
            .setPositiveButton("删除") { _, _ ->
                deleteMainListItem(item)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun deleteMainListItem(item: MainListItem) {
        // 使用数据库辅助类删除主列表项及其关联的所有子项目
        val result = dbHelper.deleteMainListItemById(item.id)

        if (result > 0) {
            Toast.makeText(this, "已删除 ${item.date}", Toast.LENGTH_SHORT).show()
            loadData() // 重新加载数据
        } else {
            Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addNewDate() {
        // 获取当前日期
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = sdf.format(Date())

        // 检查是否已存在该日期
        val existingItems = dbHelper.getAllMainListItems()
        if (existingItems.any { it.date == currentDate }) {
            Toast.makeText(this, "今天已存在记录", Toast.LENGTH_SHORT).show()
            return
        }

        // 创建新的主列表项
        val newRowId = dbHelper.insertMainListItem(currentDate)
        if (newRowId != -1L) {
            Toast.makeText(this, "已添加 $currentDate", Toast.LENGTH_SHORT).show()
            loadData() // 重新加载数据
        } else {
            Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadData() {
        val items = dbHelper.getAllMainListItems()
        adapter.updateItems(items)
    }
}