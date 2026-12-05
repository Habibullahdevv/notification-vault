package com.habibullah.notificationvault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
    Color(0xFF1A1A2E),
    Color(0xFFA8862B),
    Color(0xFF5C3A5E),
    Color(0xFF56603A),
    Color(0xFF2F5D5A),
    Color(0xFF8A4B3B),
    Color(0xFF46566B),
    Color(0xFF6E2F45)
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
    val shape = RoundedCornerShape(size * 0.32f)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = color,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * 0.38f).sp
        )
    }
}
