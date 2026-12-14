package com.lee.miapkcls.data.model

/**
 * 包在安装空间的当前状态。
 *
 * @author AI-Generated
 */
enum class PackageState {
    /** 已安装且启用 */
    INSTALLED,

    /** 已被用户禁用 */
    DISABLED,

    /** 已按用户卸载，可恢复 */
    RESTORABLE,

    /** 设备上不存在 */
    NOT_FOUND,

    /** 状态未知 */
    UNKNOWN
}
