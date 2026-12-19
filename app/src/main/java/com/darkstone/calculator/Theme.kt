package com.darkstone.calculator

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AppTheme(val label: String, val description: String) {
    Aurora("Aurora", "Koyu mor ışıma (varsayılan)"),
    Oled("OLED", "Saf siyah arka plan, yüksek kontrast"),
    Dynamic("Dinamik", "Sistem (duvar kağıdı) renkleri"),
}

fun isDynamicColorSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** OLED teması için seçilebilir vurgu renkleri (canlı tonlar). */
enum class AccentColor(val label: String, val color: Color) {
    Purple("Mor", Color(0xFFB26BFF)),
    Orange("Turuncu", Color(0xFFFF8A00)),
    Green("Yeşil", Color(0xFF00E676)),
    Blue("Mavi", Color(0xFF448AFF)),
    Pink("Pembe", Color(0xFFFF4081)),
    Cyan("Camgöbeği", Color(0xFF00E5FF)),
    Red("Kırmızı", Color(0xFFFF5252)),
    Yellow("Sarı", Color(0xFFFFD600)),
}

/**
 * Seçilen vurguyu M3 renk rollerine uygular: birincil renk doğrudan vurgu,
 * konteyner ve metin renkleri siyah/beyazla karıştırılarak türetilir.
 */
fun ColorScheme.withAccent(accent: Color): ColorScheme {
    val onAccent = lerp(accent, Color.Black, 0.80f)
    return copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = lerp(accent, Color.Black, 0.55f),
        onPrimaryContainer = lerp(accent, Color.White, 0.78f),
        secondary = lerp(accent, Color.White, 0.45f),
        onSecondary = onAccent,
        secondaryContainer = lerp(accent, Color.Black, 0.65f),
        onSecondaryContainer = lerp(accent, Color.White, 0.86f),
        tertiary = lerp(accent, Color.White, 0.25f),
        onTertiary = onAccent,
        tertiaryContainer = lerp(accent, Color.Black, 0.72f),
        onTertiaryContainer = lerp(accent, Color.White, 0.82f),
        inversePrimary = lerp(accent, Color.Black, 0.35f),
    )
}

/** Hesap tuşlarının köşe görünümü. */
enum class KeyStyle(val label: String, val shape: Shape) {
    Rounded("Yuvarlak", RoundedCornerShape(percent = 50)),
    Soft("Yumuşak", RoundedCornerShape(12.dp)),
    Sharp("Keskin", RoundedCornerShape(2.dp)),
}

/** Tuş takımının yerleşim yoğunluğu. */
enum class LayoutDensity(
    val label: String,
    val keySpacing: Dp,
    val rowPadding: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val keyFontScale: Float,
) {
    Compact(
        label = "Sıkışık",
        keySpacing = 4.dp,
        rowPadding = 1.dp,
        horizontalPadding = 10.dp,
        verticalPadding = 6.dp,
        keyFontScale = 0.95f,
    ),
    Comfortable(
        label = "Rahat",
        keySpacing = 8.dp,
        rowPadding = 4.dp,
        horizontalPadding = 20.dp,
        verticalPadding = 12.dp,
        keyFontScale = 1f,
    ),
}

// ---- Aurora paleti (launcher ikonuyla uyumlu) ----
val AuroraPurple = Color(0xFFB79CFF)
val AuroraViolet = Color(0xFF8B5CF6)
val AuroraCyan = Color(0xFF67E8F9)
val AuroraTop = Color(0xFF181129)
val AuroraBottom = Color(0xFF080512)

/** Cam yüzeyler: tuşlar ve kartlar için yarı saydam katmanlar. */
val GlassFill = Color(0x14FFFFFF)
val GlassFillSoft = Color(0x0AFFFFFF)
val GlassBorder = Color(0x1FFFFFFF)

private val AuroraColors = darkColorScheme(
    primary = AuroraPurple,
    onPrimary = Color(0xFF25105C),
    primaryContainer = Color(0xFF4B2E9E),
    onPrimaryContainer = Color(0xFFE9E0FF),
    secondary = Color(0xFFC4B5FD),
    onSecondary = Color(0xFF2E1B66),
    secondaryContainer = Color(0xFF2A2150),
    onSecondaryContainer = Color(0xFFE3DDFF),
    tertiary = AuroraCyan,
    onTertiary = Color(0xFF00363D),
    tertiaryContainer = Color(0xFF17414A),
    onTertiaryContainer = Color(0xFFC9F6FF),
    background = AuroraBottom,
    onBackground = Color(0xFFECE8FA),
    surface = Color(0xFF0F0B1C),
    onSurface = Color(0xFFECE8FA),
    surfaceVariant = Color(0xFF1B1530),
    onSurfaceVariant = Color(0xFFA79FC4),
    outline = Color(0xFF6E6690),
    outlineVariant = Color(0xFF2C2547),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFECE8FA),
    inverseOnSurface = Color(0xFF171227),
    inversePrimary = Color(0xFF5B3FC4),
    scrim = Color(0xFF000000),
)

/** OLED: saf siyah zemin; kartlar ve tuşlar siyaha yakın tonlarda. */
private val OledColors = AuroraColors.copy(
    background = Color.Black,
    surface = Color.Black,
    onBackground = Color(0xFFF5F2FF),
    onSurface = Color(0xFFF5F2FF),
    surfaceVariant = Color(0xFF0E0E12),
    onSurfaceVariant = Color(0xFFB0AAC4),
    outlineVariant = Color(0xFF262430),
    primaryContainer = Color(0xFF3D2478),
    onPrimaryContainer = Color(0xFFE7DCFF),
    secondaryContainer = Color(0xFF1E1A2E),
    onSecondaryContainer = Color(0xFFE0DAF5),
    tertiaryContainer = Color(0xFF2A2335),
    onTertiaryContainer = Color(0xFFEBDDFF),
    inverseSurface = Color(0xFFF5F2FF),
    inverseOnSurface = Color(0xFF0A0A0A),
)

private val AuroraShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private val AuroraTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 64.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = (-2).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
    ),
)

/**
 * Uygulama teması. [AppTheme.Dynamic] seçiliyse ve cihaz Android 12+ ise
 * sistem (duvar kağıdı) renkleri kullanılır; desteklenmiyorsa Aurora'ya düşer.
 */
@Composable
fun DarkstoneTheme(
    theme: AppTheme = AppTheme.Aurora,
    accentColor: AccentColor = AccentColor.Purple,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        theme == AppTheme.Oled -> OledColors.withAccent(accentColor.color)
        theme == AppTheme.Dynamic && isDynamicColorSupported() ->
            dynamicDarkColorScheme(LocalContext.current)
        else -> AuroraColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = AuroraShapes,
        typography = AuroraTypography,
        content = content,
    )
}
