package com.lee.miapkcls.domain.usecase

import com.lee.miapkcls.data.catalog.PackageCatalog
import com.lee.miapkcls.data.model.PackageInfo
import com.lee.miapkcls.data.model.PackageState
import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.PackageExecutor
import com.lee.miapkcls.executor.command.CommandBuilder

/**
 * 扫描清单中包的当前状态。
 *
 * @property executor 当前执行器
 * @author AI-Generated
 */
class ScanPackagesUseCase(private val executor: PackageExecutor) {

    /** 扫描全部清单条目。 */
    suspend operator fun invoke(): List<PackageInfo> {
        if (!executor.isReady()) {
            return PackageCatalog.all.map { PackageInfo(it, PackageState.UNKNOWN) }
        }
        val installedResult = executor.executeOnIo(CommandBuilder.listSystem())
        val allResult = executor.executeOnIo(CommandBuilder.listSystemAll())
        val disabledResult = executor.executeOnIo(CommandBuilder.listDisabled())
        val installed = parsePackages(installedResult)
        val allSystem = parsePackages(allResult)
        val disabled = parsePackages(disabledResult)

        return PackageCatalog.all.map { entry ->
            val name = entry.packageName
            val state = when {
                name in disabled -> PackageState.DISABLED
                name in installed -> PackageState.INSTALLED
                name in allSystem -> PackageState.RESTORABLE
                else -> PackageState.NOT_FOUND
            }
            PackageInfo(entry, state)
        }
    }

    private fun parsePackages(result: ExecResult): Set<String> {
        if (!result.isSuccess) return emptySet()
        return result.stdout.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("package:") }
            .map { it.removePrefix("package:").trim() }
            .toSet()
    }
}
