package com.lee.miapkcls.domain.usecase

import com.lee.miapkcls.data.model.OperationType
import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.executor.command.CommandBuilder

/**
 * 生成操作命令预览，不实际执行。
 *
 * @author AI-Generated
 */
object DryRunUseCase {

    /** 生成待执行命令文本。 */
    fun preview(
        entries: List<PackageEntry>,
        type: OperationType,
        clearDataOnDisable: Boolean
    ): String {
        val lines = entries.flatMap { entry ->
            when (type) {
                OperationType.UNINSTALL -> listOf(CommandBuilder.uninstall(entry.packageName))
                OperationType.DISABLE ->
                    CommandBuilder.disableAndClear(entry.packageName, clearDataOnDisable)
                OperationType.RESTORE -> listOf(CommandBuilder.restoreUninstalled(entry.packageName))
                OperationType.SCAN -> emptyList()
            }
        }
        return lines.joinToString("\n")
    }
}
