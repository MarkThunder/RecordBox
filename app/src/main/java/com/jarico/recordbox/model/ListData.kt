package com.jarico.recordbox.model

// 主列表的数据模型
data class MainListItem(
    val id: Long = 0L,
    val date: String = "",
    val childItems: MutableList<ChildItem> = mutableListOf()
)

// 子列表的数据模型
data class ChildItem(
    val id: Long = 0L,
    val serialNumber: Int = 0,
    var title: String = "",
    var itemCount: Int = 0,
    var imageUrl: String = ""
)