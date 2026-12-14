package com.lee.miapkcls.domain

import com.lee.miapkcls.data.catalog.PackageCatalog
import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.data.model.RiskLevel

/**
 * 风险守卫，判断是否允许操作以及需要何种确认级别。
 *
 * @author AI-Generated
 */
object RiskGuard {

    /** 危险档强制等待秒数。 */
    const val DANGER_WAIT_SECONDS: Int = 3

    /** 校验结果。 */
    data class Verdict(
        val isAllowed: Boolean,
        val needConfirm: Boolean,
        val needWait: Boolean,
        val message: String
    )

    /** 校验单个条目。 */
    fun check(entry: PackageEntry): Verdict {
        if (PackageCatalog.isBlacklisted(entry.packageName)) {
            return Verdict(false, false, false, "核心系统包，禁止操作")
        }
        return when (entry.risk) {
            RiskLevel.SAFE -> Verdict(true, false, false, "")
            RiskLevel.NOTICE -> Verdict(
                true, true, false,
                "清理后会导致其他关联功能组件无效或崩溃"
            )
            RiskLevel.DANGER -> Verdict(
                true, true, true,
                "有概率导致系统无法启动！注意备份！！！"
            )
        }
    }

    /** 危险档副标题。 */
    fun dangerSubText(): String = "可能和系统DM检查有关！！！"
}
