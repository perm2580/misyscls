package com.lee.miapkcls.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lee.miapkcls.data.catalog.PackageCatalog
import com.lee.miapkcls.data.model.OperationLog
import com.lee.miapkcls.data.model.OperationType
import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.data.model.PackageInfo
import com.lee.miapkcls.data.model.PackageState
import com.lee.miapkcls.data.model.PrivilegeChannel
import com.lee.miapkcls.data.prefs.SettingsStore
import com.lee.miapkcls.data.repo.LogRepository
import com.lee.miapkcls.domain.SnapshotManager
import com.lee.miapkcls.domain.usecase.ChangePackagesUseCase
import com.lee.miapkcls.domain.usecase.DryRunUseCase
import com.lee.miapkcls.domain.usecase.RestorePackagesUseCase
import com.lee.miapkcls.domain.usecase.ScanPackagesUseCase
import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.ExecutorProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 主界面 ViewModel。
 *
 * @param application 应用实例
 * @author AI-Generated
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val mSettings = SettingsStore(application)
    private val mLogRepo = LogRepository()
    private val mExecutorProvider = ExecutorProvider()
    private val mSnapshot = SnapshotManager()

    private val mPackages = MutableStateFlow<List<PackageInfo>>(emptyList())
    val packages: StateFlow<List<PackageInfo>> = mPackages.asStateFlow()

    private val mSelected = MutableStateFlow<Set<String>>(emptySet())
    val selected: StateFlow<Set<String>> = mSelected.asStateFlow()

    private val mChannelIndex = MutableStateFlow(0)
    val channelIndex: StateFlow<Int> = mChannelIndex.asStateFlow()

    private val mThemeMode = MutableStateFlow(0)
    val themeMode: StateFlow<Int> = mThemeMode.asStateFlow()

    private val mConfirmBefore = MutableStateFlow(true)
    val confirmBefore: StateFlow<Boolean> = mConfirmBefore.asStateFlow()

    private val mClearDataOnDisable = MutableStateFlow(true)
    val clearDataOnDisable: StateFlow<Boolean> = mClearDataOnDisable.asStateFlow()

    private val mLogs = mLogRepo.logs
    val logs: StateFlow<List<OperationLog>> = mLogs

    private val mToast = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toast: SharedFlow<String> = mToast.asSharedFlow()

    private val mChannel = PrivilegeChannel.entries

    init {
        viewModelScope.launch {
            mThemeMode.value = mSettings.themeMode.first()
            mConfirmBefore.value = mSettings.confirmBeforeAction.first()
            mClearDataOnDisable.value = mSettings.clearDataOnDisable.first()
            mLogRepo.setMaxCount(mSettings.logMaxCount.first())
        }
        refresh()
    }

    /** 刷新扫描状态。 */
    fun refresh() {
        viewModelScope.launch {
            val useCase = ScanPackagesUseCase(currentExecutor())
            mPackages.value = useCase()
        }
    }

    /** 提权通道就绪后重新扫描清单状态。 */
    fun onPrivilegeReady() {
        refresh()
        mToast.tryEmit("权限就绪，已自动检测应用状态")
    }

    /** 切换勾选。 */
    fun toggleSelect(packageName: String) {
        val current = mSelected.value
        mSelected.value = if (packageName in current) current - packageName else current + packageName
    }

    /** 全选当前分类。 */
    fun selectAll(names: List<String>) {
        mSelected.value = names.toSet()
    }

    /** 清空勾选。 */
    fun clearSelection() {
        mSelected.value = emptySet()
    }

    /** 切换提权通道。 */
    fun setChannel(index: Int) {
        mChannelIndex.value = index.coerceIn(mChannel.indices)
        mExecutorProvider.currentIndex = mChannelIndex.value
        addLog("", "", OperationType.SCAN, "切换通道：${mChannel[mChannelIndex.value].label}", true)
        mToast.tryEmit("已切换通道：${mChannel[mChannelIndex.value].label}")
        refresh()
    }

    /** 是否已选中。 */
    fun isSelected(packageName: String): Boolean = packageName in mSelected.value

    /** 生成命令预览。 */
    fun previewCommand(type: OperationType): String {
        val entries = selectedEntries()
        return DryRunUseCase.preview(entries, type, mClearDataOnDisable.value)
    }

    /** 保存快照。 */
    fun takeSnapshot() {
        val items = mPackages.value.map { it.entry to it.state }
        mSnapshot.save(items)
    }

    /** 执行卸载或禁用。 */
    fun change(type: OperationType, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val entries = selectedEntries()
            if (entries.isEmpty()) {
                mToast.tryEmit("请先勾选应用")
                onResult(false)
                return@launch
            }
            takeSnapshot()
            val useCase = ChangePackagesUseCase(currentExecutor())
            val results = useCase(entries, type, mClearDataOnDisable.value)
            val success = results.all { it.isSuccess }
            results.forEachIndexed { idx, result ->
                val entry = entries[idx]
                addLog(entry.packageName, entry.displayName, type, result)
            }
            mToast.tryEmit(if (success) "${type.label}完成" else "${type.label}部分失败")
            clearSelection()
            refresh()
            onResult(success)
        }
    }

    /** 恢复选中项。 */
    fun restore(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val stateMap = mPackages.value.associateBy({ it.entry.packageName }, { it.state })
            val items = mSelected.value.mapNotNull { name ->
                PackageCatalog.find(name)?.let { it to (stateMap[name] ?: PackageState.NOT_FOUND) }
            }
            if (items.isEmpty()) {
                mToast.tryEmit("请先勾选应用")
                onResult(false)
                return@launch
            }
            val useCase = RestorePackagesUseCase(currentExecutor())
            val results = useCase(items)
            val success = results.all { it.isSuccess }
            results.forEachIndexed { idx, result ->
                val entry = items[idx].first
                addLog(entry.packageName, entry.displayName, OperationType.RESTORE, result)
            }
            mToast.tryEmit(if (success) "恢复完成" else "恢复部分失败")
            clearSelection()
            refresh()
            onResult(success)
        }
    }

    /** 一键回滚。 */
    fun rollback(onResult: (Boolean) -> Unit) {
        if (!mSnapshot.hasSnapshot()) {
            mToast.tryEmit("没有可回滚的快照")
            onResult(false)
            return
        }
        viewModelScope.launch {
            val targets = mSnapshot.rollbackTargets()
            val useCase = RestorePackagesUseCase(currentExecutor())
            val results = useCase(targets)
            val success = results.all { it.isSuccess }
            mToast.tryEmit(if (success) "回滚完成" else "回滚部分失败")
            refresh()
            onResult(success)
        }
    }

    /** 设置主题模式。 */
    fun setThemeMode(value: Int) {
        mThemeMode.value = value
        viewModelScope.launch { mSettings.setThemeMode(value) }
    }

    /** 设置确认开关。 */
    fun setConfirm(value: Boolean) {
        mConfirmBefore.value = value
        viewModelScope.launch { mSettings.setConfirmBeforeAction(value) }
    }

    /** 设置清数据开关。 */
    fun setClearData(value: Boolean) {
        mClearDataOnDisable.value = value
        viewModelScope.launch { mSettings.setClearDataOnDisable(value) }
    }

    /** 清空日志。 */
    fun clearLogs() {
        mLogRepo.clear()
    }

    private fun selectedEntries(): List<PackageEntry> =
        mSelected.value.mapNotNull { PackageCatalog.find(it) }

    private fun currentExecutor() = mExecutorProvider.current()

    private fun addLog(pkg: String, name: String, type: OperationType, result: ExecResult) {
        mLogRepo.add(
            OperationLog(
                timeMillis = System.currentTimeMillis(),
                packageName = pkg,
                displayName = name,
                type = type,
                channel = currentExecutor().channelName,
                isSuccess = result.isSuccess,
                detail = formatDetail(result)
            )
        )
    }

    /** 记录一条文本详情的日志（用于非命令类事件）。 */
    private fun addLog(pkg: String, name: String, type: OperationType, detail: String, success: Boolean) {
        mLogRepo.add(
            OperationLog(
                timeMillis = System.currentTimeMillis(),
                packageName = pkg,
                displayName = name,
                type = type,
                channel = currentExecutor().channelName,
                isSuccess = success,
                detail = detail
            )
        )
    }

    /** 把执行结果格式化为多行日志详情。 */
    private fun formatDetail(result: ExecResult): String {
        val lines = mutableListOf<String>()
        lines.add("退出码：${result.exitCode}")
        if (result.command.isNotEmpty()) {
            lines.add("命令：${result.command}")
        }
        if (result.stdout.isNotEmpty()) {
            lines.add("输出：${result.stdout}")
        }
        if (result.stderr.isNotEmpty()) {
            lines.add("错误：${result.stderr}")
        }
        return lines.joinToString("\n")
    }
}
