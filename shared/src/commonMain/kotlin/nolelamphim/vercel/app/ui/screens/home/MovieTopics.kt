package nolelamphim.vercel.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nolelamphim.vercel.app.model.topicGroups
import nolelamphim.vercel.app.ui.theme.CinemaColors

private val ticketInks = listOf(
    Color(0xFF9F3025), Color(0xFF284B69), Color(0xFF265B4A),
    Color(0xFF584477), Color(0xFF88481F), Color(0xFF843C56),
)

@Composable
internal fun MovieTopics(onSelect: (String) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(topicGroups.keys.first()) }
    val rows = remember(selected) { topicGroups.getValue(selected).chunked(2) }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            "Phim theo chủ đề",
            modifier = Modifier.padding(horizontal = 18.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = CinemaColors.Ink,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            topicGroups.keys.forEach { group ->
                val active = group == selected
                Box(
                    Modifier.selectable(active, role = Role.Tab, onClick = { selected = group })
                        .heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        group, fontWeight = FontWeight.Bold,
                        color = if (active) CinemaColors.Vermilion else CinemaColors.TextMuted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    if (active) {
                        Spacer(Modifier.align(Alignment.BottomCenter).width(24.dp).height(3.dp)
                            .background(CinemaColors.Vermilion))
                    }
                }
            }
        }
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp), Arrangement.spacedBy(9.dp)) {
            rows.forEachIndexed { row, pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEachIndexed { column, topic ->
                        val index = row * 2 + column
                        Row(
                            Modifier.weight(1f).clip(RoundedCornerShape(6.dp))
                                .background(ticketInks[index])
                                .clickable(role = Role.Button) { onSelect(topic.route) }
                                .heightIn(min = 68.dp)
                                .drawBehind {
                                    val x = size.width - 32.dp.toPx()
                                    val radius = 4.dp.toPx()
                                    drawCircle(CinemaColors.Paper, radius, Offset(x, 0f))
                                    drawCircle(CinemaColors.Paper, radius, Offset(x, size.height))
                                    var y = 9.dp.toPx()
                                    while (y < size.height - radius) {
                                        drawCircle(Color.White.copy(alpha = .5f), .8.dp.toPx(), Offset(x, y))
                                        y += 5.dp.toPx()
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                topic.title, Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp),
                                color = CinemaColors.Paper, style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp,
                                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                            Box(Modifier.width(32.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                                Text("0${index + 1}", color = CinemaColors.Paper, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
