package com.lee.miapkcls.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lee.miapkcls.data.model.OperationLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 日志页。
 *
 * @param logs 日志列表
 * @author AI-Generated
 */
@Composable
fun LogScreen(logs: List<OperationLog>) {
    if (logs.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("暂无操作日志", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val formatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault())
    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        items(logs, key = { it.id }) { log ->
            var expanded by remember { mutableStateOf(false) }
            val hasDetail = log.detail.isNotEmpty()
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
                    .then(if (hasDetail) Modifier.clickable { expanded = !expanded } else Modifier)
            ) {
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        log.displayName.ifEmpty { log.type.label },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if (log.isSuccess) "成功" else "失败",
                        color = if (log.isSuccess) Color(0xFF059669) else MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    "${formatter.format(Date(log.timeMillis))} · ${log.type.label} · ${log.channel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hasDetail) {
                    Text(
                        log.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) Int.MAX_VALUE else 2
                    )
                    Text(
                        if (expanded) "▲ 收起" else "▼ 展开详情",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
