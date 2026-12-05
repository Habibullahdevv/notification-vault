package com.habibullah.notificationvault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val avatarColors = listOf(
    Color(0xFF0B57D0),
    Color(0xFF126B4E),
    Color(0xFF8A3B12),
    Color(0xFF6A1B9A),
    Color(0xFF006A6A),
    Color(0xFFA13A5A),
    Color(0xFF4E5D1F),
    Color(0xFF635B00)
)

@Composable
fun AppAvatar(
    appName: String,
    packageName: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val color = avatarColors[(packageName.hashCode() and 0x7fffffff) % avatarColors.size]
    val initial = appName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * 0.42f).sp,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
