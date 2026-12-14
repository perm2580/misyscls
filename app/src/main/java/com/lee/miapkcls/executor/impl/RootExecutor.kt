package com.lee.miapkcls.executor.impl

import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.PackageExecutor

/**
 * Root 执行器占位。通道暂未启用，接口与代码位置已预留。
 * 启用时在 execute 内接入 su / libsu，isReady 改为检测 UID 0。
 *
 * @author AI-Generated
 */
class RootExecutor : PackageExecutor {

    override val channelName: String = "Root"

    override fun isReady(): Boolean = false

    override fun execute(command: String): ExecResult =
        ExecResult.failure("Root 通道暂未启用")
}
