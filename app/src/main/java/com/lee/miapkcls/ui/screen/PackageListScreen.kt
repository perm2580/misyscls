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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lee.miapkcls.data.model.PackageInfo
import com.lee.miapkcls.data.model.PackageState

/**
 * 包列表页。
 *
 * @param items 当前分类数据
 * @param selectedSet 已勾选包名集合
 * @param onToggle 勾选切换
 * @author AI-Generated
 */
@Composable
fun PackageListScreen(
    items: List<PackageInfo>,
    selectedSet: Set<String>,
    onToggle: (String) -> Unit
) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("暂无数据", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        items(items, key = { it.entry.packageName }) { info ->
            PackageCard(info, info.entry.packageName in selectedSet, onToggle)
        }
    }
}

@Composable
private fun PackageCard(
    info: PackageInfo,
    isSelected: Boolean,
    onToggle: (String) -> Unit
) {
    val barColor = when (info.entry.risk.label) {
        "安全" -> Color(0xFF10B981)
        "注意" -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    val stateText = when (info.state) {
        PackageState.INSTALLED -> "已安装"
        PackageState.DISABLED -> "已禁用"
        PackageState.RESTORABLE -> "可恢复"
        PackageState.NOT_FOUND -> "未安装"
        PackageState.UNKNOWN -> "未知"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onToggle(info.entry.packageName) }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(4.dp, 44.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(barColor)
        )
        Spacer(Modifier.width(10.dp))
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle(info.entry.packageName) }
        )
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            Text(info.entry.displayName, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                info.entry.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            stateText,
            style = MaterialTheme.typography.labelSmall,
            color = if (info.state == PackageState.INSTALLED)
                Color(0xFF059669)
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
