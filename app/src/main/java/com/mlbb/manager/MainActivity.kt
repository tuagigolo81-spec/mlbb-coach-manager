
package com.mlbb.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val Navy = Color(0xFF071321)
private val Panel = Color(0xFF10243A)
private val Blue = Color(0xFF168BFF)
private val Gold = Color(0xFFFFC857)
private val Red = Color(0xFFE65353)
private val Green = Color(0xFF35C982)
private val Muted = Color(0xFF9BAFC4)
private val White = Color(0xFFF3F7FC)

private data class Player(
    val name: String,
    val role: String,
    val hero: String = "Belum dipilih",
    val kills: Int = 0,
    val deaths: Int = 0,
    val assists: Int = 0,
    val price: Int = 1000000
)

private data class Club(
    val name: String,
    val short: String
)

private data class Fixture(
    val home: Int,
    val away: Int
)

private val ProClubs = listOf(
    Club("Alter Ego", "AE"),
    Club("Bigetron", "BTR"),
    Club("Dewa United", "DEWA"),
    Club("EVOS", "EVOS"),
    Club("Geek Fam", "GEEK"),
    Club("Liquid ID", "TLID"),
    Club("ONIC", "ONIC"),
    Club("RRQ", "RRQ"),
    Club("Rebellion", "RBL")
)

private val MarketPlayers = listOf(
    Player("Skylar", "Gold Lane", price = 2500000),
    Player("Kairi", "Jungler", price = 3000000),
    Player("Sanz", "Mid Lane", price = 2700000),
    Player("Kiboy", "Roamer", price = 2200000),
    Player("Alberttt", "Jungler", price = 2400000),
    Player("CW", "Gold Lane", price = 2300000),
    Player("Pai", "EXP Lane", price = 2100000),
    Player("Yums", "Roamer", price = 1600000),
    Player("Nnael", "Jungler", price = 1800000),
    Player("Luke", "EXP Lane", price = 1900000),
    Player("Aeronn", "Gold Lane", price = 1700000),
    Player("Vyn", "Roamer", price = 2000000),
    Player("Clayyy", "Mid Lane", price = 1800000),
    Player("R7", "EXP Lane", price = 2100000),
    Player("Branz", "Gold Lane", price = 1900000)
)

private val Heroes = listOf(
    "Ling", "Fanny", "Hayabusa", "Lancelot",
    "Fredrinn", "Joy", "Nolan", "Benedetta",
    "Valentina", "Lylia", "Yve", "Lunox",
    "Beatrix", "Claude", "Brody", "Bruno",
    "Yu Zhong", "Terizla", "Arlott", "Edith",
    "Mathilda", "Chou", "Minotaur", "Tigreal"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Navy,
                    surface = Panel,
                    primary = Blue
                )
            ) {
                ManagerV8()
            }
        }
    }
}

@Composable
private fun ManagerV8() {
    var clubName by remember { mutableStateOf("My Esports") }
    val (logoKey, setLogoKey) = rememberCustomTeamLogo()
    var showLogoPicker by remember { mutableStateOf(false) }

    var roster by remember {
        mutableStateOf(
            listOf(
                Player("Player 1", "EXP Lane"),
                Player("Player 2", "Jungler"),
                Player("Player 3", "Mid Lane"),
                Player("Player 4", "Gold Lane"),
                Player("Player 5", "Roamer")
            )
        )
    }

    var bench by remember { mutableStateOf(emptyList<Player>()) }
    var budget by remember { mutableIntStateOf(12000000) }

    var page by remember { mutableStateOf("HOME") }
    var selectedMarket by remember { mutableIntStateOf(-1) }
    var editingPlayer by remember { mutableIntStateOf(-1) }
    var editingName by remember { mutableStateOf("") }

    val clubs = remember(clubName) {
        ProClubs + Club(clubName, "YOU")
    }

    val schedule = remember {
        makeSchedule(10)
    }

    var round by remember { mutableIntStateOf(0) }
    var playedRounds by remember { mutableStateOf(setOf<Int>()) }

    var draftIndex by remember { mutableIntStateOf(0) }
    var draftTimer by remember { mutableIntStateOf(30) }
    var draftStarted by remember { mutableStateOf(false) }

    var matchStarted by remember { mutableStateOf(false) }
    var matchFinished by remember { mutableStateOf(false) }
    var matchTime by remember { mutableIntStateOf(0) }
    var matchSpeed by remember { mutableIntStateOf(1) }
    var blueKills by remember { mutableIntStateOf(0) }
    var redKills by remember { mutableIntStateOf(0) }
    var matchLog by remember { mutableStateOf(listOf("Pertandingan siap dimulai.")) }
    var matchStats by remember { mutableStateOf(emptyList<Player>()) }

    var opponent by remember { mutableStateOf("ONIC") }

    val currentUserIndex = 9

    fun startNewMatch() {
        matchStarted = true
        matchFinished = false
        matchTime = 0
        blueKills = 0
        redKills = 0
        matchLog = listOf("Pertandingan dimulai!")
        matchStats = roster.map {
            it.copy(kills = 0, deaths = 0, assists = 0)
        }
        page = "MATCH"
    }
    
LaunchedEffect(matchStarted, matchFinished, matchSpeed) {
    val opponentPlayers = listOf(
        Player("Kairi", "Jungler"),
        Player("Sanz", "Mid Lane"),
        Player("Kiboy", "Roamer"),
        Player("Skylar", "Gold Lane"),
        Player("Lutpi", "EXP Lane")
    )

    while (matchStarted && !matchFinished) {
        delay(1000L / matchSpeed)
        matchTime++

        if (matchTime % 8 == 0 && matchStats.isNotEmpty()) {
            val blue = Random.nextBoolean()

            if (blue) {
                blueKills++

                val killerIndex = Random.nextInt(matchStats.size)
                val killer = matchStats[killerIndex]

                val victim = opponentPlayers.random()

                val assistIndex = if (matchStats.size > 1) {
                    (matchStats.indices)
                        .filter { it != killerIndex }
                        .random()
                } else {
                    -1
                }

                val updatedStats = matchStats.toMutableList()

                updatedStats[killerIndex] = killer.copy(
                    kills = killer.kills + 1
                )

                if (assistIndex >= 0) {
                    val assister = updatedStats[assistIndex]
                    updatedStats[assistIndex] = assister.copy(
                        assists = assister.assists + 1
                    )
                }

                matchStats = updatedStats

                val event = if (assistIndex >= 0) {
                    "${killer.name} (${killer.role}) mendapatkan kill atas ${victim.name} ($opponent)! Assist: ${updatedStats[assistIndex].name}."
                } else {
                    "${killer.name} (${killer.role}) mendapatkan kill atas ${victim.name} ($opponent)!"
                }

                matchLog = (listOf(event) + matchLog).take(12)

            } else {
                redKills++

                val killer = opponentPlayers.random()
                val victimIndex = Random.nextInt(matchStats.size)
                val victim = matchStats[victimIndex]

                val updatedStats = matchStats.toMutableList()

                updatedStats[victimIndex] = victim.copy(
                    deaths = victim.deaths + 1
                )

                matchStats = updatedStats

                val event =
                    "${killer.name} (${killer.role} $opponent) berhasil mengeliminasi ${victim.name} (${victim.role})!"

                matchLog = (listOf(event) + matchLog).take(12)
            }
        }

        if (matchTime >= 120) {
            matchFinished = true
            matchStarted = false
            matchLog = (listOf("Pertandingan selesai!") + matchLog).take(12)
        }
    }
}


    LaunchedEffect(page, draftStarted, draftIndex) {
        if (page == "DRAFT" && draftStarted) {
            while (draftTimer > 0 && draftIndex < 10) {
                delay(1000)
                draftTimer--
            }

            if (draftTimer == 0 && draftIndex < 10) {
                draftIndex++
                draftTimer = 30
            }

            if (draftIndex >= 10) {
                draftStarted = false
            }
        }
    }

    if (showLogoPicker) {
        CustomTeamLogoPicker(
            selectedKey = logoKey,
            onSelect = {
                setLogoKey(it)
                showLogoPicker = false
            }
        )
    }

    if (editingPlayer >= 0) {
        AlertDialog(
            onDismissRequest = { editingPlayer = -1 },
            title = { Text("Edit Pemain") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editingName,
                        onValueChange = { editingName = it },
                        label = { Text("Nama pemain") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editingName.isNotBlank()) {
                            roster = roster.toMutableList().also {
                                it[editingPlayer] = it[editingPlayer].copy(
                                    name = editingName
                                )
                            }
                        }
                        editingPlayer = -1
                    }
                ) {
                    Text("SIMPAN")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPlayer = -1 }) {
                    Text("BATAL")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B1B2D))
                .padding(14.dp)
        ) {
            Text(
                "MLBB ESPORTS MANAGER V8",
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "Build your dynasty",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(5.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("HOME", "TEAM", "MARKET", "LEAGUE", "DRAFT", "MATCH")
                .forEach { tab ->
                    Text(
                        tab,
                        color = if (page == tab) Gold else Muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { page = tab }
                            .padding(7.dp)
                    )
                }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (page) {
                "HOME" -> {
                    PanelCard {
                        Text("CLUB OVERVIEW", color = Gold, fontWeight = FontWeight.Bold)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CustomTeamLogo(
                                logoKey = logoKey,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(clubName, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Professional Esports Club", color = Muted, fontSize = 11.sp)
                            }
                        }

                        Text("Budget: ${formatMoney(budget)}", color = Green, fontWeight = FontWeight.Bold)
                        Text("Starting players: ${roster.size}/5", color = White)
                        Text("Substitutes: ${bench.size}/2", color = White)
                    }

                    PanelCard {
                        Text("QUICK ACCESS", color = Gold, fontWeight = FontWeight.Bold)
                        PrimaryAction("MANAGE TEAM", Blue) { page = "TEAM" }
                        PrimaryAction("TRANSFER MARKET", Green) { page = "MARKET" }
                        PrimaryAction("START DRAFT", Gold) {
                            draftIndex = 0
                            draftTimer = 30
                            draftStarted = true
                            roster = roster.map { it.copy(hero = "Belum dipilih") }
                            page = "DRAFT"
                        }
                        PrimaryAction("VIEW LEAGUE", Panel) { page = "LEAGUE" }
                    }

                    PanelCard {
                        Text("NEXT MATCH", color = Gold, fontWeight = FontWeight.Bold)
                        Text("$clubName vs $opponent", color = White, fontSize = 18.sp)
                        PrimaryAction("OPEN MATCH", Blue) {
                            if (matchStarted || matchFinished) {
                                page = "MATCH"
                            } else {
                                startNewMatch()
                            }
                        }
                    }
                }

                "TEAM" -> {
                    PanelCard {
                        Text("CLUB SETTINGS", color = Gold, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = clubName,
                            onValueChange = { clubName = it },
                            label = { Text("Nama tim") },
                            singleLine = true
                        )
                        PrimaryAction("GANTI LOGO TIM", Blue) {
                            showLogoPicker = true
                        }
                        CustomTeamLogo(
                            logoKey = logoKey,
                            modifier = Modifier.size(76.dp)
                        )
                    }

                    PanelCard {
                        Text("STARTING FIVE", color = Gold, fontWeight = FontWeight.Bold)

                        roster.forEachIndexed { index, player ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Navy, RoundedCornerShape(8.dp))
                                    .padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("${index + 1}. ${player.name}", color = White, fontWeight = FontWeight.Bold)
                                    Text(player.role, color = Muted, fontSize = 10.sp)
                                    Text("Hero: ${player.hero}", color = Blue, fontSize = 10.sp)
                                }
                                TextButton(onClick = {
                                    editingPlayer = index
                                    editingName = player.name
                                }) {
                                    Text("EDIT")
                                }
                                if (bench.isNotEmpty()) {
                                    TextButton(onClick = {
                                        val replacement = bench.firstOrNull {
                                            it.role == player.role
                                        }
                                        if (replacement != null) {
                                            bench = bench - replacement
                                            bench = bench + player
                                            roster = roster.toMutableList().also {
                                                it[index] = replacement
                                            }
                                        }
                                    }) {
                                        Text("SUB")
                                    }
                                }
                            }
                        }
                    }

                    PanelCard {
                        Text("SUBSTITUTES (${bench.size}/2)", color = Gold, fontWeight = FontWeight.Bold)

                        if (bench.isEmpty()) {
                            Text("Belum ada pemain cadangan.", color = Muted)
                        }

                        bench.forEach { player ->
                            Text(
                                "${player.name} • ${player.role} • ${formatMoney(player.price)}",
                                color = White
                            )
                        }
                    }
                }

                "MARKET" -> {
                    PanelCard {
                        Text("TRANSFER MARKET", color = Gold, fontWeight = FontWeight.Bold)
                        Text("Club budget: ${formatMoney(budget)}", color = Green, fontWeight = FontWeight.Bold)
                        Text("Maksimal 2 pemain cadangan.", color = Muted, fontSize = 11.sp)
                    }

                    MarketPlayers.forEach { player ->
                        val owned = roster.any { it.name == player.name } ||
                                bench.any { it.name == player.name }

                        PanelCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(player.name, color = White, fontWeight = FontWeight.Bold)
                                    Text(player.role, color = Muted, fontSize = 11.sp)
                                    Text(formatMoney(player.price), color = Gold)
                                }

                                Button(
                                    enabled = !owned &&
                                            bench.size < 2 &&
                                            budget >= player.price,
                                    onClick = {
                                        bench = bench + player
                                        budget -= player.price
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Green
                                    )
                                ) {
                                    Text(if (owned) "OWNED" else "BUY")
                                }
                            }
                        }
                    }

                    PanelCard {
                        Text("SELL SUBSTITUTE", color = Gold, fontWeight = FontWeight.Bold)
                        if (bench.isEmpty()) {
                            Text("Tidak ada pemain cadangan untuk dijual.", color = Muted)
                        }
                        bench.forEach { player ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(player.name, color = White)
                                    Text("Harga jual: ${formatMoney(player.price * 70 / 100)}", color = Green, fontSize = 10.sp)
                                }
                                TextButton(onClick = {
                                    budget += player.price * 70 / 100
                                    bench = bench - player
                                }) {
                                    Text("SELL", color = Red)
                                }
                            }
                        }
                    }
                }

                "LEAGUE" -> {
                    PanelCard {
                        Text("MPL LEAGUE", color = Gold, fontWeight = FontWeight.Bold)
                        Text("Season 1 • 10 Teams", color = Muted)
                        Text("Round ${round + 1} / 9", color = White)
                    }

                    PanelCard {
                        Text("STANDINGS", color = Gold, fontWeight = FontWeight.Bold)

                        clubs.forEachIndexed { index, club ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${index + 1}.", color = Gold, modifier = Modifier.width(25.dp))
                                Text(club.name, color = White, modifier = Modifier.weight(1f))
                                Text(
                                    if (index == currentUserIndex) "YOU" else "MPL",
                                    color = Muted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    PanelCard {
                        Text("SCHEDULE", color = Gold, fontWeight = FontWeight.Bold)

                        schedule.forEachIndexed { index, fixtures ->
                            Text("ROUND ${index + 1}", color = Gold, fontWeight = FontWeight.Bold)

                            fixtures.forEach { fixture ->
                                val home = clubs[fixture.home].name
                                val away = clubs[fixture.away].name

                                Text("$home vs $away", color = White, fontSize = 11.sp)

                                if (
                                    fixture.home == currentUserIndex ||
                                    fixture.away == currentUserIndex
                                ) {
                                    if (index !in playedRounds) {
                                        PrimaryAction("PLAY THIS MATCH", Blue) {
                                            opponent = if (fixture.home == currentUserIndex) {
                                                clubs[fixture.away].name
                                            } else {
                                                clubs[fixture.home].name
                                            }

                                            round = index
                                            draftIndex = 0
                                            draftTimer = 30
                                            draftStarted = true
                                            roster = roster.map {
                                                it.copy(hero = "Belum dipilih")
                                            }
                                            page = "DRAFT"
                                        }
                                    } else {
                                        Text("COMPLETED", color = Green, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "DRAFT" -> {
                    PanelCard {
                        Text("HERO DRAFT", color = Gold, fontWeight = FontWeight.Bold)
                        Text("$clubName vs $opponent", color = White)
                        Text("Pick ${draftIndex + 1} / 10", color = Blue, fontSize = 18.sp)
                        Text("Timer: $draftTimer seconds", color = Gold)

                        LinearProgressIndicator(
                            progress = { draftTimer / 30f },
                            modifier = Modifier.fillMaxWidth(),
                            color = Blue
                        )
                    }

                    if (draftIndex < 5) {
                        val playerIndex = draftIndex

                        PanelCard {
                            Text(
                                "PICK: ${roster[playerIndex].name}",
                                color = Green,
                                fontWeight = FontWeight.Bold
                            )
                            Text(roster[playerIndex].role, color = Muted)

                            Heroes.chunked(3).forEach { heroRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    heroRow.forEach { hero ->
                                        Text(
                                            hero,
                                            color = White,
                                            textAlign = TextAlign.Center,
                                            fontSize = 10.sp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(Panel, RoundedCornerShape(6.dp))
                                                .clickable {
                                                    roster = roster.toMutableList().also {
                                                        it[playerIndex] = it[playerIndex].copy(hero = hero)
                                                    }
                                                    draftIndex++
                                                    draftTimer = 30
                                                }
                                                .padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else if (draftIndex < 10) {
                        PanelCard {
                            Text("OPPONENT PICK", color = Red, fontWeight = FontWeight.Bold)
                            Text(
                                "Tim $opponent sedang memilih hero...",
                                color = White
                            )
                            Text(
                                "Pick lawan akan berjalan otomatis.",
                                color = Muted,
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        PanelCard {
                            Text("DRAFT COMPLETE", color = Green, fontWeight = FontWeight.Bold)

                            roster.forEach {
                                Text(
                                    "${it.role}: ${it.hero}",
                                    color = White
                                )
                            }

                            PrimaryAction("START MATCH", Green) {
                                draftStarted = false
                                startNewMatch()
                            }
                        }
                    }

                    if (draftIndex < 10) {
                        PrimaryAction("SKIP PICK", Red) {
                            draftIndex++
                            draftTimer = 30
                            if (draftIndex >= 10) {
                                draftStarted = false
                            }
                        }
                    }
                }

                "MATCH" -> {
                    PanelCard {
                        Text("LIVE MATCH", color = Gold, fontWeight = FontWeight.Bold)
                        Text("$clubName vs $opponent", color = White, fontSize = 17.sp)

                        Text(
                            "$blueKills  -  $redKills",
                            color = Gold,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            "Game time: ${matchTime / 60}:${(matchTime % 60).toString().padStart(2, '0')}",
                            color = Muted,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    PanelCard {
                        Text("MATCH CONTROL", color = Gold, fontWeight = FontWeight.Bold)

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1, 2, 4).forEach { speed ->
                                Button(
                                    onClick = { matchSpeed = speed },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (matchSpeed == speed) Blue else Panel
                                    )
                                ) {
                                    Text("${speed}X")
                                }
                            }
                        }

                        if (!matchStarted && !matchFinished) {
                            PrimaryAction("START MATCH", Green) {
                                startNewMatch()
                            }
                        }

                        if (matchStarted) {
                            PrimaryAction("PAUSE MATCH", Red) {
                                matchStarted = false
                            }
                        }

                        if (!matchStarted && matchTime > 0 && !matchFinished) {
                            PrimaryAction("RESUME MATCH", Green) {
                                matchStarted = true
                            }
                        }

                        if (matchFinished) {
                            PrimaryAction("PLAY AGAIN", Blue) {
                                startNewMatch()
                            }
                        }
                    }

                    PanelCard {
                        Text("PLAYER STATISTICS", color = Gold, fontWeight = FontWeight.Bold)

                        matchStats.forEach { player ->
                            Text(
                                "${player.name}  K ${player.kills} / D ${player.deaths} / A ${player.assists}",
                                color = White,
                                fontSize = 11.sp
                            )
                        }
                    }

                    PanelCard {
                        Text("MATCH TIMELINE", color = Gold, fontWeight = FontWeight.Bold)

                        matchLog.forEach {
                            Text("• $it", color = White, fontSize = 11.sp)
                        }
                    }

                    if (matchFinished) {
                        PanelCard {
                            Text("MATCH RESULT", color = Gold, fontWeight = FontWeight.Bold)

                            Text(
                                if (blueKills > redKills) "VICTORY!"
                                else if (blueKills < redKills) "DEFEAT!"
                                else "DRAW!",
                                color = if (blueKills > redKills) Green else Red,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Black
                            )

                            PrimaryAction("BACK TO LEAGUE", Blue) {
                                playedRounds = playedRounds + round
                                if (round < 8) round++
                                page = "LEAGUE"
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF223B58), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun PrimaryAction(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            label,
            color = White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

private fun formatMoney(amount: Int): String {
    return "Rp " + "%,d".format(amount).replace(',', '.')
}

private fun makeSchedule(size: Int): List<List<Fixture>> {
    val teams = (0 until size).toMutableList()
    val rounds = mutableListOf<List<Fixture>>()

    repeat(size - 1) {
        val games = mutableListOf<Fixture>()

        for (i in 0 until size / 2) {
            games.add(
                Fixture(
                    teams[i],
                    teams[size - 1 - i]
                )
            )
        }

        rounds.add(games)

        val last = teams.removeAt(teams.lastIndex)
        teams.add(1, last)
    }

    return rounds
}






                                
