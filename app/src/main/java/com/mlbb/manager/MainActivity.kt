
package com.mlbb.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class ProPlayer(
    val name: String,
    val role: String,
    val ovr: Int
)

data class GamePlayer(
    val name: String,
    val role: String,
    val ovr: Int,
    val hero: String = "Belum dipilih",
    val kills: Int = 0,
    val deaths: Int = 0,
    val assists: Int = 0,
    val gold: Int = 0,
    val damage: Int = 0
)

data class ProTeam(
    val name: String,
    val players: List<ProPlayer>
)

data class GameEvent(
    val minute: Int,
    val message: String
)

val roleList = listOf("EXP", "JUNGLE", "MID", "GOLD", "ROAM")

val heroDatabase = mapOf(
    "EXP" to listOf("Yu Zhong", "Terizla", "Arlott", "Edith", "X.Borg", "Phoveus", "Cici", "Khaleed"),
    "JUNGLE" to listOf("Fanny", "Nolan", "Joy", "Ling", "Hayabusa", "Fredrinn", "Suyou"),
    "MID" to listOf("Valentina", "Yve", "Lylia", "Novaria", "Luo Yi", "Vexana", "Zhuxin", "Pharsa"),
    "GOLD" to listOf("Claude", "Beatrix", "Brody", "Bruno", "Harith", "Moskov", "Ixia", "Granger"),
    "ROAM" to listOf("Tigreal", "Mathilda", "Minotaur", "Chip", "Khufra", "Lolita", "Chou", "Hylos")
)

val mplTeams = listOf(
    ProTeam("ONIC", listOf(
        ProPlayer("LUTPI", "EXP", 92),
        ProPlayer("KAIRI", "JUNGLE", 96),
        ProPlayer("SANZ", "MID", 95),
        ProPlayer("KELRA", "GOLD", 96),
        ProPlayer("KIBOY", "ROAM", 94),
        ProPlayer("SSAMUEL", "ROAM", 86),
        ProPlayer("Killuaa", "MID", 85)
    )),
    ProTeam("RRQ Hoshi", listOf(
        ProPlayer("JOSHUA", "EXP", 88),
        ProPlayer("DEMONKITE", "JUNGLE", 94),
        ProPlayer("HAJIRIN", "MID", 89),
        ProPlayer("ARTHUR", "GOLD", 90),
        ProPlayer("SAID", "ROAM", 89),
        ProPlayer("HABIL", "GOLD", 87),
        ProPlayer("CLAYYY", "MID", 91),
        ProPlayer("Excellent99", "ROAM", 86),
        ProPlayer("Faviannn", "JUNGLE", 87)
    )),
    ProTeam("Bigetron by Vitality", listOf(
        ProPlayer("SHOGUN", "EXP", 93),
        ProPlayer("NNAEL", "JUNGLE", 94),
        ProPlayer("MORENOOO", "MID", 94),
        ProPlayer("EMANN", "GOLD", 95),
        ProPlayer("FINN", "ROAM", 92),
        ProPlayer("MIGUEL", "GOLD", 87)
    )),
    ProTeam("EVOS", listOf(
        ProPlayer("VELL", "EXP", 90),
        ProPlayer("ALBERTTT", "JUNGLE", 95),
        ProPlayer("Ryzaa", "MID", 87),
        ProPlayer("ERLAN", "GOLD", 90),
        ProPlayer("MUEZZA", "ROAM", 89),
        ProPlayer("RENDYYY", "EXP", 87),
        ProPlayer("EgaTzy", "ROAM", 86)
    )),
    ProTeam("NAVI", listOf(
        ProPlayer("KARSS", "EXP", 90),
        ProPlayer("ANDORYUUU", "JUNGLE", 91),
        ProPlayer("JIIZEE", "MID", 91),
        ProPlayer("ZEONN", "GOLD", 92),
        ProPlayer("APRHO", "ROAM", 90),
        ProPlayer("FEBBB", "EXP", 87),
        ProPlayer("Joshuaa", "JUNGLE", 86)
    )),
    ProTeam("Geek Fam", listOf(
        ProPlayer("MARCEL", "EXP", 88),
        ProPlayer("NAZARA", "JUNGLE", 89),
        ProPlayer("ABOYY", "MID", 91),
        ProPlayer("KENNZYYSKIE", "GOLD", 89),
        ProPlayer("Frenzyy", "ROAM", 87),
        ProPlayer("FEBRIII", "EXP", 86),
        ProPlayer("MAYKIDSS", "JUNGLE", 86)
    )),
    ProTeam("Dewa United", listOf(
        ProPlayer("QINN", "EXP", 88),
        ProPlayer("Hazle", "JUNGLE", 87),
        ProPlayer("OCTA", "MID", 89),
        ProPlayer("MAYBEEE", "GOLD", 88),
        ProPlayer("ITOSHI KESU", "ROAM", 87),
        ProPlayer("RUL GOOD", "ROAM", 85),
        ProPlayer("SHANEE", "ROAM", 85)
    )),
    ProTeam("Alter Ego", listOf(
        ProPlayer("Nino", "EXP", 92),
        ProPlayer("Reyy", "JUNGLE", 88),
        ProPlayer("Dalvin", "MID", 89),
        ProPlayer("Dingarai", "GOLD", 88),
        ProPlayer("Alexander", "ROAM", 89),
        ProPlayer("Halim", "MID", 86),
        ProPlayer("Affan", "JUNGLE", 86),
        ProPlayer("Ivann", "ROAM", 85)
    )),
    ProTeam("Team Liquid ID", listOf(
        ProPlayer("ARAN", "EXP", 91),
        ProPlayer("KEVIN", "JUNGLE", 91),
        ProPlayer("DRICHEL", "MID", 90),
        ProPlayer("KEVEN", "GOLD", 91),
        ProPlayer("LYONI", "ROAM", 89),
        ProPlayer("ANAVER", "MID", 87)
    ))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(10, 15, 30)
        window.navigationBarColor = android.graphics.Color.rgb(10, 15, 30)

        setContent {
            MaterialTheme {
                ManagerV6()
            }
        }
    }
}

@Composable
fun ManagerV6() {
    val background = Color(0xFF0A0F1E)
    val panel = Color(0xFF172238)
    val blue = Color(0xFF28A9FF)
    val red = Color(0xFFFF626F)
    val gold = Color(0xFFFFC857)

    var page by remember { mutableStateOf("HOME") }
    var teamName by remember { mutableStateOf("YOUR TEAM") }
    var opponent by remember { mutableStateOf("ONIC") }

    var myPlayers by remember {
        mutableStateOf(
            listOf(
                GamePlayer("Ryu", "EXP", 85),
                GamePlayer("Kaizen", "JUNGLE", 88),
                GamePlayer("Nox", "MID", 86),
                GamePlayer("Arven", "GOLD", 87),
                GamePlayer("Zeon", "ROAM", 84)
            )
        )
    }

    var enemyPlayers by remember { mutableStateOf(emptyList<GamePlayer>()) }

    var matchStarted by remember { mutableStateOf(false) }
    var matchRunning by remember { mutableStateOf(false) }
    var matchPaused by remember { mutableStateOf(false) }
    var matchFinished by remember { mutableStateOf(false) }

    var tick by remember { mutableIntStateOf(0) }
    var speed by remember { mutableIntStateOf(1) }

    var events by remember { mutableStateOf(emptyList<GameEvent>()) }
    var blueKills by remember { mutableIntStateOf(0) }
    var redKills by remember { mutableIntStateOf(0) }
    var blueGold by remember { mutableIntStateOf(1500) }
    var redGold by remember { mutableIntStateOf(1500) }

    var selectedPlayerIndex by remember { mutableIntStateOf(-1) }
    var showHeroPicker by remember { mutableStateOf(false) }
    var editedTeamName by remember { mutableStateOf(teamName) }
var selectedLogo by remember { mutableIntStateOf(0) }

val teamWins = remember {
    mutableStateMapOf<String, Int>().apply {
        mplTeams.forEach { put(it.name, 0) }
    }
}

val teamLosses = remember {
    mutableStateMapOf<String, Int>().apply {
        mplTeams.forEach { put(it.name, 0) }
    }
}

var resultRecorded by remember { mutableStateOf(false) }
    fun prepareEnemy() {
        val team = mplTeams.first { it.name == opponent }
        enemyPlayers = roleList.map { role ->
            val player = team.players.firstOrNull { it.role == role }
                ?: ProPlayer("Pemain $role", role, 80)

            GamePlayer(
                player.name,
                role,
                player.ovr,
                heroDatabase[role]!!.random()
            )
        }
    }

    fun startNewMatch() {
        if (enemyPlayers.isEmpty()) prepareEnemy()

        myPlayers = myPlayers.map {
            it.copy(kills = 0, deaths = 0, assists = 0, gold = 0, damage = 0)
        }

        enemyPlayers = enemyPlayers.map {
            it.copy(kills = 0, deaths = 0, assists = 0, gold = 0, damage = 0)
        }

        tick = 0
        blueKills = 0
        redKills = 0
        blueGold = 1500
        redGold = 1500
        events = emptyList()

matchStarted = true
resultRecorded = false
matchFinished = false
matchPaused = false
matchRunning = true
    }

    LaunchedEffect(matchRunning, matchPaused, speed) {
        while (matchRunning && !matchPaused && tick < 180) {
            delay(1000L)

            val previousTick = tick
            tick = (tick + speed).coerceAtMost(180)

            val minute = tick / 60

            if (tick % 10 < speed) {
                blueGold += Random.nextInt(250, 650)
                redGold += Random.nextInt(250, 650)

                if (Random.nextInt(100) < 65) {
                    if (Random.nextBoolean()) {
                        blueKills++

                        val index = Random.nextInt(myPlayers.size)
                        val updated = myPlayers.toMutableList()

                        updated[index] = updated[index].copy(
                            kills = updated[index].kills + 1,
                            gold = updated[index].gold + 180,
                            damage = updated[index].damage + Random.nextInt(800, 2200)
                        )

                        myPlayers = updated
                        events = events + GameEvent(
                            minute,
                            "${updated[index].name} mendapatkan kill!"
                        )
                    } else if (enemyPlayers.isNotEmpty()) {
                        redKills++

                        val index = Random.nextInt(enemyPlayers.size)
                        val updated = enemyPlayers.toMutableList()

                        updated[index] = updated[index].copy(
                            kills = updated[index].kills + 1,
                            gold = updated[index].gold + 180,
                            damage = updated[index].damage + Random.nextInt(800, 2200)
                        )

                        enemyPlayers = updated
                        events = events + GameEvent(
                            minute,
                            "${updated[index].name} dari $opponent mendapatkan kill!"
                        )
                    }
                }
            }

            if (
                tick / 30 > previousTick / 30 &&
                myPlayers.isNotEmpty() &&
                enemyPlayers.isNotEmpty()
            ) {
                val blueIndex = Random.nextInt(myPlayers.size)
                val redIndex = Random.nextInt(enemyPlayers.size)

                val blueUpdated = myPlayers.toMutableList()
                val redUpdated = enemyPlayers.toMutableList()

                blueUpdated[blueIndex] = blueUpdated[blueIndex].copy(
                    assists = blueUpdated[blueIndex].assists + 1
                )

                redUpdated[redIndex] = redUpdated[redIndex].copy(
                    deaths = redUpdated[redIndex].deaths + 1
                )

                myPlayers = blueUpdated
                enemyPlayers = redUpdated
            }

            if (tick >= 180) {
    matchRunning = false
    matchFinished = true

    if (!resultRecorded) {
        resultRecorded = true

        if (blueKills >= redKills) {
            teamWins[teamName] = (teamWins[teamName] ?: 0) + 1
            teamLosses[opponent] = (teamLosses[opponent] ?: 0) + 1
        } else {
            teamWins[opponent] = (teamWins[opponent] ?: 0) + 1
            teamLosses[teamName] = (teamLosses[teamName] ?: 0) + 1
        }
    }

    events = events + GameEvent(3, "Pertandingan selesai!")
            }
            }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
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
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "V5 • OFFLINE CAREER",
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            }

            Text(
                "SEASON 18",
                color = gold,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf("HOME", "TEAM", "OPPONENT", "DRAFT", "MATCH", "TABLE").forEach { tab ->
                Button(
                    onClick = { page = tab },
                    modifier = Modifier.width(82.dp),
                    contentPadding = PaddingValues(
                        horizontal = 2.dp,
                        vertical = 5.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (page == tab) blue else panel
                    )
                ) {
                    Text(tab, fontSize = 9.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (page) {
                "HOME" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "WELCOME, MANAGER!",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        InfoCard(panel) {
                            Text("KLUB KAMU", color = gold)
                            Text(
                                teamName,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Pemain: ${myPlayers.size} • Lawan: $opponent",
                                color = Color.LightGray
                            )
                        }

                        InfoCard(panel) {
                            Text("FITUR V5", color = gold)
                            Text("• Roster pemain dan pemilihan hero", color = Color.White)
                            Text("• Draft pick dan auto pick lawan", color = Color.White)
                            Text("• Simulasi pertandingan 3 menit", color = Color.White)
                            Text("• Statistik individu dan MVP", color = Color.White)
                            Text("• Tampilan portrait", color = Color.White)
                        }

                        GameButton("KELOLA ROSTER", blue) {
                            page = "TEAM"
                        }

                        GameButton("PILIH LAWAN", panel) {
                            page = "OPPONENT"
                        }

                        GameButton("MULAI DRAFT PICK", gold) {
                            page = "DRAFT"
                        }

                        GameButton("MATCH CENTER", panel) {
                            page = "MATCH"
                        }
                    }
                }

                "TEAM" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "ROSTER TIM SENDIRI",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = editedTeamName,
                            onValueChange = { editedTeamName = it },
                            label = { Text("Nama klub") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        GameButton("SIMPAN NAMA KLUB", blue) {
                            teamName = editedTeamName.ifBlank { "YOUR TEAM" }
                        }

Text(
    "PILIH LOGO KLUB",
    color = gold,
    fontWeight = FontWeight.Bold
)

Row(
    modifier = Modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    (0..5).forEach { logo ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextButton(
                onClick = { selectedLogo = logo }
            ) {
                LogoBadge(
                    label = "YOU",
                    variant = logo,
                    size = 54
                )
            }

            Text(
                if (selectedLogo == logo) "DIPILIH"
                else "LOGO ${logo + 1}",
                color = if (selectedLogo == logo) gold
                else Color.LightGray,
                fontSize = 9.sp
            )
        }
    }
}

                        myPlayers.forEachIndexed { index, player ->
                            InfoCard(panel) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            player.role,
                                            color = gold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            player.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "OVR ${player.ovr}",
                                            color = Color.LightGray
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            player.hero,
                                            color = blue,
                                            fontWeight = FontWeight.Bold
                                        )

                                        GameButton("PILIH HERO", blue) {
                                            selectedPlayerIndex = index
                                            showHeroPicker = true
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            "Hero yang dipilih akan dibawa pemain ke pertandingan.",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }

                "OPPONENT" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "PILIH TIM LAWAN",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        mplTeams.forEach { team ->
                            InfoCard(panel) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            team.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "${team.players.size} pemain terdaftar",
                                            color = Color.LightGray,
                                            fontSize = 11.sp
                                        )
                                    }

                                    GameButton(
                                        if (opponent == team.name) "DIPILIH" else "PILIH",
                                        if (opponent == team.name) gold else blue
                                    ) {
                                        opponent = team.name
                                        enemyPlayers = emptyList()
                                    }
                                }
                            }
                        }

                        Text(
                            "Lineup lawan disusun otomatis berdasarkan role.",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }

                "DRAFT" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "DRAFT PICK",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "$teamName VS $opponent",
                            color = gold,
                            fontWeight = FontWeight.Bold
                        )

                        InfoCard(panel) {
                            Text("TIM KAMU • PILIH HERO", color = blue)

                            myPlayers.forEachIndexed { index, player ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${player.role} • ${player.name}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            player.hero,
                                            color = gold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    GameButton("PILIH", blue) {
                                        selectedPlayerIndex = index
                                        showHeroPicker = true
                                    }
                                }
                            }
                        }

                        InfoCard(panel) {
                            Text("TIM LAWAN • AUTO PICK", color = red)

                            val enemy = mplTeams.first { it.name == opponent }

                            roleList.forEach { role ->
                                val player = enemy.players.firstOrNull {
                                    it.role == role
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${player?.name ?: "Pemain $role"} ($role)",
                                        color = Color.White
                                    )

                                    Text(
                                        enemyPlayers.firstOrNull {
                                            it.role == role
                                        }?.hero ?: "Auto pick saat mulai",
                                        color = gold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        GameButton("AUTO PICK HERO LAWAN", panel) {
                            prepareEnemy()
                        }

                        GameButton("MULAI PERTANDINGAN", gold) {
                            if (myPlayers.all {
                                it.hero != "Belum dipilih"
                            }) {
                                prepareEnemy()
                                startNewMatch()
                                page = "MATCH"
                            }
                        }

                        if (myPlayers.any {
                            it.hero == "Belum dipilih"
                        }) {
                            Text(
                                "Pilih hero untuk kelima pemain timmu terlebih dahulu.",
                                color = red,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                "TABLE" -> {
    StandingsScreen(
        teamName = teamName,
        ownLogo = selectedLogo,
        wins = teamWins.toMap(),
        losses = teamLosses.toMap(),
        gold = gold,
        blue = blue,
        panel = panel
    )
                }
                "MATCH" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "MATCH CENTER",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        InfoCard(panel) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        teamName,
                                        color = blue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "$blueKills KILL",
                                        color = Color.White,
                                        fontSize = 21.sp
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        String.format("%02d:%02d", tick / 60, tick % 60),
                                        color = gold,
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        "GAME TIME",
                                        color = Color.LightGray,
                                        fontSize = 9.sp
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        opponent,
                                        color = red,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "$redKills KILL",
                                        color = Color.White,
                                        fontSize = 21.sp
                                    )
                                }
                            }

                            Text(
                                "GOLD  $blueGold  -  $redGold",
                                color = gold,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        InfoCard(panel) {
                            Text(
                                "LINEUP KEDUA TIM",
                                color = gold,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("TIM KAMU", color = blue, fontWeight = FontWeight.Bold)
                                    myPlayers.forEach {
                                        PlayerLine(it, blue)
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text("LAWAN", color = red, fontWeight = FontWeight.Bold)
                                    enemyPlayers.forEach {
                                        PlayerLine(it, red)
                                    }
                                }
                            }
                        }

                        InfoCard(panel) {
                            Text("ARENA 2D", color = gold, fontWeight = FontWeight.Bold)
                            BattleArena(tick, blueKills, redKills)
                        }

                        InfoCard(panel) {
                            Text(
                                "KONTROL MATCH",
                                color = gold,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                GameButton("1X", if (speed == 1) blue else panel) {
                                    speed = 1
                                }
                                GameButton("2X", if (speed == 2) blue else panel) {
                                    speed = 2
                                }
                                GameButton("4X", if (speed == 4) blue else panel) {
                                    speed = 4
                                }
                            }

                            if (!matchStarted || matchFinished) {
                                GameButton("MULAI / ULANG MATCH", gold) {
                                    if (myPlayers.all {
                                        it.hero != "Belum dipilih"
                                    }) {
                                        if (enemyPlayers.isEmpty()) {
                                            prepareEnemy()
                                        }
                                        startNewMatch()
                                    } else {
                                        page = "DRAFT"
                                    }
                                }
                            }

                            if (matchRunning) {
                                GameButton(
                                    if (matchPaused) "LANJUTKAN" else "JEDA",
                                    blue
                                ) {
                                    matchPaused = !matchPaused
                                }
                            }

                            if (matchFinished) {
                                Text(
                                    if (blueKills >= redKills) {
                                        "$teamName MENANG!"
                                    } else {
                                        "$opponent MENANG!"
                                    },
                                    color = gold,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        InfoCard(panel) {
                            Text("STATISTIK TIM", color = gold, fontWeight = FontWeight.Bold)
                            Text("Kill: $blueKills - $redKills", color = Color.White)
                            Text("Gold: $blueGold - $redGold", color = Color.White)
                            Text(
                                "Pemain tim: ${myPlayers.size} • Pemain lawan: ${enemyPlayers.size}",
                                color = Color.LightGray
                            )
                        }

                        InfoCard(panel) {
                            Text("STATISTIK INDIVIDU", color = gold, fontWeight = FontWeight.Bold)

                            Text("TIM KAMU", color = blue)
                            myPlayers.forEach {
                                PlayerStats(it)
                            }

                            Text("TIM LAWAN", color = red)
                            enemyPlayers.forEach {
                                PlayerStats(it)
                            }
                        }

                        InfoCard(panel) {
                            Text("TIMELINE", color = gold, fontWeight = FontWeight.Bold)

                            if (events.isEmpty()) {
                                Text("Belum ada kejadian.", color = Color.LightGray)
                            }

                            events.reversed().forEach {
                                Text(
                                    "${it.minute}'  ${it.message}",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        InfoCard(panel) {
                            val mvp = myPlayers.maxByOrNull {
                                it.kills * 3 + it.assists + it.damage / 1000
                            }

                            Text("MVP TIM KAMU", color = gold)
                            Text(
                                mvp?.name ?: "-",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHeroPicker && selectedPlayerIndex in myPlayers.indices) {
        val player = myPlayers[selectedPlayerIndex]

        AlertDialog(
            onDismissRequest = {
                showHeroPicker = false
            },
            title = {
                Text("Pilih Hero • ${player.role}")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 350.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    heroDatabase[player.role].orEmpty().distinct().forEach { hero ->
                        TextButton(
                            onClick = {
                                val updated = myPlayers.toMutableList()
                                updated[selectedPlayerIndex] = player.copy(hero = hero)
                                myPlayers = updated
                                showHeroPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(hero)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showHeroPicker = false
                }) {
                    Text("TUTUP")
                }
            }
        )
    }
}

@Composable
fun PlayerLine(player: GamePlayer, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFF101B2B), RoundedCornerShape(7.dp))
            .padding(6.dp)
    ) {
        Text(
            player.role,
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            player.name,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            player.hero,
            color = Color(0xFFFFC857),
            fontSize = 10.sp
        )
    }
}

@Composable
fun PlayerStats(player: GamePlayer) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .background(Color(0xFF101B2B), RoundedCornerShape(7.dp))
            .padding(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "${player.name} • ${player.hero}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "OVR ${player.ovr}",
                color = Color(0xFFFFC857),
                fontSize = 10.sp
            )
        }

        Text(
            "K ${player.kills}  D ${player.deaths}  A ${player.assists}   Gold ${player.gold}",
            color = Color.LightGray,
            fontSize = 10.sp
        )

        Text(
            "Damage: ${player.damage}",
            color = Color(0xFF28A9FF),
            fontSize = 10.sp
        )
    }
}

@Composable
fun BattleArena(
    tick: Int,
    blueKills: Int,
    redKills: Int
) {
    val blue = Color(0xFF28A9FF)
    val red = Color(0xFFFF626F)
    val gold = Color(0xFFFFC857)

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFF101B2B), RoundedCornerShape(10.dp))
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
                    ((tick + i) % 4) * 5f
                val blueY = h * (0.18f + (i % 3) * 0.28f)

                val redX = w * (0.92f - i * 0.105f) -
                    ((tick + i) % 4) * 5f
                val redY = h * (0.18f + ((i + 1) % 3) * 0.28f)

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

        Spacer(Modifier.height(5.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("BLUE: $blueKills KILL", color = blue, fontSize = 10.sp)
            Text("RED: $redKills KILL", color = red, fontSize = 10.sp)
        }
    }
}

@Composable
fun InfoCard(
    color: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color, RoundedCornerShape(11.dp))
            .padding(11.dp),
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
        modifier = Modifier.padding(vertical = 2.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        contentPadding = PaddingValues(
            horizontal = 11.dp,
            vertical = 7.dp
        )
    ) {
        Text(
            label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
