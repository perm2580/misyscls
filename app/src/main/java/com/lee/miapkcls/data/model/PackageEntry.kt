package com.lee.miapkcls.data.model

/**
 * 清单中的单个应用条目。
 *
 * @property packageName 安卓包名
 * @property displayName 中文显示名
 * @property risk 风险等级
 * @property note 说明文字
 * @author AI-Generated
 */
data class PackageEntry(
    val packageName: String,
    val displayName: String,
    val risk: RiskLevel,
    val note: String = ""
)
