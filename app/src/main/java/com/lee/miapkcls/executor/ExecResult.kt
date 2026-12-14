package com.lee.miapkcls.executor

/**
 * 命令执行结果。
 *
 * @property isSuccess 是否成功
 * @property stdout 标准输出
 * @property stderr 错误输出
 * @property exitCode 退出码
 * @property command 实际执行的命令原文
 * @author AI-Generated
 */
data class ExecResult(
    val isSuccess: Boolean,
    val stdout: String = "",
    val stderr: String = "",
    val exitCode: Int = -1,
    val command: String = ""
) {
    companion object {
        fun success(stdout: String): ExecResult =
            ExecResult(isSuccess = true, stdout = stdout, exitCode = 0)

        fun failure(message: String, exitCode: Int = -1): ExecResult =
            ExecResult(isSuccess = false, stderr = message, exitCode = exitCode)
    }
}
