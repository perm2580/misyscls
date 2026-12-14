package com.lee.miapkcls.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 更多页：设置与关于。
 *
 * @param themeMode 主题模式
 * @param confirmBefore 二次确认开关
 * @param clearData 清数据开关
 * @param channelNames 通道名称列表
 * @param channelIndex 当前通道索引
 * @param onTheme 主题变更
 * @param onConfirm 确认开关变更
 * @param onClearData 清数据开关变更
 * @param onChannel 通道变更
 * @param onClearLogs 清除日志
 * @author AI-Generated
 */
@Composable
fun MoreScreen(
    themeMode: Int,
    confirmBefore: Boolean,
    clearData: Boolean,
    channelNames: List<String>,
    channelIndex: Int,
    onTheme: (Int) -> Unit,
    onConfirm: (Boolean) -> Unit,
    onClearData: (Boolean) -> Unit,
    onChannel: (Int) -> Unit,
    onClearLogs: () -> Unit
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SectionTitle("常规")
        SettingRow("主题模式", themeLabel(themeMode)) { showThemeDialog = true }
        SettingRow("默认提权通道", channelNames.getOrNull(channelIndex) ?: "-") {
            val next = (channelIndex + 1) % channelNames.size
            onChannel(next)
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        SectionTitle("操作")
        SwitchRow("操作前二次确认", confirmBefore, onConfirm)
        SwitchRow("禁用时清空数据", clearData, onClearData)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        SectionTitle("日志")
        SettingRow("清除全部日志", "") { onClearLogs() }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        SectionTitle("关于")
        SettingRow("版本", "1.261213.1") {}
        SettingRow("关于本应用", "") { showAbout = true }
    }

    if (showThemeDialog) {
        ThemeDialog(themeMode, onTheme) { showThemeDialog = false }
    }
    if (showAbout) {
        AboutDialog { showAbout = false }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun themeLabel(mode: Int): String = when (mode) {
    1 -> "浅色"
    2 -> "深色"
    else -> "跟随系统"
}

@Composable
private fun ThemeDialog(current: Int, onTheme: (Int) -> Unit, onDismiss: () -> Unit) {
    val items = listOf("跟随系统", "浅色", "深色")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择主题") },
        text = {
            Column {
                items.forEachIndexed { index, label ->
                    Text(
                        "${if (current == index) "● " else ""}$label",
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                onTheme(index)
                                onDismiss()
                            }
                            .padding(vertical = 12.dp)
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("关于") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("小米系统程序清理", fontWeight = FontWeight.Bold)
                Text("版本 1.261213.1", style = MaterialTheme.typography.bodySmall)
                Text(
                    "本工具用于清理/禁用小米系统中的遥测与冗余组件。危险操作可能导致系统异常，请谨慎使用并提前备份。",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } }
    )
}
