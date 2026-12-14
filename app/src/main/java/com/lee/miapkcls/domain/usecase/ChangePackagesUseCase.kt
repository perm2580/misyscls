package com.lee.miapkcls.domain.usecase

import com.lee.miapkcls.data.model.OperationType
import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.PackageExecutor
import com.lee.miapkcls.executor.command.CommandBuilder

/**
 * 卸载或禁用应用。
 *
 * @property executor 当前执行器
 * @author AI-Generated
 */
class ChangePackagesUseCase(private val executor: PackageExecutor) {

    /** 执行批量操作。 */
    suspend operator fun invoke(
        entries: List<PackageEntry>,
        type: OperationType,
        clearDataOnDisable: Boolean
    ): List<ExecResult> {
        return entries.map { entry ->
            when (type) {
                OperationType.UNINSTALL -> {
                    val cmd = CommandBuilder.uninstall(entry.packageName)
                    executor.executeOnIo(cmd).copy(command = cmd)
                }
                OperationType.DISABLE -> {
                    val cmds = CommandBuilder.disableAndClear(entry.packageName, clearDataOnDisable)
                    executor.executeAllOnIo(cmds).copy(command = cmds.joinToString("; "))
                }
                else -> ExecResult.failure("不支持的操作类型")
            }
        }
    }
}
