package ir.hamid.ayeenname.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import ir.hamid.ayeenname.R

val BrandBlue = Color(0xFF0066D9)
val PageBackground = Color(0xFFF5F7FB)
val Ink = Color(0xFF17263C)
val MutedInk = Color(0xFF7B8798)

private val PersianFont = FontFamily(
    Font(R.font.estedad, FontWeight.Normal),
    Font(R.font.estedad_bold, FontWeight.Bold),
)

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF3FF),
    onPrimaryContainer = Color(0xFF064B9A),
    background = PageBackground,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0F4FA),
    onSurfaceVariant = MutedInk,
    outline = Color(0xFFADB7C5),
    outlineVariant = Color(0xFFE2E7EE),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF75B1FF),
    onPrimary = Color(0xFF002F67),
    primaryContainer = Color(0xFF173A60),
    onPrimaryContainer = Color(0xFFD6E7FF),
    background = Color(0xFF202124),
    onBackground = Color(0xFFF1F3F4),
    surface = Color(0xFF2B2D31),
    onSurface = Color(0xFFF1F3F4),
    surfaceVariant = Color(0xFF35383D),
    onSurfaceVariant = Color(0xFFB8BEC8),
    outline = Color(0xFF6F7782),
    outlineVariant = Color(0xFF484C53),
)

@Composable
fun AyinNameTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MaterialTheme.typography.copy(
            displayLarge = MaterialTheme.typography.displayLarge.copy(fontFamily = PersianFont),
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontFamily = PersianFont),
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontFamily = PersianFont),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontFamily = PersianFont),
            titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = PersianFont),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = PersianFont),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontFamily = PersianFont),
            bodySmall = MaterialTheme.typography.bodySmall.copy(fontFamily = PersianFont),
            labelLarge = MaterialTheme.typography.labelLarge.copy(fontFamily = PersianFont),
            labelMedium = MaterialTheme.typography.labelMedium.copy(fontFamily = PersianFont),
            labelSmall = MaterialTheme.typography.labelSmall.copy(fontFamily = PersianFont),
        ),
        content = content,
    )
}
