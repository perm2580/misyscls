package com.lee.miapkcls.executor

import com.lee.miapkcls.executor.impl.RootExecutor
import com.lee.miapkcls.executor.impl.ShizukuExecutor
import com.lee.miapkcls.executor.impl.WirelessExecutor

/**
 * 执行器提供者。集中管理三通道实例，业务层通过它取当前执行器。
 *
 * @author AI-Generated
 */
class ExecutorProvider {

    private val mShizuku = ShizukuExecutor()
    private val mRoot = RootExecutor()
    private val mWireless = WirelessExecutor()

    /** 全部通道实例，顺序与 [com.lee.miapkcls.data.model.PrivilegeChannel] 一致。 */
    val all: List<PackageExecutor> = listOf(mShizuku, mRoot, mWireless)

    private var mCurrentIndex: Int = 0

    /** 当前选中的通道索引。 */
    var currentIndex: Int
        get() = mCurrentIndex
        set(value) {
            mCurrentIndex = value.coerceIn(all.indices)
        }

    /** 当前执行器。 */
    fun current(): PackageExecutor = all[mCurrentIndex]

    /** Shizuku 执行器，供权限请求使用。 */
    fun shizuku(): ShizukuExecutor = mShizuku
}
