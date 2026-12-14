package com.lee.miapkcls.executor.impl

import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.PackageExecutor

/**
 * 无线调试执行器占位。通道暂未启用，接口与代码位置已预留。
 * 启用时接入 libadb 本机 127.0.0.1 连接与配对授权，isReady 改为检测 adb 会话。
 *
 * @author AI-Generated
 */
class WirelessExecutor : PackageExecutor {

    override val channelName: String = "无线调试"

    override fun isReady(): Boolean = false

    override fun execute(command: String): ExecResult =
        ExecResult.failure("无线调试通道暂未启用")
}
