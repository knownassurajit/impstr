package com.knownassurajit.app.game.impstr.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.knownassurajit.app.game.impstr.ui.theme.Dimens

@Composable
fun TimerDisplay(
    seconds: Long,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
) {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    val locale = LocalLocale.current.platformLocale
    val timeString = String.format(locale, "%02d:%02d", minutes, remainingSeconds)

    Text(
        text = timeString,
        style = style,
        fontWeight = FontWeight.Bold,
        color = color,
        fontFamily = FontFamily.Monospace,
        modifier = modifier.padding(Dimens.SpacingSm),
    )
}
