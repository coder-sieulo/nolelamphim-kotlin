package nolelamphim.vercel.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SectionTheme(
    val background: Color,
    val title: Color,
    val subtitle: Color,
    val accent: Color,
)

object SectionThemes {

    // Mới cập nhật
    val Latest = SectionTheme(
        background = CinemaColors.Paper,
        title = CinemaColors.Ink,
        subtitle = Color(0xFF716B60),
        accent = CinemaColors.Ink,
    )

    // Top 10 hôm nay
    val Midnight = SectionTheme(
        background = Color(0xFF343432),
        title = Color(0xFFFFF7E8),
        subtitle = Color(0xFFB6B0A5),
        accent = Color(0xFFFF713D),
    )

    // Chiếu rạp
    val Cinema = SectionTheme(
        background = Color(0xFFEDDFC8),
        title = Color(0xFF301C15),
        subtitle = Color(0xFF755D50),
        accent = Color(0xFFAC3222),
    )

    // Phim bộ
    val Series = SectionTheme(
        background = CinemaColors.Paper,
        title = CinemaColors.Ink,
        subtitle = Color(0xFF626A60),
        accent = Color(0xFF245849),
    )

    // Phim lẻ
    val Singles = SectionTheme(
        background = CinemaColors.Paper,
        title = CinemaColors.Ink,
        subtitle = Color(0xFF716B60),
        accent = CinemaColors.Vermilion,
    )
}

val LocalSectionTheme = staticCompositionLocalOf {
    SectionTheme(
        background = CinemaColors.Background,
        title = CinemaColors.TextPrimary,
        subtitle = CinemaColors.TextMuted,
        accent = CinemaColors.Primary,
    )
}
