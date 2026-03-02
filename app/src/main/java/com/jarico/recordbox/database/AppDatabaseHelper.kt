package com.jarico.recordbox.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.jarico.recordbox.model.ChildItem
import com.jarico.recordbox.model.MainListItem

class AppDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "RecordBox.db"
        private const val DATABASE_VERSION = 2  // 更新版本号以支持数据库升级

        // 主列表表
        private const val TABLE_MAIN_LIST = "main_list"
        private const val COLUMN_ID = "id"
        private const val COLUMN_DATE = "date"

        // 子列表表
        private const val TABLE_CHILD_ITEMS = "child_items"
        private const val COLUMN_SERIAL_NUMBER = "serial_number"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_ITEM_COUNT = "item_count"
        private const val COLUMN_IMAGE_URL = "image_url"
        private const val COLUMN_MAIN_LIST_ID = "main_list_id"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // 创建主列表表
        val createMainListTable = """
            CREATE TABLE $TABLE_MAIN_LIST (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DATE TEXT NOT NULL
            )
        """.trimIndent()

        // 创建子列表表（移除了subtitle字段）
        val createChildItemsTable = """
            CREATE TABLE $TABLE_CHILD_ITEMS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_SERIAL_NUMBER INTEGER NOT NULL,
                $COLUMN_TITLE TEXT,
                $COLUMN_ITEM_COUNT INTEGER DEFAULT 0,
                $COLUMN_IMAGE_URL TEXT,
                $COLUMN_MAIN_LIST_ID INTEGER,
                FOREIGN KEY($COLUMN_MAIN_LIST_ID) REFERENCES $TABLE_MAIN_LIST($COLUMN_ID)
            )
        """.trimIndent()

        db?.execSQL(createMainListTable)
        db?.execSQL(createChildItemsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // 从版本1升级到版本2：移除subtitle字段
            // 创建新的表结构（不含subtitle字段）
            val createNewChildItemsTable = """
                CREATE TABLE new_$TABLE_CHILD_ITEMS (
                    $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_SERIAL_NUMBER INTEGER NOT NULL,
                    $COLUMN_TITLE TEXT,
                    $COLUMN_ITEM_COUNT INTEGER DEFAULT 0,
                    $COLUMN_IMAGE_URL TEXT,
                    $COLUMN_MAIN_LIST_ID INTEGER,
                    FOREIGN KEY($COLUMN_MAIN_LIST_ID) REFERENCES $TABLE_MAIN_LIST($COLUMN_ID)
                )
            """.trimIndent()

            db?.execSQL(createNewChildItemsTable)

            // 复制数据到新表（忽略subtitle字段）
            db?.execSQL("""
                INSERT INTO new_$TABLE_CHILD_ITEMS ($COLUMN_ID, $COLUMN_SERIAL_NUMBER, $COLUMN_TITLE, $COLUMN_ITEM_COUNT, $COLUMN_IMAGE_URL, $COLUMN_MAIN_LIST_ID)
                SELECT $COLUMN_ID, $COLUMN_SERIAL_NUMBER, $COLUMN_TITLE, $COLUMN_ITEM_COUNT, $COLUMN_IMAGE_URL, $COLUMN_MAIN_LIST_ID
                FROM $TABLE_CHILD_ITEMS
            """)

            // 删除旧表
            db?.execSQL("DROP TABLE $TABLE_CHILD_ITEMS")

            // 重命名新表
            db?.execSQL("ALTER TABLE new_$TABLE_CHILD_ITEMS RENAME TO $TABLE_CHILD_ITEMS")
        }
    }

    // 插入主列表项
    fun insertMainListItem(date: String): Long {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_DATE, date)
        }
        return db.insert(TABLE_MAIN_LIST, null, contentValues)
    }

    // 获取所有主列表项
    fun getAllMainListItems(): List<MainListItem> {
        val db = readableDatabase
        val cursor = db.query(TABLE_MAIN_LIST, null, null, null, null, null, "$COLUMN_DATE DESC")

        val mainListItems = mutableListOf<MainListItem>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))

                // 获取关联的子项目
                val childItems = getChildItemsByMainListId(id)

                mainListItems.add(MainListItem(id, date, childItems.toMutableList()))
            } while (cursor.moveToNext())
        }

        cursor.close()
        return mainListItems
    }

    // 根据主列表ID获取子项目
    fun getChildItemsByMainListId(mainListId: Long): List<ChildItem> {
        val db = readableDatabase
        val selection = "$COLUMN_MAIN_LIST_ID = ?"
        val selectionArgs = arrayOf(mainListId.toString())

        val cursor = db.query(TABLE_CHILD_ITEMS, null, selection, selectionArgs, null, null, "$COLUMN_SERIAL_NUMBER ASC")

        val childItems = mutableListOf<ChildItem>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val serialNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SERIAL_NUMBER))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                val itemCount = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ITEM_COUNT))
                val imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL))

                // 使用正确的参数顺序创建ChildItem对象（注意：已移除subtitle参数）
                childItems.add(ChildItem(id, serialNumber, title, itemCount, imageUrl))
            } while (cursor.moveToNext())
        }

        cursor.close()
        return childItems
    }

    // 插入子项目
    fun insertChildItem(childItem: ChildItem, mainListId: Long): Long {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_SERIAL_NUMBER, childItem.serialNumber)
            put(COLUMN_TITLE, childItem.title)
            // 移除subtitle字段
            put(COLUMN_ITEM_COUNT, childItem.itemCount)
            put(COLUMN_IMAGE_URL, childItem.imageUrl)
            put(COLUMN_MAIN_LIST_ID, mainListId)
        }
        return db.insert(TABLE_CHILD_ITEMS, null, contentValues)
    }

    // 更新子项目
    fun updateChildItem(childItem: ChildItem): Int {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_SERIAL_NUMBER, childItem.serialNumber)
            put(COLUMN_TITLE, childItem.title)
            // 移除subtitle字段
            put(COLUMN_ITEM_COUNT, childItem.itemCount)
            put(COLUMN_IMAGE_URL, childItem.imageUrl)
        }
        val selection = "$COLUMN_ID = ?"
        val selectionArgs = arrayOf(childItem.id.toString())
        return db.update(TABLE_CHILD_ITEMS, contentValues, selection, selectionArgs)
    }

    // 删除指定ID的子项目
    fun deleteChildItemById(id: Long): Int {
        val db = writableDatabase
        val selection = "$COLUMN_ID = ?"
        val selectionArgs = arrayOf(id.toString())
        return db.delete(TABLE_CHILD_ITEMS, selection, selectionArgs)
    }

    // 检查今天是否已经有子项目
    fun hasTodayChildItems(mainListId: Long): Boolean {
        val db = readableDatabase
        val selection = "$COLUMN_MAIN_LIST_ID = ?"
        val selectionArgs = arrayOf(mainListId.toString())

        val cursor = db.query(TABLE_CHILD_ITEMS, null, selection, selectionArgs, null, null, null)
        val count = cursor.count
        cursor.close()
        return count > 0
    }

    // 为指定主列表ID添加自定义预设商店（优先从Java类获取的列表）
    fun addCustomPresetShopsToMainList(mainListId: Long, presetShops: List<String>) {
        val db = writableDatabase
        for ((index, shopName) in presetShops.withIndex()) {
            val contentValues = ContentValues().apply {
                put(COLUMN_SERIAL_NUMBER, index + 1)
                put(COLUMN_TITLE, shopName)
                // 移除subtitle字段
                put(COLUMN_ITEM_COUNT, 0)
                put(COLUMN_IMAGE_URL, "")
                put(COLUMN_MAIN_LIST_ID, mainListId)
            }
            db.insert(TABLE_CHILD_ITEMS, null, contentValues)
        }
    }

    // 删除指定ID的主列表项及其关联的所有子项目
    fun deleteMainListItemById(id: Long): Int {
        val db = writableDatabase
        // 由于外键约束设置了ON DELETE CASCADE，删除主列表项会自动删除关联的子项目
        return db.delete(TABLE_MAIN_LIST, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }
}