package com.jarico.recordbox.model

// 预设商店名称数据模型
data class PresetShop(
    val id: Long = 0L,
    val name: String = "",        // 商店名称
    val category: String = ""     // 商店类别（如：连锁超市、便利店等）
)