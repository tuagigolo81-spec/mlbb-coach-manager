
package com.mlbb.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class Player(
    val name: String,
    val role: String,
    val ovr: Int
)

data class Club(
    val name: String,
    val players: List<String>
)

data class MatchEvent(
    val minute: Int,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(10, 15, 30)
        window.navigationBarColor = android.graphics.Color.rgb(10, 15, 30)
        setContent {
            MaterialTheme {
                ManagerApp()
            }
        }
    }
}

@Composable
fun ManagerApp() {
    val dark = Color(0xFF0A0F1E)
    val panel = Color(0xFF172238)
    val blue = Color(0xFF28A9FF)
    val goldColor = Color(0xFFFFC857)

    var page by remember { mutableStateOf("HOME") }
    var teamName by remember { mutableStateOf("YOUR TEAM") }

    var players by remember {
        mutableStateOf(
            listOf(
                Player("Ryu", "EXP", 85),
                Player("Kaizen", "JUNGLE", 88),
                Player("Nox", "MID", 86),
                Player("Arven", "GOLD", 87),
                Player("Zeon", "ROAM", 84)
            )
        )
    }

    val clubs = remember {
        listOf(
            Club("RRQ Hoshi", listOf("Roster data belum diverifikasi")),
            Club("ONIC", listOf("Roster data belum diverifikasi")),
            Club("EVOS", listOf("Roster data belum diverifikasi")),
            Club("Alter Ego", listOf("Roster data belum diverifikasi")),
            Club("Bigetron", listOf("Roster data belum diverifikasi")),
            Club("Geek Fam", listOf("Roster data belum diverifikasi")),
            Club("Dewa United", listOf("Roster data belum diverifikasi")),
            Club("Rebellion Esports", listOf("Roster data belum diverifikasi")),
            Club("Team Liquid ID", listOf("Roster data belum diverifikasi"))
        )
    }

    var opponent by remember { mutableStateOf("ONIC") }
    var matchRunning by remember { mutableStateOf(false) }
    var matchPaused by remember { mutableStateOf(false) }
    var matchFinished by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    var speed by remember { mutableIntStateOf(1) }

    var blueKills by remember { mutableIntStateOf(0) }
    var redKills by remember { mutableIntStateOf(0) }
    var blueGold by remember { mutableIntStateOf(1500) }
    var redGold by remember { mutableIntStateOf(1500) }
    var blueTurrets by remember { mutableIntStateOf(0) }
    var redTurrets by remember { mutableIntStateOf(0) }
    var blueLord by remember { mutableIntStateOf(0) }
    var redLord by remember { mutableIntStateOf(0) }

    var events by remember { mutableStateOf(listOf<MatchEvent>()) }

    val heroes = listOf(
        "Tigreal", "Fanny", "Nolan", "Joy", "Arlott",
        "Claude", "Beatrix", "Valentina", "Mathilda", "Terizla"
    )

    fun resetMatch() {
        tick = 0
        blueKills = 0
        redKills = 0
        blueGold = 1500
        redGold = 1500
        blueTurrets = 0
        redTurrets = 0
        blueLord = 0
        redLord = 0
        events = emptyList()
        matchFinished = false
        matchPaused = false
        matchRunning = true
    }

    LaunchedEffect(matchRunning, matchPaused, speed) {
        while (matchRunning && !matchPaused && tick < 18) {
            delay((1800L / speed).coerceAtLeast(450L))
            tick++

            val minute = tick * 2
            val blueGain = Random.nextInt(250, 650)
            val redGain = Random.nextInt(250, 650)
            blueGold += blueGain
            redGold += redGain

            if (Random.nextInt(100) < 58) {
                if (Random.nextBoolean()) {
                    blueKills++
                    events = events + MatchEvent(minute, "$teamName mendapatkan kill!")
                } else {
                    redKills++
                    events = events + MatchEvent(minute, "$opponent mendapatkan kill!")
                }
            }

            if (tick % 4 == 0) {
                if (Random.nextBoolean()) {
                    blueTurrets++
                    events = events + MatchEvent(minute, "$teamName menghancurkan turret!")
                } else {
                    redTurrets++
                    events = events + MatchEvent(minute, "$opponent menghancurkan turret!")
                }
            }

            if (tick == 10) {
                if (Random.nextBoolean()) {
                    blueLord++
                    events = events + MatchEvent(minute, "$teamName mengamankan Lord!")
                } else {
                    redLord++
                    events = events + MatchEvent(minute, "$opponent mengamankan Lord!")
                }
            }

            if (tick >= 18) {
                matchRunning = false
                matchFinished = true
                events = events + MatchEvent(36, "Pertandingan selesai!")
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(dark)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "MLBB ESPORTS MANAGER",
                    color = blue,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "OFFLINE CAREER MODE",
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            }
            Text(
                "V3",
                color = goldColor,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("HOME", "TIM", "ROSTER", "LIGA", "MATCH").forEach {
                Button(
                    onClick = { page = it },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (page == it) blue else panel
                    )
                ) {
                    Text(it, fontSize = 10.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when (page) {
            "HOME" -> {
                Text(
                    "SELAMAT DATANG, MANAGER!",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                InfoPanel(panel) {
                    Text("Klub: $teamName", color = Color.White, fontSize = 18.sp)
                    Text("Jumlah pemain: ${players.size}", color = Color.LightGray)
                    Text("Mode: Offline Career", color = Color.LightGray)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Bangun tim, kelola roster, dan bawa klubmu menjadi juara.",
                    color = Color.LightGray
                )
                Spacer(Modifier.height(14.dp))
                GameButton("KELOLA TIM", blue) { page = "TIM" }
                GameButton("LIHAT LIGA", panel) { page = "LIGA" }
                GameButton("MULAI PERTANDINGAN", goldColor) { page = "MATCH" }
            }

            "TIM" -> {
                Text(
                    "MANAJEMEN TIM",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                var newName by remember(teamName) { mutableStateOf(teamName) }
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nama klub") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                GameButton("SIMPAN NAMA TIM", blue) {
                    teamName = newName.ifBlank { "YOUR TEAM" }
                }
                Spacer(Modifier.height(8.dp))
                Text("ROSTER UTAMA", color = goldColor, fontWeight = FontWeight.Bold)
                players.forEachIndexed { index, player ->
                    InfoPanel(panel) {
                        Text(
                            "${player.role}  •  ${player.name}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text("OVR ${player.ovr}", color = goldColor)
                        GameButton("EDIT PEMAIN", blue) {
                            page = "ROSTER"
                        }
                    }
                }
            }

            "ROSTER" -> {
                Text(
                    "DATABASE PEMAIN",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Atur nama, role, dan kekuatan pemain tim sendiri.",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(players.size) { index ->
                        val player = players[index]
                        var name by remember(player.name) {
                            mutableStateOf(player.name)
                        }
                        var role by remember(player.role) {
                            mutableStateOf(player.role)
                        }
                        var ovr by remember(player.ovr) {
                            mutableStateOf(player.ovr.toString())
                        }

                        InfoPanel(panel) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Nama pemain") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = role,
                                onValueChange = { role = it },
                                label = { Text("Role") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ovr,
                                onValueChange = { ovr = it.filter { c -> c.isDigit() }.take(2) },
                                label = { Text("OVR 1-99") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            GameButton("SIMPAN PEMAIN", blue) {
                                val updated = players.toMutableList()
                                updated[index] = Player(
                                    name.ifBlank { player.name },
                                    role.ifBlank { player.role },
                                    (ovr.toIntOrNull() ?: player.ovr).coerceIn(1, 99)
                                )
                                players = updated
                            }
                        }
                    }
                }
            }
            
            "LIGA" -> {
                Text(
                    "KLASEMEN LIGA",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))

                val standings = remember(clubs) {
                    clubs.mapIndexed { index, club ->
                        Triple(
                            club.name,
                            0,
                            100 - index * 3
                        )
                    }.sortedByDescending { it.third }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(standings.size) { index ->
                        val row = standings[index]
                        InfoPanel(panel) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${index + 1}. ${row.first}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${row.second} PTS",
                                    color = goldColor
                                )
                            }
                            Text(
                                "Data klasemen awal simulasi",
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            "MATCH" -> {
                Text(
                    "MATCH CENTER",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        InfoPanel(panel) {
                            Text("PILIH LAWAN", color = goldColor)
                            clubs.forEach { club ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (!matchRunning && !matchFinished) {
                                                opponent = club.name
                                            }
                                        }
                                        .padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(club.name, color = Color.White)
                                    Text(
                                        if (opponent == club.name) "DIPILIH" else "PILIH",
                                        color = if (opponent == club.name) goldColor else blue,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        InfoPanel(panel) {
                            Text(
                                "$teamName  VS  $opponent",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "SIMULASI PERTANDINGAN • BEST OF 3",
                                color = Color.LightGray,
                                fontSize = 10.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$blueKills", color = blue, fontSize = 26.sp)
                                    Text("KILL", color = Color.LightGray)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "${tick * 2}:00",
                                        color = goldColor,
                                        fontSize = 26.sp
                                    )
                                    Text("MENIT", color = Color.LightGray)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$redKills", color = Color(0xFFFF6464), fontSize = 26.sp)
                                    Text("KILL", color = Color.LightGray)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Gold: ${blueGold}  -  ${redGold}",
                                color = Color.White
                            )
                            Text(
                                "Turret: $blueTurrets  -  $redTurrets",
                                color = Color.LightGray
                            )
                            Text(
                                "Lord: $blueLord  -  $redLord",
                                color = Color.LightGray
                            )
                        }
                    }

                    item {
                        InfoPanel(panel) {
                            Text(
                                "ARENA BATTLE VIEW",
                                color = goldColor,
                                fontWeight = FontWeight.Bold
                            )
                            ArenaView(tick, blueKills, redKills)
                            Text(
                                "Visualisasi 2D sederhana dari jalannya pertandingan.",
                                color = Color.LightGray,
                                fontSize = 10.sp
                            )
                        }
                    }

                    item {
                        InfoPanel(panel) {
                            Text("DRAFT PICK", color = goldColor)
                            Text(
                                "Tim sendiri: ${heroes.take(5).joinToString(" • ")}",
                                color = Color.White
                            )
                            Text(
                                "$opponent: ${heroes.takeLast(5).reversed().joinToString(" • ")}",
                                color = Color.LightGray
                            )
                        }
                    }

                    item {
                        InfoPanel(panel) {
                            Text("KONTROL PERTANDINGAN", color = goldColor)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                GameButton("1X", if (speed == 1) blue else dark) {
                                    speed = 1
                                }
                                GameButton("2X", if (speed == 2) blue else dark) {
                                    speed = 2
                                }
                                GameButton("4X", if (speed == 4) blue else dark) {
                                    speed = 4
                                }
                            }

                            if (!matchRunning && !matchFinished) {
                                GameButton("MULAI MATCH", blue) {
                                    resetMatch()
                                }
                            }

                            if (matchRunning) {
                                GameButton(
                                    if (matchPaused) "LANJUTKAN" else "JEDA",
                                    goldColor
                                ) {
                                    matchPaused = !matchPaused
                                }
                            }

                            if (matchFinished) {
                                Text(
                                    if (blueKills >= redKills) "$teamName MENANG!" else "$opponent MENANG!",
                                    color = goldColor,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                GameButton("MAIN LAGI", blue) {
                                    resetMatch()
                                }
                            }
                        }
                    }

                    item {
                        InfoPanel(panel) {
                            Text("TIMELINE PERTANDINGAN", color = goldColor)
                            if (events.isEmpty()) {
                                Text(
                                    "Belum ada kejadian. Mulai pertandingan!",
                                    color = Color.LightGray
                                )
                            }
                            events.reversed().forEach { event ->
                                Text(
                                    "${event.minute}'  ${event.description}",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }

                    item {
                        InfoPanel(panel) {
                            Text("STATISTIK PEMAIN", color = goldColor)
                            players.forEach { player ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${player.role} - ${player.name}",
                                        color = Color.White
                                    )
                                    Text("OVR ${player.ovr}", color = blue)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "MVP: ${players.maxByOrNull { it.ovr }?.name ?: "-"}",
                                color = goldColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun ArenaView(
    tick: Int,
    blueKills: Int,
    redKills: Int
) {
    val blue = Color(0xFF28A9FF)
    val red = Color(0xFFFF6464)
    val gold = Color(0xFFFFC857)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color(0xFF101B2B), RoundedCornerShape(12.dp))
    ) {
        val w = size.width
        val h = size.height

        drawLine(
            Color(0xFF34445B),
            Offset(0f, h / 2),
            Offset(w, h / 2),
            strokeWidth = 3f
        )

        drawLine(
            Color(0xFF34445B),
            Offset(w * 0.25f, 0f),
            Offset(w * 0.25f, h),
            strokeWidth = 2f
        )

        drawLine(
            Color(0xFF34445B),
            Offset(w * 0.75f, 0f),
            Offset(w * 0.75f, h),
            strokeWidth = 2f
        )

        drawCircle(
            gold,
            radius = 17f,
            center = Offset(w / 2, h / 2)
        )

        for (i in 0 until 5) {
            val blueX = w * (0.08f + i * 0.105f) +
                ((tick + i) % 3) * 5f
            val blueY = h * (0.22f + (i % 3) * 0.25f)

            val redX = w * (0.92f - i * 0.105f) -
                ((tick + i) % 3) * 5f
            val redY = h * (0.22f + ((i + 1) % 3) * 0.25f)

            drawCircle(
                blue,
                radius = 9f,
                center = Offset(blueX, blueY)
            )

            drawCircle(
                red,
                radius = 9f,
                center = Offset(redX, redY)
            )
        }
    }

    Spacer(Modifier.height(6.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("BIRU: $blueKills KILL", color = blue, fontSize = 11.sp)
        Text("MERAH: $redKills KILL", color = red, fontSize = 11.sp)
    }
}

@Composable
fun InfoPanel(
    color: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        content = content
    )
}

@Composable
fun GameButton(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.padding(vertical = 3.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = 8.dp
        )
    ) {
        Text(
            label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
