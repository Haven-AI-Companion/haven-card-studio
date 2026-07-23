package xyz.ssfdre38.haven.cardstudio.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HavenDarkBackground = Color(0xFF0B0E14)
val HavenSurfaceDark = Color(0xFF151B26)
val HavenSurfaceVariantDark = Color(0xFF1E2638)
val HavenBorderDark = Color(0xFF2B364B)

val HavenPurplePrimary = Color(0xFFA855F7)
val HavenPurpleSecondary = Color(0xFFC084FC)
val HavenPurpleDark = Color(0xFF6B21A8)

val HavenSkyAccent = Color(0xFF38BDF8)
val HavenTextPrimary = Color(0xFFF8FAFC)
val HavenTextSecondary = Color(0xFF94A3B8)

private val DarkColorScheme = darkColorScheme(
    primary = HavenPurplePrimary,
    onPrimary = Color.White,
    secondary = HavenPurpleSecondary,
    onSecondary = Color.Black,
    tertiary = HavenSkyAccent,
    background = HavenDarkBackground,
    onBackground = HavenTextPrimary,
    surface = HavenSurfaceDark,
    onSurface = HavenTextPrimary,
    surfaceVariant = HavenSurfaceVariantDark,
    onSurfaceVariant = HavenTextSecondary,
    outline = HavenBorderDark
)

@Composable
fun HavenCardStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
