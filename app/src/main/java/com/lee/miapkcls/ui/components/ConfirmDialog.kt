package com.lee.miapkcls.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lee.miapkcls.data.model.OperationType
import com.lee.miapkcls.data.model.RiskLevel
import com.lee.miapkcls.domain.RiskGuard
import kotlinx.coroutines.delay

/**
 * 操作确认弹窗，按风险等级显示不同强度提示。
 *
 * @param risk 最高风险等级
 * @param type 操作类型
 * @param commandPreview 命令预览
 * @param needConfirm 是否需要确认
 * @param onConfirm 确认回调
 * @param onDismiss 取消回调
 * @author AI-Generated
 */
@Composable
fun ConfirmDialog(
    risk: RiskLevel,
    type: OperationType,
    commandPreview: String,
    needConfirm: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val needWait = risk == RiskLevel.DANGER
    var waitLeft by remember { mutableStateOf(if (needWait) RiskGuard.DANGER_WAIT_SECONDS else 0) }
    var confirmed by remember { mutableStateOf(!needConfirm) }

    LaunchedEffect(needWait) {
        if (needWait) {
            while (waitLeft > 0) {
                delay(1000)
                waitLeft--
            }
        }
    }

    val canContinue = waitLeft == 0 && confirmed

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${type.label}确认 · ${risk.label}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (risk == RiskLevel.DANGER) {
                    Text(
                        text = "有概率导致系统无法启动！注意备份！！！",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = RiskGuard.dangerSubText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (risk == RiskLevel.NOTICE) {
                    Text(
                        text = "清理后会导致其他关联功能组件无效或崩溃",
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = commandPreview,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (needWait && waitLeft > 0) {
                    Text("请仔细阅读风险，${waitLeft} 秒后可继续")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (canContinue) {
                        onConfirm()
                    } else if (waitLeft == 0) {
                        confirmed = true
                    }
                },
                enabled = canContinue || (waitLeft == 0 && !confirmed)
            ) {
                Text(
                    if (!canContinue && waitLeft == 0) "我已知晓风险" else "确认${type.label}"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
