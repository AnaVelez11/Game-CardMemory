package juego.memoria.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta cósmica
val DeepNavy      = Color(0xFF0A0E1A)
val NavyMid       = Color(0xFF111827)
val CardBack      = Color(0xFF1E2D4A)
val CardBackLight = Color(0xFF243558)
val AccentCyan    = Color(0xFF00D4FF)
val AccentPurple  = Color(0xFF7C3AED)
val AccentPink    = Color(0xFFEC4899)
val AccentGold    = Color(0xFFFBBF24)
val MatchGreen    = Color(0xFF10B981)
val TextPrimary   = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val SurfaceCard   = Color(0xFF1A2744)

private val DarkColorScheme = darkColorScheme(
    primary = AccentCyan,
    secondary = AccentPurple,
    tertiary = AccentPink,
    background = DeepNavy,
    surface = NavyMid,
    onPrimary = DeepNavy,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

@Composable
fun MemoryGameTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}