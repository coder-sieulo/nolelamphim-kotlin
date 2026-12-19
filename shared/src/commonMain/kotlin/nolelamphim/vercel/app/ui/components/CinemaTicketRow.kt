package nolelamphim.vercel.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import nolelamphim.vercel.app.model.Movie
import nolelamphim.vercel.app.ui.theme.SectionThemes

@Composable
internal fun CinemaTicketRow(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    onSeeAll: () -> Unit,
) {
    val theme = SectionThemes.Cinema
    Column(Modifier.fillMaxWidth().background(theme.background).padding(vertical = 18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "NLLP  /  35 MM", color = theme.accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                    modifier = Modifier.clearAndSetSemantics {},
                )
                Text(
                    "Chiếu rạp", color = theme.title, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp,
                )
            }
            TextButton(onClick = onSeeAll) {
                Text("Xem tất cả", color = theme.accent, fontWeight = FontWeight.Bold)
            }
        }
        LazyRow(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(movies, key = { it.slug }) { movie ->
                CinemaTicket(movie) { onMovieClick(movie) }
            }
        }
    }
}

@Composable
private fun CinemaTicket(movie: Movie, onClick: () -> Unit) {
    val theme = SectionThemes.Cinema
    Column(
        Modifier.width(158.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFFFFF8E9))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        AsyncImage(
            model = movie.posterUrl?.takeIf { it.isNotBlank() } ?: movie.thumbUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.padding(5.dp).fillMaxWidth().aspectRatio(2f / 3f)
                .background(theme.background),
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
            Text(
                movie.name, color = theme.title, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp,
                modifier = Modifier.captionLines(18.sp, 2), maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                movie.originName.takeUnless { it == movie.name }.orEmpty(),
                color = theme.subtitle, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.captionLines(15.sp, 1),
                fontSize = 11.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Canvas(Modifier.fillMaxWidth().height(14.dp)) {
            val radius = 6.dp.toPx()
            drawLine(
                theme.subtitle.copy(alpha = .55f),
                Offset(radius, center.y), Offset(size.width - radius, center.y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
            )
            drawCircle(theme.background, radius, Offset(0f, center.y))
            drawCircle(theme.background, radius, Offset(size.width, center.y))
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                movie.year?.takeIf { it > 0 }?.toString() ?: "NLLP",
                color = theme.accent, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black, letterSpacing = 1.sp, maxLines = 1,
            )
            Spacer(Modifier.width(14.dp))
            Canvas(Modifier.weight(1f).height(16.dp)) {
                val bits = movie.slug.hashCode()
                val unit = size.width / 64
                repeat(32) { i ->
                    val x = (2 * i + 1) * unit
                    drawLine(
                        theme.title, Offset(x, 0f), Offset(x, size.height),
                        unit * if (((bits ushr i) and 1) == 1) 1.5f else .7f,
                    )
                }
            }
        }
    }
}
