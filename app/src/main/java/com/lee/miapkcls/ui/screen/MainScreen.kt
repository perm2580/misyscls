package com.lee.miapkcls.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lee.miapkcls.R
import com.lee.miapkcls.data.model.OperationType
import com.lee.miapkcls.data.model.PackageInfo
import com.lee.miapkcls.data.model.RiskLevel
import com.lee.miapkcls.ui.components.ConfirmDialog
import com.lee.miapkcls.ui.viewmodel.MainViewModel

private const val TAB_SAFE = 0
private const val TAB_NOTICE = 1
private const val TAB_DANGER = 2
private const val TAB_LOG = 3
private const val TAB_MORE = 4

/**
 * 主界面。
 *
 * @param vm 主 ViewModel
 * @author AI-Generated
 */
@Composable
fun MainScreen(vm: MainViewModel) {
    val packages by vm.packages.collectAsState()
    val selected by vm.selected.collectAsState()
    val channelIndex by vm.channelIndex.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val confirmBefore by vm.confirmBefore.collectAsState()
    val clearData by vm.clearDataOnDisable.collectAsState()
    val logs by vm.logs.collectAsState()

    var currentTab by remember { mutableStateOf(TAB_SAFE) }
    var toastText by remember { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.toast.collect { msg ->
            toastText = msg
            snackbar.showSnackbar(msg)
        }
    }

    val tabTitles = listOf("安全", "注意", "危险", "日志", "更多")
    val tabIcons = listOf(
        R.drawable.ic_tab_safe,
        R.drawable.ic_tab_notice,
        R.drawable.ic_tab_danger,
        R.drawable.ic_tab_log,
        R.drawable.ic_tab_more
    )
    val channelNames = listOf("Shizuku", "Root", "无线调试")

    var pendingAction by remember { mutableStateOf<OperationType?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
            ) {
                tabTitles.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = { currentTab = index },
                        icon = {
                            Icon(
                                painter = painterResource(tabIcons[index]),
                                contentDescription = title,
                                tint = if (currentTab == index)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = { Text(title, fontSize = 13.sp) },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Header(currentTab, channelNames.getOrNull(channelIndex) ?: "-")

            Box(Modifier.weight(1f)) {
                when (currentTab) {
                    TAB_SAFE -> ListTab(packages, selected, RiskLevel.SAFE, vm)
                    TAB_NOTICE -> ListTab(packages, selected, RiskLevel.NOTICE, vm)
                    TAB_DANGER -> ListTab(packages, selected, RiskLevel.DANGER, vm)
                    TAB_LOG -> LogScreen(logs)
                    TAB_MORE -> MoreScreen(
                        themeMode, confirmBefore, clearData, channelNames, channelIndex,
                        { vm.setThemeMode(it) },
                        { vm.setConfirm(it) },
                        { vm.setClearData(it) },
                        { vm.setChannel(it) },
                        { vm.clearLogs() }
                    )
                }
            }

            if (currentTab <= TAB_DANGER) {
                FloatingActions(
                    selectedCount = selected.size,
                    onUninstall = { pendingAction = OperationType.UNINSTALL },
                    onDisable = { pendingAction = OperationType.DISABLE },
                    onRestore = { vm.restore { } },
                    onRollback = { vm.rollback { } }
                )
            }
        }
    }

    pendingAction?.let { action ->
        val selectedEntries = packages.filter { it.entry.packageName in selected }
        val maxRisk = highestRisk(selectedEntries)
        ConfirmDialog(
            risk = maxRisk,
            type = action,
            commandPreview = vm.previewCommand(action),
            needConfirm = confirmBefore || maxRisk != RiskLevel.SAFE,
            onConfirm = {
                vm.change(action) { }
                pendingAction = null
            },
            onDismiss = { pendingAction = null }
        )
    }
}

@Composable
private fun Header(tab: Int, channel: String) {
    val title = when (tab) {
        TAB_SAFE -> "安全"
        TAB_NOTICE -> "注意"
        TAB_DANGER -> "危险"
        TAB_LOG -> "日志"
        else -> "更多"
    }
    Box(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF6750A4), Color(0xFF8B5CF6))
                )
            )
            .padding(16.dp)
    ) {
        Column {
            Text("小米系统程序清理", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("当前：$title  ·  通道：$channel", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ListTab(
    packages: List<PackageInfo>,
    selected: Set<String>,
    risk: RiskLevel,
    vm: MainViewModel
) {
    val filtered = packages.filter { it.entry.risk == risk }
    val names = filtered.map { it.entry.packageName }
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${risk.label} · ${filtered.size} 项", fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                "全选",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { vm.selectAll(names) }
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "取消",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { vm.clearSelection() }
            )
        }
        PackageListScreen(filtered, selected) { vm.toggleSelect(it) }
    }
}

@Composable
private fun FloatingActions(
    selectedCount: Int,
    onUninstall: () -> Unit,
    onDisable: () -> Unit,
    onRestore: () -> Unit,
    onRollback: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            "已选 $selectedCount 项",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionButton("卸载", MaterialTheme.colorScheme.error, Modifier.weight(1f), onUninstall)
            ActionButton("禁用", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f), onDisable)
            ActionButton("恢复", MaterialTheme.colorScheme.primary, Modifier.weight(1f), onRestore)
            ActionButton("回滚", MaterialTheme.colorScheme.secondary, Modifier.weight(1f), onRollback)
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

private fun highestRisk(items: List<PackageInfo>): RiskLevel {
    return when {
        items.any { it.entry.risk == RiskLevel.DANGER } -> RiskLevel.DANGER
        items.any { it.entry.risk == RiskLevel.NOTICE } -> RiskLevel.NOTICE
        else -> RiskLevel.SAFE
    }
}
