package com.toufikhasan.bmf.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.toufikhasan.bmf.R
import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.model.BookPalette
import com.toufikhasan.bmf.model.ThemeMode

val Anek = FontFamily(
    Font(R.font.anek_bangla_medium, FontWeight.Medium),
    Font(R.font.anek_bangla_extrabold, FontWeight.ExtraBold),
)

private val Literata = FontFamily(Font(R.font.literata_regular))
private val NotoSerifBengali = FontFamily(Font(R.font.noto_serif_bengali_regular))

val LocalDarkTheme = staticCompositionLocalOf { false }

fun readingFont(book: Book): FontFamily = if (book.isBangla) NotoSerifBengali else Literata

fun Long.toColor(): Color = Color(0xFF000000 or this)

@Composable
fun BookPalette.highlight(): Color = (if (LocalDarkTheme.current) accent else base).toColor()

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F6F8F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5E9F1),
    onPrimaryContainer = Color(0xFF0E3B4E),
    secondaryContainer = Color(0xFFD5E9F1),
    onSecondaryContainer = Color(0xFF0E3B4E),
    background = Color(0xFFF3F5F7),
    onBackground = Color(0xFF15202B),
    surface = Color.White,
    onSurface = Color(0xFF15202B),
    onSurfaceVariant = Color(0xFF55636F),
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEAEEF1),
    surfaceContainerHighest = Color(0xFFE2E7EB),
    outline = Color(0xFF7B8894),
    outlineVariant = Color(0xFFD3DADF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CCBE4),
    onPrimary = Color(0xFF0B2F3E),
    primaryContainer = Color(0xFF1B4A5E),
    onPrimaryContainer = Color(0xFFD5E9F1),
    secondaryContainer = Color(0xFF1B4A5E),
    onSecondaryContainer = Color(0xFFD5E9F1),
    background = Color(0xFF0D1419),
    onBackground = Color(0xFFE8EEF2),
    surface = Color(0xFF17212A),
    onSurface = Color(0xFFE8EEF2),
    onSurfaceVariant = Color(0xFFA3B0BA),
    surfaceContainerLow = Color(0xFF17212A),
    surfaceContainer = Color(0xFF17212A),
    surfaceContainerHigh = Color(0xFF222E38),
    surfaceContainerHighest = Color(0xFF2B3843),
    outline = Color(0xFF7F8D98),
    outlineVariant = Color(0xFF33414C),
)

private val EvenLines = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
    mode = LineHeightStyle.Mode.Tight,
)

private val BmfTypography = Typography(
    displayLarge = heading(54, 52),
    displayMedium = heading(40, 42),
    headlineLarge = heading(34, 36),
    headlineMedium = heading(28, 32),
    titleLarge = heading(24, 28),
    titleMedium = heading(20, 24),
    titleSmall = heading(17, 22),
    bodyLarge = body(18, 26),
    bodyMedium = body(16, 23),
    bodySmall = body(14, 20),
    labelLarge = heading(18, 22),
    labelMedium = body(14, 18),
    labelSmall = body(13, 16),
)

private fun heading(size: Int, line: Int) = TextStyle(
    fontFamily = Anek,
    fontWeight = FontWeight.ExtraBold,
    fontSize = size.sp,
    lineHeight = line.sp,
    lineHeightStyle = EvenLines,
)

private fun body(size: Int, line: Int) = TextStyle(
    fontFamily = Anek,
    fontWeight = FontWeight.Medium,
    fontSize = size.sp,
    lineHeight = line.sp,
    lineHeightStyle = EvenLines,
)

@Composable
fun isDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun BmfTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = isDark(mode)
    CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = BmfTypography,
            content = content,
        )
    }
}
