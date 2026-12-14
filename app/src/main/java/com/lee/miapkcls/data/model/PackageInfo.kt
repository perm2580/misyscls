package com.lee.miapkcls.data.model

/**
 * 扫描得到的包运行状态。
 *
 * @property entry 清单条目
 * @property state 当前状态
 * @property versionName 版本号
 * @property isSystem 是否为系统应用
 * @author AI-Generated
 */
data class PackageInfo(
    val entry: PackageEntry,
    val state: PackageState,
    val versionName: String? = null,
    val isSystem: Boolean = true
)
