package com.kms0701.mypetworld.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CreamBackground = Color(0xFFFFF8F0)
val CardSurface = Color(0xFFFFFFFF)
val SoftPeach = Color(0xFFFFD8BE)
val CoralPink = Color(0xFFFF758F)
val MintGreen = Color(0xFF52B788)
val SkyBlue = Color(0xFF4EA8DE)
val SunnyGold = Color(0xFFFFB703)
val LavenderPurple = Color(0xFF9B5DE5)
val DeepCocoa = Color(0xFF4A3728)
val WarmGray = Color(0xFF7F6E63)

private val PetWorldColorScheme = lightColorScheme(
    primary = CoralPink,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE3E8),
    onPrimaryContainer = Color(0xFF5E1729),
    secondary = MintGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F3DC),
    onSecondaryContainer = Color(0xFF1B4332),
    tertiary = SkyBlue,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = DeepCocoa,
    surface = CardSurface,
    onSurface = DeepCocoa,
    surfaceVariant = Color(0xFFFFF0E2),
    onSurfaceVariant = WarmGray
)

private val PetWorldTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        color = DeepCocoa
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = DeepCocoa
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = DeepCocoa
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = DeepCocoa
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = WarmGray
    )
)

@Composable
fun MyPetWorldTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PetWorldColorScheme,
        typography = PetWorldTypography,
        content = content
    )
}
