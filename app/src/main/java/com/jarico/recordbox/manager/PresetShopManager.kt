package com.jarico.recordbox.manager

import com.jarico.recordbox.model.PresetShop

// 预设商店管理器
class PresetShopManager {

    // 默认预设商店列表
    private val defaultPresetShops = listOf(
        PresetShop(name = "test1", category = "社区团购")
    )

    // 获取默认预设商店列表
    fun getDefaultPresetShops(): List<PresetShop> {
        return defaultPresetShops
    }

    // 添加自定义预设商店
    fun addCustomPresetShop(name: String, category: String = ""): PresetShop {
        return PresetShop(name = name, category = category)
    }

    // 获取按类别分组的预设商店
    fun getPresetShopsGroupedByCategory(): Map<String, List<PresetShop>> {
        return defaultPresetShops.groupBy { it.category }
    }
}