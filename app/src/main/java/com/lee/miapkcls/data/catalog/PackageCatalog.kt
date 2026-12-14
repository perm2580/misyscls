package com.lee.miapkcls.data.catalog

import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.data.model.RiskLevel

/**
 * 应用清单，唯一数据源。增删应用只改此文件。
 *
 * @author AI-Generated
 */
object PackageCatalog {

    /** 核心系统包黑名单，禁止操作。 */
    val blacklist: Set<String> = setOf(
        "com.android.settings",
        "com.android.systemui",
        "android"
    )

    private val safeEntries = listOf(
        PackageEntry("com.miui.systemAdSolution", "广告中心 / MSA", RiskLevel.SAFE, "小米广告与统计服务"),
        PackageEntry("com.miui.personalassistant", "残废助理", RiskLevel.SAFE, "负一屏个人助理"),
        PackageEntry("com.miui.newhome", "内容中心", RiskLevel.SAFE, "浏览器内容推荐"),
        PackageEntry("com.miui.hybrid", "快应用框架", RiskLevel.SAFE, "快应用运行时"),
        PackageEntry("com.xiaomi.gamecenter.sdk.service", "游戏服务", RiskLevel.SAFE, "游戏中心 SDK 服务"),
        PackageEntry("com.xiaomi.migameservice", "游戏高能时刻", RiskLevel.SAFE, "游戏性能统计"),
        PackageEntry("com.android.stk", "SIM 卡服务", RiskLevel.SAFE, "STK 卡应用菜单"),
        PackageEntry("com.google.android.gms", "Play 服务", RiskLevel.SAFE, "Google Play 服务框架"),
        PackageEntry("com.xiaomi.macro", "自动连招", RiskLevel.SAFE, "游戏自动点击")
    )

    private val noticeEntries = listOf(
        PackageEntry(
            "com.miui.bugreport", "BUG 反馈", RiskLevel.NOTICE,
            "清理后会导致其他关联功能组件无效或崩溃"
        ),
        PackageEntry(
            "com.miui.miservice", "服务与反馈", RiskLevel.NOTICE,
            "清理后会导致其他关联功能组件无效或崩溃"
        ),
        PackageEntry(
            "com.xiaomi.ab", "小米商城插件", RiskLevel.NOTICE,
            "清理后会导致其他关联功能组件无效或崩溃"
        ),
        PackageEntry(
            "com.xiaomi.simactivate.service", "短信息激活程序", RiskLevel.NOTICE,
            "清理后会导致其他关联功能组件无效或崩溃"
        )
    )

    private val dangerEntries = listOf(
        PackageEntry(
            "com.android.updater", "小米系统升级", RiskLevel.DANGER,
            "有概率导致系统无法启动！注意备份！！！\n可能和系统DM检查有关！！！"
        ),
        PackageEntry(
            "com.miui.analytics", "广告分析", RiskLevel.DANGER,
            "有概率导致系统无法启动！注意备份！！！\n可能和系统DM检查有关！！！"
        ),
        PackageEntry(
            "com.xiaomi.joyose", "计步 / 热能管理", RiskLevel.DANGER,
            "有概率导致系统无法启动！注意备份！！！\n可能和系统DM检查有关！！！"
        )
    )

    /** 全部清单条目。 */
    val all: List<PackageEntry> = safeEntries + noticeEntries + dangerEntries

    /** 按风险等级取清单。 */
    fun byRisk(risk: RiskLevel): List<PackageEntry> = all.filter { it.risk == risk }

    /** 按包名精确查找。 */
    fun find(packageName: String): PackageEntry? = all.find { it.packageName == packageName }

    /** 是否在黑名单中。 */
    fun isBlacklisted(packageName: String): Boolean = packageName in blacklist
}
