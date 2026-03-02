package com.jarico.recordbox.manager

import com.jarico.recordbox.model.PresetShop

// 预设商店管理器
class PresetShopManager {

    // 默认预设商店列表
    private val defaultPresetShops = listOf(
        PresetShop(name = "test1", category = "社区团购"),
//        PresetShop(name = "光华商行七甲坪店", category = "社区团购"),
//        PresetShop(name = "秀兰兴盛优选店", category = "社区团购"),
//        PresetShop(name = "兴盛优选家鑫店", category = "社区团购"),
//        PresetShop(name = "蚕忙家波食杂便利店", category = "便利店"),
//        PresetShop(name = "华山商行", category = "食杂店"),
//        PresetShop(name = "佐红商店", category = "便利店"),
//        PresetShop(name = "燕子兴盛优选", category = "社区团购"),
//        PresetShop(name = "兴盛优选杉杉店", category = "社区团购"),
//        PresetShop(name = "福利来兴盛优选店", category = "社区团购"),
//        PresetShop(name = "梨树村卫生室宋怡姣兴盛优选店", category = "社区团购"),
//        PresetShop(name = "全月娥麻将馆", category = "其他"),
//        PresetShop(name = "兴盛优选蚕忙辉煌百货店", category = "百货店"),
//        PresetShop(name = "海英绿色生活馆", category = "生活馆"),
//        PresetShop(name = "兴盛优选清勇冷库提货点", category = "提货点"),
//        PresetShop(name = "蚕忙英英兴盛优选", category = "社区团购"),
//        PresetShop(name = "姜桂商行", category = "食杂店"),
//        PresetShop(name = "兴盛优选唐玉", category = "社区团购"),
//        PresetShop(name = "邓人平兴盛优选店", category = "社区团购"),
//        PresetShop(name = "马颈水库堤海霞兴盛优选", category = "社区团购"),
//        PresetShop(name = "丛林坪张家垭兴盛优选", category = "社区团购"),
//        PresetShop(name = "兴盛优选马颈村姜家岗组7号", category = "社区团购"),
//        PresetShop(name = "三星村兴盛优选", category = "社区团购"),
//        PresetShop(name = "小茸兴盛优选", category = "社区团购"),
//        PresetShop(name = "七甲坪镇蚕忙黄岩坝村艳丽兴盛优选", category = "社区团购"),
//        PresetShop(name = "七甲坪镇黄岩坝村樟木坪组刘满娥兴盛优选", category = "社区团购"),
//        PresetShop(name = "黄岩坝伍家桥小芹兴盛优选", category = "社区团购"),
//        PresetShop(name = "世双兴盛优选", category = "社区团购"),
//        PresetShop(name = "兴盛优选冬节店", category = "社区团购"),
//        PresetShop(name = "垭头迎春兴盛优选", category = "社区团购"),
//        PresetShop(name = "狮子溪张绍红兴盛优选店", category = "社区团购"),
//        PresetShop(name = "兴盛优选张家边组大桥头店", category = "社区团购"),
//        PresetShop(name = "桃源县牛车河镇大庄坪村马家坪组桥头便利店", category = "便利店"),
//        PresetShop(name = "桃源县牛车河乡春浓商行", category = "食杂店"),
//        PresetShop(name = "桃源县牛车河镇汤老五商店", category = "食杂店"),
//        PresetShop(name = "杨益霞餐馆", category = "餐饮"),
//        PresetShop(name = "跃进综合商店", category = "综合商店"),
//        PresetShop(name = "兴盛优选毛公坝泽珍商店自提店", category = "社区团购"),
//        PresetShop(name = "牛车河镇席管家", category = "服务点"),
//        PresetShop(name = "牛车河中国联通营业厅", category = "服务点"),
//        PresetShop(name = "桃源县牛车河道凤批发部", category = "批发部"),
//        PresetShop(name = "牛车河红中美发店", category = "服务点"),
//        PresetShop(name = "桃源县牛车河乡先桃商店", category = "食杂店"),
//        PresetShop(name = "桃源县牛车河乡超进电器", category = "电器店"),
//        PresetShop(name = "桃源县牛车河品成商店", category = "食杂店"),
//        PresetShop(name = "艳子兴盛优选", category = "社区团购"),
//        PresetShop(name = "牛车河佳鑫宾馆旁远琼兴盛优选提货点", category = "提货点"),
//        PresetShop(name = "华菊商店", category = "食杂店"),
//        PresetShop(name = "霞儿商店", category = "食杂店"),
//        PresetShop(name = "兴盛优选牛车河托管", category = "社区团购"),
//        PresetShop(name = "华平商店", category = "食杂店"),
//        PresetShop(name = "火车站惠云商店牛车河镇兴盛优选", category = "社区团购"),
//        PresetShop(name = "兴盛优选丁家坪商店", category = "社区团购"),
//        PresetShop(name = "高开军兴盛优选店", category = "社区团购")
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