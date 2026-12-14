package com.lee.miapkcls.domain.usecase

import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.data.model.PackageState
import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.PackageExecutor
import com.lee.miapkcls.executor.command.CommandBuilder

/**
 * 恢复应用，按当前状态自动选择恢复命令。
 *
 * @property executor 当前执行器
 * @author AI-Generated
 */
class RestorePackagesUseCase(private val executor: PackageExecutor) {

    /** 批量恢复。 */
    suspend operator fun invoke(items: List<Pair<PackageEntry, PackageState>>): List<ExecResult> {
        return items.map { (entry, state) ->
            val command = when (state) {
                PackageState.DISABLED -> CommandBuilder.restoreDisabled(entry.packageName)
                PackageState.RESTORABLE, PackageState.NOT_FOUND ->
                    CommandBuilder.restoreUninstalled(entry.packageName)
                else -> ""
            }
            if (command.isEmpty()) {
                ExecResult.failure("当前状态无需恢复：${entry.displayName}")
            } else {
                executor.executeOnIo(command).copy(command = command)
            }
        }
    }
}
