
package com.mlbb.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val emblemColors = listOf(
    Color(0xFF18A8E8),
    Color(0xFFFFB52E),
    Color(0xFFE84B64),
    Color(0xFF8B6BDB),
    Color(0xFF21B68A),
    Color(0xFFDA6C35)
)

@Composable
fun LogoBadge(
    label: String,
    variant: Int,
    size: Int = 42
) {
    val color = emblemColors[
        ((variant % emblemColors.size) + emblemColors.size) % emblemColors.size
    ]

    Box(
        modifier = Modifier
            .size(size.dp)
            .background(
                color.copy(alpha = 0.18f),
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label.take(3).uppercase(),
            color = color,
            fontSize = (size / 3.5f).sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun StandingsScreen(
    teamName: String,
    ownLogo: Int,
    wins: Map<String, Int>,
    losses: Map<String, Int>,
    gold: Color,
    blue: Color,
    panel: Color
) {
    val allTeams = (mplTeams.map { it.name } + teamName).distinct()

    val sorted = allTeams.sortedWith(
        compareByDescending<String> { wins[it] ?: 0 }
            .thenByDescending { (wins[it] ?: 0) * 3 }
            .thenBy { it }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "KLASEMEN LIGA",
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "SEASON 18 • KLASMEN KARIER SIMULASI",
            color = gold,
            fontSize = 10.sp
        )

        Text(
            "Poin kemenangan: 3 • Semua tim mulai dari 0",
            color = Color.LightGray,
            fontSize = 10.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(panel, RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("#", color = gold, modifier = Modifier.width(24.dp))
            Text(
                "TIM",
                color = gold,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            Text("M", color = gold, modifier = Modifier.width(26.dp))
            Text("K", color = gold, modifier = Modifier.width(26.dp))
            Text("PTS", color = gold, modifier = Modifier.width(34.dp))
        }

        sorted.forEachIndexed { index, name ->
            val isOwn = name == teamName
            val w = wins[name] ?: 0
            val l = losses[name] ?: 0

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isOwn) Color(0xFF183451) else panel,
                        RoundedCornerShape(9.dp)
                    )
                    .padding(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${index + 1}",
                    color = gold,
                    modifier = Modifier.width(24.dp),
                    fontWeight = FontWeight.Bold
                )

                LogoBadge(
                    label = if (isOwn) "YOU"
                    else name.filter { it.isLetterOrDigit() }.take(3),
                    variant = if (isOwn) ownLogo
                    else (name.hashCode() and 0x7fffffff) % 6,
                    size = 34
                )

                Spacer(Modifier.width(7.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        name,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (isOwn) {
                        Text("KLUB KAMU", color = blue, fontSize = 8.sp)
                    }
                }

                Text(
                    "${w + l}",
                    color = Color.White,
                    modifier = Modifier.width(26.dp),
                    fontSize = 11.sp
                )

                Text(
                    "$l",
                    color = Color.LightGray,
                    modifier = Modifier.width(26.dp),
                    fontSize = 11.sp
                )

                Text(
                    "${w * 3}",
                    color = gold,
                    modifier = Modifier.width(34.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            "Catatan: emblem saat ini adalah desain grafis sementara, bukan logo resmi klub. Foto pemain resmi akan ditambahkan setelah aset gambarnya tersedia.",
            color = Color.LightGray,
            fontSize = 10.sp
        )
    }
}
