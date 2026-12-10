package com.duplex.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable

/**
 * 与 PC 顶栏一致的控件语言：
 * - 图标按钮 40dp、无外框、按压态用 surfaceVariant，不抢地址栏的视觉；
 * - 文字按钮是紧凑 chip，选中时用主色容器；
 * - 急停单独放在最左侧，红色方形符号 + “停”，有独立语义和分隔线。
 */
@Composable
fun DuplexIconButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(40.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun DuplexTextChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.size(width = 44.dp, height = 40.dp),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(10.dp),
        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(label, fontSize = 12.sp, style = MaterialTheme.typography.labelLarge)
    }
}

/** 左侧独立的急停：红色停机图标 + 「急停」，不覆盖页面、不遮挡其它按钮。 */
@Composable
fun EmergencyStopButton(active: Boolean, onClick: () -> Unit) {
    val error = MaterialTheme.colorScheme.error
    val fill = if (active) error.copy(alpha = 0.12f) else Color.Transparent
    Column(
        modifier = Modifier
            .size(width = 44.dp, height = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(fill)
            .border(
                1.dp,
                error.copy(alpha = if (active) 0.55f else 0.35f),
                RoundedCornerShape(10.dp)
            )
            .semantics {
                contentDescription = "急停"
                role = Role.Button
            }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(error),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .background(Color.White, RoundedCornerShape(1.dp))
            )
        }
        Spacer(Modifier.height(2.dp))
        Text("急停", fontSize = 9.sp, color = error, maxLines = 1)
    }
}
