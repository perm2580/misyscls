package com.lee.miapkcls.data.model

/**
 * 提权通道。
 *
 * @property label 显示名
 * @property isAvailable 当前是否可用
 * @author AI-Generated
 */
enum class PrivilegeChannel(val label: String, val isAvailable: Boolean) {
    SHIZUKU("Shizuku", true),
    ROOT("Root", false),
    WIRELESS("无线调试", false)
}
