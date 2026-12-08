package br.com.sonhodeinfancia.totem.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Pink = Color(0xFFE8437D)
private val PinkDark = Color(0xFFC2185B)
private val Cream = Color(0xFFFFF8F0)
private val DarkText = Color(0xFF333333)

private val TotemColors = lightColorScheme(
    primary = Pink,
    onPrimary = Color.White,
    secondary = PinkDark,
    onSecondary = Color.White,
    background = Cream,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText
)

@Composable
fun TotemSonhoDeInfanciaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TotemColors,
        content = content
    )
}
