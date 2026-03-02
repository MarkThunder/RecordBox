package com.jarico.recordbox.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jarico.recordbox.R
import com.jarico.recordbox.adapter.ChildListAdapter
import com.jarico.recordbox.database.AppDatabaseHelper
import com.jarico.recordbox.manager.PresetShopManager
import com.jarico.recordbox.model.ChildItem
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.FileOutputStream
import java.io.IOException

class ChildListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChildListAdapter
    private lateinit var fabAddItem: FloatingActionButton
    private lateinit var dbHelper: AppDatabaseHelper
    private val presetShopManager = PresetShopManager() // 预设商店管理器

    private var mainListId: Long = -1
    private var date: String = ""
    private val childItems = mutableListOf<ChildItem>()
    private val originalChildItems = mutableListOf<ChildItem>() // 保存原始数据用于搜索恢复
    private var selectedImagePosition = -1
    private var searchView: SearchView? = null

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
        private const val CAMERA_REQUEST_CODE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_child_list)

        dbHelper = AppDatabaseHelper(this)

        mainListId = intent.extras?.getLong("MAIN_LIST_ID") ?: -1
        date = intent.getStringExtra("DATE") ?: ""

        if (mainListId == -1L) {
            Toast.makeText(this, "无效的列表ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 设置Action Bar标题为传入的日期
        supportActionBar?.title = date
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        initViews()
        setupRecyclerView()
        setupFab()

        // 检查并添加默认预设商店（如果列表为空）
        loadDefaultShopsIfNeeded()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.search_menu, menu)

        val searchItem = menu.findItem(R.id.action_search)
        searchView = searchItem.actionView as SearchView

        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                performSearch(query)
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                performSearch(newText)
                return false
            }
        })

        return true
    }

    private fun performSearch(query: String?) {
        if (query.isNullOrBlank()) {
            // 如果搜索框为空，则显示所有原始数据
            adapter.updateItems(originalChildItems.toList())
        } else {
            // 根据查询内容过滤数据
            val filteredList = originalChildItems.filter { item ->
                item.title.contains(query, ignoreCase = true)
            }
            adapter.updateItems(filteredList)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> true
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.childRecyclerView)
        fabAddItem = findViewById(R.id.fabAddItem)
    }

    private fun setupRecyclerView() {
        adapter = ChildListAdapter({ position ->
            // 处理相机点击事件
            selectedImagePosition = position
            openCamera()
        }, { position ->
            // 处理文本变化事件，保存数据到数据库
            saveItemToDb(position)
        }, { position ->
            // 处理删除按钮点击事件，添加确认对话框
            showDeleteConfirmationDialog(position)
        }, { position, updatedItem ->
            // 同步更新ChildListActivity中的childItems列表
            if (position >= 0 && position < childItems.size) {
                childItems[position] = updatedItem
            }
        })

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // 加载数据
        loadData()
    }

    private fun setupFab() {
        fabAddItem.setOnClickListener {
            addChildItem()
        }
    }

    // 显示删除确认对话框
    private fun showDeleteConfirmationDialog(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("删除确认")
            .setMessage("确定要删除这个项目吗？")
            .setPositiveButton("删除") { _, _ ->
                deleteItem(position)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    // 检查并加载默认商店（如果列表为空）
    private fun loadDefaultShopsIfNeeded() {
        // 优先从 Java 类（PresetShopManager）中获取默认商店名称
        val existingItems = dbHelper.getChildItemsByMainListId(mainListId)

        if (existingItems.isEmpty()) {
            // 如果当前列表为空，使用来自PresetShopManager的预设商店
            val defaultShops = presetShopManager.getDefaultPresetShops()

            // 提取商店名称
            val shopNames = defaultShops.map { it.name }

            // 使用数据库方法添加预设商店，优先使用来自Java类的数据
            dbHelper.addCustomPresetShopsToMainList(mainListId, shopNames)

            loadData() // 重新加载数据以显示新增的预设商店
            Toast.makeText(this, "已加载默认商店", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addChildItem() {
        if (mainListId == -1L) {
            Toast.makeText(this, "无效的主列表ID", Toast.LENGTH_SHORT).show()
            return
        }

        val serialNumber = childItems.size + 1
        val newItem = ChildItem(
            id = 0, // 新项目ID将由数据库自动生成
            serialNumber = serialNumber,
            title = "",
            itemCount = 0,
            imageUrl = ""
        )

        val newRowId = dbHelper.insertChildItem(newItem, mainListId)
        if (newRowId != -1L) {
            // 重新加载数据以确保新项被包含
            loadData()
            recyclerView.scrollToPosition(childItems.size - 1)
        } else {
            Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show()
        }
    }

    // 删除指定位置的项目
    private fun deleteItem(position: Int) {
        if (position >= 0 && position < childItems.size) {
            val itemToDelete = childItems[position]
            val result = dbHelper.deleteChildItemById(itemToDelete.id)

            if (result > 0) {
                childItems.removeAt(position)
                originalChildItems.removeAt(position) // 同步更新原始数据
                adapter.updateItems(originalChildItems.toList())
                Toast.makeText(this, "项目已删除", Toast.LENGTH_SHORT).show()

                // 更新序列号
                updateSerialNumbers()
            } else {
                Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 更新所有项目的序列号
    private fun updateSerialNumbers() {
        for ((index, item) in originalChildItems.withIndex()) {
            val updatedItem = item.copy(serialNumber = index + 1)
            originalChildItems[index] = updatedItem

            // 更新数据库中的序列号
            dbHelper.updateChildItem(updatedItem)
        }

        // 刷新适配器
        adapter.updateItems(originalChildItems.toList())
    }

    private fun loadData() {
        // 从数据库获取数据
        childItems.clear()
        originalChildItems.clear()
        childItems.addAll(dbHelper.getChildItemsByMainListId(mainListId))
        originalChildItems.addAll(childItems) // 保存原始数据用于搜索
        adapter.updateItems(childItems)
    }

    // 保存单个项目到数据库
    fun saveItemToDb(position: Int): Boolean {
        if (position >= 0 && position < childItems.size) {
            val item = childItems[position]
            val rowsAffected = dbHelper.updateChildItem(item)  // 返回受影响的行数
            val success = rowsAffected > 0  // 当受影响行数大于0时认为成功

            if (success) {
//                Toast.makeText(this, "数据已保存", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show()
            }

            return success
        }
        return false
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        } else {
            dispatchTakePictureIntent()
        }
    }

    private fun dispatchTakePictureIntent() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            takePictureIntent.resolveActivity(packageManager)?.also {
                startActivityForResult(takePictureIntent, CAMERA_REQUEST_CODE)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CAMERA_PERMISSION_REQUEST_CODE -> {
                if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    dispatchTakePictureIntent()
                } else {
                    Toast.makeText(this, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show()
                }
                return
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as Bitmap?
            imageBitmap?.let { bitmap ->
                // 保存图片到内部存储
                val fileName = "image_${System.currentTimeMillis()}.jpg"
                val fileOutputStream: FileOutputStream
                try {
                    fileOutputStream = openFileOutput(fileName, MODE_PRIVATE)
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fileOutputStream)
                    fileOutputStream.close()

                    // 将图片路径存储到对应项
                    if (selectedImagePosition >= 0 && selectedImagePosition < childItems.size) {
                        val updatedItem = childItems[selectedImagePosition].copy(
                            imageUrl = "$filesDir/$fileName"
                        )

                        // 更新数据库
                        dbHelper.updateChildItem(updatedItem)

                        // 重新加载数据以确保更新
                        loadData()
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                    Toast.makeText(this, "保存图片失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onDestroy() {
        searchView?.setOnQueryTextListener(null)
        super.onDestroy()
    }
}