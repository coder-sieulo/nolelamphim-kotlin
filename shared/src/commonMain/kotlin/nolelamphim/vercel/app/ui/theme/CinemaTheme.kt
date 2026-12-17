package nolelamphim.vercel.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.compose.resources.Font
import nolelamphim.shared.generated.resources.Res
import nolelamphim.shared.generated.resources.open_sans_400
import nolelamphim.shared.generated.resources.open_sans_600
import nolelamphim.shared.generated.resources.open_sans_700
import nolelamphim.shared.generated.resources.open_sans_800
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import nolelamphim.vercel.app.getPlatform

// Shared cinema palette; TV tokens stay neutral and readable at a distance.
object CinemaColors {
    val Paper = Color(0xFFF5EFDE)
    val Ink = Color(0xFF171811)
    val Vermilion = Color(0xFFC8321D)
    val Amber = Color(0xFFFFCA59)
    private val television by lazy { getPlatform().isTv }
    val Background get() = if (television) TvBackground else Paper
    val Surface get() = if (television) TvSurface else Color(0xFFFBF7EC)
    val SurfaceElevated get() = if (television) TvPosterBg else Color(0xFFE9E2D1)
    val SurfaceCard get() = if (television) TvSurface else Color(0xFFF0E9D8)
    val Primary get() = if (television) Amber else Vermilion
    val PrimaryVariant get() = Primary
    val PrimaryContainer get() = if (television) TvSurface else Color(0xFFF5D7CA)
    val Gold = Amber
    val BlueBadge = Color(0xFF246179)
    val GreenBadge = Color(0xFF23634B)
    val TextPrimary get() = if (television) Paper else Ink
    val TextSecondary get() = if (television) TvMuted else Color(0xFF5D5B50)
    val TextMuted get() = if (television) TvMuted else Color(0xFF686658)
    val BorderSubtle get() = if (television) TvLine else Color(0xFFD2CBB8)
    val BorderFocus get() = Primary
    val GlassBorder get() = BorderSubtle
    val GlassBackground get() = Surface
    val NeonCyan get() = Primary
    val NeonEmerald get() = Primary
    val NeonViolet get() = Primary
    val NeonRed = Vermilion

    val TvBackground = Color(0xFF101815)
    val TvOrange = Amber
    val TvOrangeHighlight = Amber
    val TvOrangeGlow = Color(0x66FFCA59)
    val TvEyebrowBg = Color(0xC9251910)
    val TvEyebrowBorder = Color(0x5CFF9B5C)
    val TvEyebrowText = Color(0xFFFFCA59)
    val TvWhite = Paper
    val TvMuted = Color(0xFFBDBEAF)
    val TvGlass = Color(0x13FFFFFF) // rgba(255,255,255,0.075)
    val TvLine = Color(0x21FFFFFF)  // rgba(255,255,255,0.13)
    val TvPosterBg = Color(0xFF24302B)
    val TvSurface = Color(0xFF1B2722)
    val TvAmbientOrange = Color(0x26B45B29)
    val TvAmbientPurple = Color(0x1954406B)

    val TvOrangeGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFFFCA59), Color(0xFFFFCA59)),
    )
    val TvRankGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFFFBD84), Color(0xFFFFCA59)),
    )

    val PrimaryGradient = Brush.horizontalGradient(listOf(Primary, Primary))
    val AccentGradient = PrimaryGradient
    val GlassGradient = Brush.verticalGradient(
        colors = listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.04f)),
    )
    val PosterOverlayGradient = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color(0x80000000), Color(0xFA0D0D11)),
    )
    val HeroOverlayGradient = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color(0x330D0D11),
            Color(0xCC0D0D11),
            Color(0xFF0D0D11),
        ),
    )
    val HeroSideGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xE60D0D11),
            Color(0x990D0D11),
            Color.Transparent,
        ),
    )
}

private val PaperColorScheme = lightColorScheme(
    primary = CinemaColors.Primary,
    onPrimary = Color.White,
    primaryContainer = CinemaColors.PrimaryContainer,
    onPrimaryContainer = CinemaColors.Ink,
    secondary = CinemaColors.TextSecondary,
    onSecondary = CinemaColors.Surface,
    background = CinemaColors.Background,
    onBackground = CinemaColors.TextPrimary,
    surface = CinemaColors.Surface,
    onSurface = CinemaColors.TextPrimary,
    surfaceVariant = CinemaColors.SurfaceElevated,
    onSurfaceVariant = CinemaColors.TextSecondary,
    outline = CinemaColors.BorderSubtle,
    outlineVariant = CinemaColors.BorderSubtle,
    error = Color(0xFFEF4444),
)

// Neutral TV surfaces with one amber action accent.
private val TvDarkColorScheme = darkColorScheme(
    primary = CinemaColors.TvOrange,
    onPrimary = Color(0xFF211108),
    primaryContainer = CinemaColors.TvEyebrowBg,
    onPrimaryContainer = CinemaColors.TvEyebrowText,
    secondary = CinemaColors.TvOrangeHighlight,
    onSecondary = Color(0xFF211108),
    background = CinemaColors.TvBackground,
    onBackground = CinemaColors.TvWhite,
    surface = CinemaColors.TvSurface,
    onSurface = CinemaColors.TvWhite,
    surfaceVariant = CinemaColors.TvPosterBg,
    onSurfaceVariant = CinemaColors.TvMuted,
    outline = CinemaColors.TvLine,
    outlineVariant = CinemaColors.TvGlass,
    error = Color(0xFFEF4444),
)

private val CinemaTypography = Typography(
    headlineLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
    ),
)

// TV type scale. Metadata is at least 14sp; primary text starts at 16sp.
private val TvTypography = Typography(
    displayLarge = androidx.compose.ui.text.TextStyle(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.SemiBold),
    displayMedium = androidx.compose.ui.text.TextStyle(fontSize = 34.sp, lineHeight = 42.sp, fontWeight = FontWeight.SemiBold),
    displaySmall = androidx.compose.ui.text.TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold),
    headlineLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    headlineMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    headlineSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 18.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 18.sp,
        lineHeight = 27.sp,
    ),
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    labelLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
)

@Composable
private fun Typography.openSans(): Typography {
    val family = FontFamily(
        Font(Res.font.open_sans_400, FontWeight.Normal),
        Font(Res.font.open_sans_600, FontWeight.SemiBold),
        Font(Res.font.open_sans_700, FontWeight.Bold),
        Font(Res.font.open_sans_800, FontWeight.ExtraBold),
    )
    return copy(
        displayLarge = displayLarge.copy(fontFamily = family),
        displayMedium = displayMedium.copy(fontFamily = family),
        displaySmall = displaySmall.copy(fontFamily = family),
        headlineLarge = headlineLarge.copy(fontFamily = family),
        headlineMedium = headlineMedium.copy(fontFamily = family),
        headlineSmall = headlineSmall.copy(fontFamily = family),
        titleLarge = titleLarge.copy(fontFamily = family),
        titleMedium = titleMedium.copy(fontFamily = family),
        titleSmall = titleSmall.copy(fontFamily = family),
        bodyLarge = bodyLarge.copy(fontFamily = family),
        bodyMedium = bodyMedium.copy(fontFamily = family),
        bodySmall = bodySmall.copy(fontFamily = family),
        labelLarge = labelLarge.copy(fontFamily = family),
        labelMedium = labelMedium.copy(fontFamily = family),
        labelSmall = labelSmall.copy(fontFamily = family),
    )
}

@Composable
fun CinemaTheme(content: @Composable () -> Unit) {
    val isTv = LocalIsTv.current || getPlatform().isTv
    MaterialTheme(
        colorScheme = if (isTv) TvDarkColorScheme else PaperColorScheme,
        typography = (if (isTv) TvTypography else CinemaTypography).openSans(),
        content = content,
    )
}

