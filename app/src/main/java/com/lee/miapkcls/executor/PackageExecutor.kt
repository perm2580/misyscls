package com.lee.miapkcls.executor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 命令执行器统一接口。三个通道各自实现，业务层只依赖此接口。
 *
 * @author AI-Generated
 */
interface PackageExecutor {

    /** 通道显示名。 */
    val channelName: String

    /** 通道是否就绪。 */
    fun isReady(): Boolean

    /** 执行单条命令。 */
    fun execute(command: String): ExecResult

    /** 顺序执行多条命令，全部成功才返回成功。 */
    fun executeAll(commands: List<String>): ExecResult {
        val output = StringBuilder()
        for (cmd in commands) {
            val result = execute(cmd)
            output.append(result.stdout).append('\n')
            if (!result.isSuccess) {
                return ExecResult(
                    isSuccess = false,
                    stdout = output.toString(),
                    stderr = result.stderr,
                    exitCode = result.exitCode
                )
            }
        }
        return ExecResult.success(output.toString().trim())
    }

    /** 在 IO 线程执行单条命令，避免阻塞主线程。 */
    suspend fun executeOnIo(command: String): ExecResult =
        withContext(Dispatchers.IO) { execute(command) }

    /** 在 IO 线程顺序执行多条命令。 */
    suspend fun executeAllOnIo(commands: List<String>): ExecResult =
        withContext(Dispatchers.IO) { executeAll(commands) }
}
