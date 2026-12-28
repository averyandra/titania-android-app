package com.example.titania.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.titania.data.model.AppThemeMode

object TitaniaColors {
    val TealPrimary = Color(0xFF0F766E)
    val TealBright = Color(0xFF14B8A6)
    val TealDarkStart = Color(0xFF0B3B38)
    val TealDarkEnd = Color(0xFF0F766E)
    val TealSoft = Color(0xFFCCFBF1)

    val Income = Color(0xFF059669)
    val IncomeContainer = Color(0xFFD1FAE5)
    val Expense = Color(0xFFE11D48)
    val ExpenseContainer = Color(0xFFFFE4E6)
    val Refund = Color(0xFF0284C7)
    val RefundContainer = Color(0xFFE0F2FE)
    val Locked = Color(0xFFD97706)
    val LockedContainer = Color(0xFFFEF3C7)
    val Transfer = Color(0xFF475569)
    val TransferContainer = Color(0xFFE2E8F0)
    val GoPay = Color(0xFF00AED6)
    val GoPayContainer = Color(0xFFE6F7FB)

    // Light surfaces
    val LightBg = Color(0xFFF4F7F6)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFEAF0EE)
    val LightOutline = Color(0xFFD5DFDC)
    val LightText = Color(0xFF10201E)
    val LightMuted = Color(0xFF5A6E6B)

    // Dark surfaces
    val DarkBg = Color(0xFF0B1211)
    val DarkSurface = Color(0xFF131D1B)
    val DarkSurfaceVariant = Color(0xFF1D2B28)
    val DarkOutline = Color(0xFF2B3D39)
    val DarkText = Color(0xFFEAF2F0)
    val DarkMuted = Color(0xFF94A8A4)
}

private val LightColors = lightColorScheme(
    primary = TitaniaColors.TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TitaniaColors.TealSoft,
    onPrimaryContainer = Color(0xFF063834),
    secondary = Color(0xFF0E7490),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF083344),
    tertiary = TitaniaColors.Locked,
    onTertiary = Color.White,
    background = TitaniaColors.LightBg,
    onBackground = TitaniaColors.LightText,
    surface = TitaniaColors.LightSurface,
    onSurface = TitaniaColors.LightText,
    surfaceVariant = TitaniaColors.LightSurfaceVariant,
    onSurfaceVariant = TitaniaColors.LightMuted,
    outline = TitaniaColors.LightOutline,
    outlineVariant = Color(0xFFE4ECE9),
    error = TitaniaColors.Expense,
    onError = Color.White,
    errorContainer = TitaniaColors.ExpenseContainer,
    onErrorContainer = Color(0xFF881337)
)

private val DarkColors = darkColorScheme(
    primary = TitaniaColors.TealBright,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    background = TitaniaColors.DarkBg,
    onBackground = TitaniaColors.DarkText,
    surface = TitaniaColors.DarkSurface,
    onSurface = TitaniaColors.DarkText,
    surfaceVariant = TitaniaColors.DarkSurfaceVariant,
    onSurfaceVariant = TitaniaColors.DarkMuted,
    outline = TitaniaColors.DarkOutline,
    outlineVariant = Color(0xFF21302D),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF881337),
    onErrorContainer = Color(0xFFFFE4E6)
)

private val TitaniaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp
    )
)

private val TitaniaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TitaniaTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (useDark) DarkColors else LightColors,
        typography = TitaniaTypography,
        shapes = TitaniaShapes,
        content = content
    )
}
