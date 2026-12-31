package com.example.otweak.ui.glass

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp

data class GlassColors(
    val background: Color,
    val surface: Color,
    val surfaceHighlight: Color,
    val surfaceVariant: Color,
    val border: Color,
    val borderHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentVariant: Color,
    val error: Color
)

val PoppinsFontFamily = FontFamily(
    Font(com.example.otweak.R.font.poppins_regular, FontWeight.Normal),
    Font(com.example.otweak.R.font.poppins_medium, FontWeight.Medium),
    Font(com.example.otweak.R.font.poppins_semibold, FontWeight.SemiBold),
    Font(com.example.otweak.R.font.poppins_bold, FontWeight.Bold)
)

data class GlassTypography(
    val h1: TextStyle = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    val h2: TextStyle = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        letterSpacing = 0.sp
    ),
    val title: TextStyle = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        letterSpacing = 0.15.sp
    ),
    val bodyPrimary: TextStyle = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp
    ),
    val bodySecondary: TextStyle = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.25.sp
    ),
    val label: TextStyle = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp
    )
)

data class GlassShapes(
    val small: androidx.compose.foundation.shape.RoundedCornerShape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    val medium: androidx.compose.foundation.shape.RoundedCornerShape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    val large: androidx.compose.foundation.shape.RoundedCornerShape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    val extraLarge: androidx.compose.foundation.shape.RoundedCornerShape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
    val pill: androidx.compose.foundation.shape.RoundedCornerShape = androidx.compose.foundation.shape.RoundedCornerShape(50)
)

val LocalGlassColors = staticCompositionLocalOf<GlassColors> { error("No GlassColors provided") }
val LocalGlassTypography = staticCompositionLocalOf { GlassTypography() }
val LocalGlassShapes = staticCompositionLocalOf { GlassShapes() }

object GlassTheme {
    val colors: GlassColors
        @Composable
        get() = LocalGlassColors.current

    val typography: GlassTypography
        @Composable
        get() = LocalGlassTypography.current

    val shapes: GlassShapes
        @Composable
        get() = LocalGlassShapes.current
}

private val DarkGlassColors = GlassColors(
    background = Color(0xFF0D0E12),
    surface = Color(0x1AFFFFFF), // 10% White
    surfaceHighlight = Color(0x33FFFFFF), // 20% White
    surfaceVariant = Color(0x0AFFFFFF), // 4% White
    border = Color(0x1AFFFFFF), // 10% White
    borderHighlight = Color(0x33FFFFFF), // 20% White
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xB3FFFFFF), // 70% White
    accent = Color(0xFF5C7CFA),
    accentVariant = Color(0xFF748FFC),
    error = Color(0xFFFF6B6B)
)

private val LightGlassColors = GlassColors(
    background = Color(0xFFF1F3F5),
    surface = Color(0x80FFFFFF), // 50% White
    surfaceHighlight = Color(0xB3FFFFFF), // 70% White
    surfaceVariant = Color(0x40FFFFFF), // 25% White
    border = Color(0x33000000), // 20% Black
    borderHighlight = Color(0x66FFFFFF), // 40% White
    textPrimary = Color(0xFF212529),
    textSecondary = Color(0xFF495057),
    accent = Color(0xFF4263EB),
    accentVariant = Color(0xFF364FC7),
    error = Color(0xFFFA5252)
)

@Composable
fun GlassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appThemeColor: String = "Blue",
    content: @Composable () -> Unit
) {
    val baseColors = if (darkTheme) DarkGlassColors else LightGlassColors
    
    val (accent, accentVariant) = when (appThemeColor) {
        "Pink" -> if (darkTheme) Pair(Color(0xFFE64980), Color(0xFFC2255C)) else Pair(Color(0xFFC2255C), Color(0xFFA61E4D))
        "Green" -> if (darkTheme) Pair(Color(0xFF40C057), Color(0xFF2B8A3E)) else Pair(Color(0xFF2B8A3E), Color(0xFF236C2F))
        "Purple" -> if (darkTheme) Pair(Color(0xFFBE4BDB), Color(0xFF862E9C)) else Pair(Color(0xFF862E9C), Color(0xFF672378))
        "Orange" -> if (darkTheme) Pair(Color(0xFFFD7E14), Color(0xFFD9480F)) else Pair(Color(0xFFD9480F), Color(0xFFB13B0C))
        "Red" -> if (darkTheme) Pair(Color(0xFFFA5252), Color(0xFFC92A2A)) else Pair(Color(0xFFC92A2A), Color(0xFFA62323))
        "Blue" -> if (darkTheme) Pair(Color(0xFF5C7CFA), Color(0xFF748FFC)) else Pair(Color(0xFF364FC7), Color(0xFF2B3A94))
        else -> if (darkTheme) Pair(Color(0xFF5C7CFA), Color(0xFF748FFC)) else Pair(Color(0xFF364FC7), Color(0xFF2B3A94))
    }
    
    val colors = baseColors.copy(
        accent = accent,
        accentVariant = accentVariant
    )

    CompositionLocalProvider(
        LocalGlassColors provides colors,
        LocalGlassTypography provides GlassTypography(),
        LocalGlassShapes provides GlassShapes(),
        content = content
    )
}
