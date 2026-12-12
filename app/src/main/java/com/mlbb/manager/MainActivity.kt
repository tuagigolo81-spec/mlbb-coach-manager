
package com.mlbb.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ManagerGame() }
    }
}

data class Player(
    val role: String,
    val name: String,
    val ovr: Int
)

data class Standing(
    val name: String,
    val played: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val points: Int = 0
)

@Composable
fun ManagerGame() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("career_v2", 0)
    }

    var teamName by remember {
        mutableStateOf(
            prefs.getString("team", "My Esports Team") ?: "My Esports Team"
        )
    }

    val players = remember {
        mutableStateListOf(
            Player("EXP", prefs.getString("p0", "Ryu") ?: "Ryu", prefs.getInt("o0", 85)),
            Player("Jungler", prefs.getString("p1", "Kaizen") ?: "Kaizen", prefs.getInt("o1", 88)),
            Player("Mid", prefs.getString("p2", "Nox") ?: "Nox", prefs.getInt("o2", 86)),
            Player("Gold", prefs.getString("p3", "Arven") ?: "Arven", prefs.getInt("o3", 87)),
            Player("Roamer", prefs.getString("p4", "Zeon") ?: "Zeon", prefs.getInt("o4", 84))
        )
    }

    val professionalTeams = listOf(
        "RRQ Hoshi",
        "ONIC",
        "EVOS",
        "Alter Ego",
        "Bigetron",
        "Geek Fam",
        "Dewa United",
        "Rebellion Esports",
        "Team Liquid ID"
    )

    val standings = remember {
        mutableStateListOf<Standing>().apply {
            add(Standing("My Esports Team"))
            professionalTeams.forEach { add(Standing(it)) }
        }
    }

    var page by remember { mutableIntStateOf(0) }
    var opponent by remember { mutableStateOf(professionalTeams[0]) }
    var message by remember { mutableStateOf("Selamat datang, Coach!") }
    var matchLog by remember { mutableStateOf(listOf<String>()) }
    var result by remember { mutableStateOf("Belum ada pertandingan.") }
    var mvp by remember { mutableStateOf("-") }
    var killsBlue by remember { mutableIntStateOf(0) }
    var killsRed by remember { mutableIntStateOf(0) }
    var goldBlue by remember { mutableIntStateOf(0) }
    var goldRed by remember { mutableIntStateOf(0) }
    var turretsBlue by remember { mutableIntStateOf(0) }
    var turretsRed by remember { mutableIntStateOf(0) }
    var lordWinner by remember { mutableStateOf("-") }
    var editingPlayer by remember { mutableIntStateOf(-1) }
    var editingTeam by remember { mutableStateOf(false) }
    var draftShown by remember { mutableStateOf(false) }

    fun saveCareer() {
        prefs.edit().apply {
            putString("team", teamName)
            players.forEachIndexed { index, player ->
                putString("p$index", player.name)
                putInt("o$index", player.ovr)
            }
            apply()
        }
    }

    fun updateStanding(name: String, won: Boolean) {
        val index = standings.indexOfFirst { it.name == name }
        if (index >= 0) {
            val old = standings[index]
            standings[index] = old.copy(
                played = old.played + 1,
                wins = old.wins + if (won) 1 else 0,
                losses = old.losses + if (won) 0 else 1,
                points = old.points + if (won) 3 else 0
            )
        }
    }

    fun simulateMatch() {
        val ownPower = players.sumOf { it.ovr } / 5
        val enemyPower = Random.nextInt(80, 96)
        val won = ownPower + Random.nextInt(-10, 11) >=
            enemyPower + Random.nextInt(-10, 11)

        killsBlue = Random.nextInt(10, 27)
        killsRed = Random.nextInt(8, 26)
        goldBlue = Random.nextInt(38000, 55000)
        goldRed = Random.nextInt(38000, 55000)
        turretsBlue = Random.nextInt(4, 10)
        turretsRed = Random.nextInt(2, 9)
        lordWinner = if (Random.nextBoolean()) teamName else opponent

        result = if (won) "$teamName MENANG!" else "$opponent MENANG!"
        mvp = players.random().let { "${it.name} (${it.role})" }

        matchLog = listOf(
            "DRAFT PICK: Kedua tim menyelesaikan pemilihan hero.",
            "00:00 - Pertandingan dimulai!",
            "EARLY GAME - Para pemain mengamankan lane.",
            "FIRST BLOOD - Pertarungan pertama terjadi!",
            "TURTLE - Kedua tim memperebutkan objektif.",
            "MID GAME - Team fight besar terjadi.",
            "LORD - $lordWinner berhasil mengamankan Lord.",
            "LATE GAME - Kedua tim menyerang base lawan.",
            "HASIL AKHIR - $result"
        )

        updateStanding(teamName, won)
        updateStanding(opponent, !won)
        message = "Pertandingan melawan $opponent selesai."
        draftShown = true
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFFC857),
            background = Color(0xFF101522),
            surface = Color(0xFF202B40)
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF101522))
                .padding(12.dp)
        ) {
            Text(
                "MLBB ESPORTS MANAGER",
                color = Color(0xFFFFC857),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "OFFLINE MANAGER CAREER V2",
                color = Color.LightGray,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("HOME", "TIM", "LIGA", "MATCH").forEachIndexed { index, label ->
                    Button(
                        onClick = { page = index },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(3.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (page == index)
                                Color(0xFFB8860B) else Color(0xFF304A70)
                        )
                    ) {
                        Text(label, fontSize = 11.sp)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            when (page) {
                0 -> {
                    Text("DASHBOARD KARIER", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    InfoCard("TIM KAMU", teamName)
                    InfoCard("KEKUATAN ROSTER", "${players.sumOf { it.ovr } / 5} OVR")
                    InfoCard("BERITA TIM", message)
                    Spacer(Modifier.height(10.dp))
                    GameButton("UBAH NAMA TIM") { editingTeam = true }
                    GameButton("LIHAT PERTANDINGAN") { page = 3 }
                }

                1 -> {
                    Text("MANAJEMEN ROSTER", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(teamName, color = Color(0xFFFFC857))
                    Spacer(Modifier.height(8.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(players) { index, player ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF202B40)
                                )
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(player.role, color = Color(0xFFFFC857), fontSize = 12.sp)
                                        Text(player.name, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("OVR ${player.ovr}", color = Color.LightGray)
                                    }
                                    Button(onClick = { editingPlayer = index }) {
                                        Text("EDIT")
                                    }
                                }
                            }
                        }
                    }
                    GameButton("SIMPAN ROSTER") {
                        saveCareer()
                        message = "Roster berhasil disimpan."
                    }
                }

                2 -> {
                    Text("KLASEMEN LIGA", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Menang = 3 poin | Kalah = 0 poin", color = Color.LightGray, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))

                    val sorted = standings.sortedWith(
                        compareByDescending<Standing> { it.points }
                            .thenByDescending { it.wins }
                    )

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(sorted) { index, club ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (club.name == teamName)
                                        Color(0xFF51401C) else Color(0xFF202B40)
                                )
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${index + 1}.", color = Color(0xFFFFC857), modifier = Modifier.width(28.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(club.name, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("${club.played} main | ${club.wins} menang | ${club.losses} kalah", color = Color.LightGray, fontSize = 11.sp)
                                    }
                                    Text("${club.points} PTS", color = Color(0xFFFFC857), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    Text("MATCH CENTER", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(teamName, color = Color(0xFFFFC857), fontWeight = FontWeight.Bold)
                    Text("PILIH LAWAN", color = Color.LightGray, fontSize = 11.sp)

                    professionalTeams.forEach { club ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = opponent == club,
                                onClick = { opponent = club }
                            )
                            Text(club, color = Color.White)
                        }
                    }

                    GameButton("MULAI SIMULASI PERTANDINGAN") {
                        simulateMatch()
                    }

                    if (draftShown) {
                        Spacer(Modifier.height(8.dp))
                        Text(result, color = Color(0xFFFFC857), fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("$teamName  $killsBlue - $killsRed  $opponent", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Gold: $goldBlue - $goldRed", color = Color.LightGray)
                        Text("Turret: $turretsBlue - $turretsRed", color = Color.LightGray)
                        Text("Lord: $lordWinner", color = Color.LightGray)
                        Text("MVP: $mvp", color = Color(0xFFFFC857))

                        Text("JALANNYA PERTANDINGAN", color = Color.White, fontWeight = FontWeight.Bold)
                        LazyColumn {
                            itemsIndexed(matchLog) { _, line ->
                                Text("• $line", color = Color.LightGray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingTeam) {
        var newName by remember { mutableStateOf(teamName) }
        AlertDialog(
            onDismissRequest = { editingTeam = false },
            title = { Text("Ubah nama tim") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nama tim") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val oldName = teamName
                    teamName = newName.ifBlank { oldName }
                    val index = standings.indexOfFirst { it.name == oldName }
                    if (index >= 0) standings[index] = standings[index].copy(name = teamName)
                    saveCareer()
                    editingTeam = false
                }) { Text("SIMPAN") }
            },
            dismissButton = {
                TextButton(onClick = { editingTeam = false }) { Text("BATAL") }
            }
        )
    }

    if (editingPlayer >= 0) {
        val index = editingPlayer
        var newName by remember(index) { mutableStateOf(players[index].name) }
        var newOvr by remember(index) { mutableStateOf(players[index].ovr.toString()) }

        AlertDialog(
            onDismissRequest = { editingPlayer = -1 },
            title = { Text("Edit ${players[index].role}") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nama pemain") }
                    )
                    OutlinedTextField(
                        value = newOvr,
                        onValueChange = { newOvr = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Overall 1-99") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val score = (newOvr.toIntOrNull() ?: 50).coerceIn(1, 99)
                    players[index] = players[index].copy(
                        name = newName.ifBlank { players[index].name },
                        ovr = score
                    )
                    saveCareer()
                    editingPlayer = -1
                }) { Text("SIMPAN") }
            },
            dismissButton = {
                TextButton(onClick = { editingPlayer = -1 }) { Text("BATAL") }
            }
        )
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF202B40))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, color = Color(0xFFFFC857), fontSize = 11.sp)
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GameButton(title: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(9.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF304A70))
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
    }
}
