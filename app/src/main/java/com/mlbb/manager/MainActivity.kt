package com.mlbb.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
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

private val Navy = Color(0xFF081321)
private val Panel = Color(0xFF14243A)
private val Panel2 = Color(0xFF1B304B)
private val Blue = Color(0xFF29A9FF)
private val Gold = Color(0xFFFFC857)
private val Red = Color(0xFFFF6577)
private val Muted = Color(0xFFAAB8C9)
private val Heroes = mapOf(
    "EXP" to listOf("Yu Zhong", "Terizla", "Arlott", "Edith", "X.Borg", "Cici", "Khaleed"),
    "JUNGLE" to listOf("Nolan", "Joy", "Ling", "Hayabusa", "Fredrinn", "Suyou", "Fanny"),
    "MID" to listOf("Valentina", "Yve", "Lylia", "Novaria", "Luo Yi", "Vexana", "Zhuxin"),
    "GOLD" to listOf("Claude", "Beatrix", "Brody", "Bruno", "Harith", "Moskov", "Ixia"),
    "ROAM" to listOf("Tigreal", "Mathilda", "Minotaur", "Chip", "Khufra", "Lolita", "Hylos")
)

private data class Player(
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
private data class Club(val name: String, val players: List<Player>, val isUser: Boolean = false)
private data class Fixture(val home: Int, val away: Int)
private data class Standing(var played: Int = 0, var wins: Int = 0, var losses: Int = 0, var points: Int = 0)

private val ProClubs = listOf(
    Club("ONIC", listOf(Player("LUTPI","EXP",92),Player("KAIRI","JUNGLE",96),Player("SANZ","MID",95),Player("KELRA","GOLD",96),Player("KIBOY","ROAM",94))),
    Club("RRQ Hoshi", listOf(Player("JOSHUA","EXP",88),Player("DEMONKITE","JUNGLE",94),Player("HAJIRIN","MID",89),Player("ARTHUR","GOLD",90),Player("SAID","ROAM",89))),
    Club("Bigetron by Vitality", listOf(Player("SHOGUN","EXP",93),Player("NNAEL","JUNGLE",94),Player("MORENOOO","MID",94),Player("EMANN","GOLD",95),Player("FINN","ROAM",92))),
    Club("EVOS", listOf(Player("VELL","EXP",90),Player("ALBERTTT","JUNGLE",95),Player("RYZAA","MID",87),Player("ERLAN","GOLD",90),Player("MUEZZA","ROAM",89))),
    Club("NAVI", listOf(Player("KARSS","EXP",90),Player("ANDORYUUU","JUNGLE",91),Player("JIIZEE","MID",91),Player("ZEONN","GOLD",92),Player("APRHO","ROAM",90))),
    Club("Geek Fam", listOf(Player("MARCEL","EXP",88),Player("NAZARA","JUNGLE",89),Player("ABOYY","MID",91),Player("KENNZYYSKIE","GOLD",89),Player("FRENZYY","ROAM",87))),
    Club("Dewa United", listOf(Player("QINN","EXP",88),Player("HAZLE","JUNGLE",87),Player("OCTA","MID",89),Player("MAYBEEE","GOLD",88),Player("ITOSHI KESU","ROAM",87))),
    Club("Alter Ego", listOf(Player("NINO","EXP",92),Player("REYY","JUNGLE",88),Player("DALVIN","MID",89),Player("DINGARAI","GOLD",88),Player("ALEXANDER","ROAM",89))),
    Club("Team Liquid ID", listOf(Player("ARAN","EXP",91),Player("KEVIN","JUNGLE",91),Player("DRICHEL","MID",90),Player("KEVEN","GOLD",91),Player("LYONI","ROAM",89)))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 19, 33)
        window.navigationBarColor = android.graphics.Color.rgb(8, 19, 33)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Blue, background = Navy, surface = Panel)) { ManagerV7() } }
    }
}

@Composable
private fun ManagerV7() {
    var clubName by remember { mutableStateOf("YOUR TEAM") }
    val (customLogoKey, setCustomLogoKey) = rememberCustomTeamLogo()
    var roster by remember { mutableStateOf(listOf(Player("Ryu","EXP",85),Player("Kaizen","JUNGLE",88),Player("Nox","MID",86),Player("Arven","GOLD",87),Player("Zeon","ROAM",84))) }
    val clubs = remember(clubName, roster) { listOf(Club(clubName, roster, true)) + ProClubs }
    val schedule = remember { makeSchedule(10) }
    val standings = remember { mutableStateListOf<Standing>().apply { repeat(10) { add(Standing()) } } }
    var round by remember { mutableIntStateOf(0) }
    var page by remember { mutableStateOf("HOME") }
    var enemy by remember { mutableStateOf(emptyList<Player>()) }
    var tick by remember { mutableIntStateOf(0) }
    var speed by remember { mutableIntStateOf(1) }
    var running by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var userWon by remember { mutableStateOf(false) }
    var blueKills by remember { mutableIntStateOf(0) }
    var redKills by remember { mutableIntStateOf(0) }
    var goldBlue by remember { mutableIntStateOf(1500) }
    var goldRed by remember { mutableIntStateOf(1500) }
    var draftIndex by remember { mutableIntStateOf(-1) }
    var draftTurn by remember { mutableIntStateOf(0) }
    var draftSeconds by remember { mutableIntStateOf(30) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var editName by remember { mutableStateOf("") }
    var editOvr by remember { mutableFloatStateOf(85f) }
    var teamNameInput by remember { mutableStateOf(clubName) }
    var matchEvents by remember { mutableStateOf(listOf<String>()) }

    val currentFixture = schedule.getOrNull(round)?.firstOrNull { it.home == 0 || it.away == 0 }
    val enemyIndex = currentFixture?.let { if (it.home == 0) it.away else it.home } ?: 1
    val opponentName = clubs.getOrNull(enemyIndex)?.name ?: "-"

    fun prepareEnemy() {
        enemy = ProClubs[enemyIndex - 1].players.map { p -> p.copy(hero = Heroes[p.role]!!.random()) }
    }
    fun beginMatch() {
        if (roster.any { it.hero == "Belum dipilih" }) return
        prepareEnemy()
        roster = roster.map {
    it.copy(kills = 0, deaths = 0, assists = 0, gold = 0, damage = 0)
}

enemy = enemy.map {
    it.copy(kills = 0, deaths = 0, assists = 0, gold = 0, damage = 0)
}
        tick = 0; blueKills = 0; redKills = 0; goldBlue = 1500; goldRed = 1500
        matchEvents = listOf("Draft selesai. Pertandingan dimulai!")
        finished = false; paused = false; running = true; page = "MATCH"
    }
    fun completeRound() {
        val userPower = roster.sumOf { it.ovr } + Random.nextInt(-35, 36)
        val enemyPower = enemy.sumOf { it.ovr } + Random.nextInt(-35, 36)
        userWon = userPower >= enemyPower
        standings[0].played++; standings[enemyIndex].played++
        if (userWon) { standings[0].wins++; standings[0].points += 3; standings[enemyIndex].losses++ }
        else { standings[enemyIndex].wins++; standings[enemyIndex].points += 3; standings[0].losses++ }
        schedule[round].filterNot { it.home == 0 || it.away == 0 }.forEach { f ->
            val homePower = clubs[f.home].players.sumOf { it.ovr } + Random.nextInt(-45, 46)
            val awayPower = clubs[f.away].players.sumOf { it.ovr } + Random.nextInt(-45, 46)
            standings[f.home].played++; standings[f.away].played++
            if (homePower >= awayPower) { standings[f.home].wins++; standings[f.home].points += 3; standings[f.away].losses++ }
            else { standings[f.away].wins++; standings[f.away].points += 3; standings[f.home].losses++ }
        }
        running = false; finished = true
        matchEvents = matchEvents + if (userWon) "${clubName} memenangkan pertandingan!" else "$opponentName memenangkan pertandingan."
    }

    
LaunchedEffect(running, paused, speed) {
    while (running && !paused && tick < 180) {
        delay(1000L)

        val previousTick = tick
        tick = (tick + speed).coerceAtMost(180)

        if (tick / 10 > previousTick / 10) {
            goldBlue += Random.nextInt(250, 600)
            goldRed += Random.nextInt(250, 600)

            if (roster.isNotEmpty() && enemy.isNotEmpty()) {
                if (Random.nextBoolean()) {
                    blueKills++

                    val killerIndex = Random.nextInt(roster.size)
                    val victimIndex = Random.nextInt(enemy.size)

                    roster = roster.toMutableList().also {
                        val p = it[killerIndex]
                        it[killerIndex] = p.copy(
                            kills = p.kills + 1,
                            gold = p.gold + 180,
                            damage = p.damage + Random.nextInt(800, 2200)
                        )
                    }

                    enemy = enemy.toMutableList().also {
                        val p = it[victimIndex]
                        it[victimIndex] = p.copy(
                            deaths = p.deaths + 1,
                            damage = p.damage + Random.nextInt(300, 900)
                        )
                    }

                    if (roster.size > 1) {
                        val assistIndex = (killerIndex + 1) % roster.size
                        roster = roster.toMutableList().also {
                            val p = it[assistIndex]
                            it[assistIndex] = p.copy(assists = p.assists + 1)
                        }
                    }

                    matchEvents = matchEvents +
                        "${roster[killerIndex].name} mendapatkan kill!"
                } else {
                    redKills++

                    val killerIndex = Random.nextInt(enemy.size)
                    val victimIndex = Random.nextInt(roster.size)

                    enemy = enemy.toMutableList().also {
                        val p = it[killerIndex]
                        it[killerIndex] = p.copy(
                            kills = p.kills + 1,
                            gold = p.gold + 180,
                            damage = p.damage + Random.nextInt(800, 2200)
                        )
                    }

                    roster = roster.toMutableList().also {
                        val p = it[victimIndex]
                        it[victimIndex] = p.copy(
                            deaths = p.deaths + 1,
                            damage = p.damage + Random.nextInt(300, 900)
                        )
                    }

                    if (enemy.size > 1) {
                        val assistIndex = (killerIndex + 1) % enemy.size
                        enemy = enemy.toMutableList().also {
                            val p = it[assistIndex]
                            it[assistIndex] = p.copy(assists = p.assists + 1)
                        }
                    }

                    matchEvents = matchEvents +
                        "${enemy[killerIndex].name} dari $opponentName mendapatkan kill!"
                }
            }
        }

        if (tick >= 180) {
            completeRound()
        }
    }
}


    LaunchedEffect(page, draftTurn, roster) {
        if (page == "DRAFT") {
            val nextUnpicked = roster.indexOfFirst { it.hero == "Belum dipilih" }
            if (nextUnpicked >= 0) {
                draftTurn = nextUnpicked
                draftSeconds = 30
                while (page == "DRAFT" && draftTurn in roster.indices && roster[draftTurn].hero == "Belum dipilih") {
                    delay(1000L)
                    if (draftSeconds > 1) {
                        draftSeconds--
                    } else {
                        val player = roster[draftTurn]
                        val alreadyUsed = roster.filterIndexed { index, item -> index != draftTurn }.map { it.hero }.filter { it != "Belum dipilih" }
                        val available = Heroes[player.role].orEmpty().filterNot { it in alreadyUsed }
                        val autoHero = available.randomOrNull() ?: Heroes[player.role].orEmpty().random()
                        roster = roster.toMutableList().also { it[draftTurn] = player.copy(hero = autoHero) }
                        draftIndex = -1
                        matchEvents = matchEvents + "Waktu habis — ${player.name} otomatis memilih $autoHero."
                        draftTurn = roster.indexOfFirst { it.hero == "Belum dipilih" }.let { if (it < 0) roster.size else it }
                        draftSeconds = 30
                    }
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Navy).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("MLBB ESPORTS MANAGER", color = Blue, fontSize = 17.sp, fontWeight = FontWeight.Black)
                Text("V7 • OFFLINE LEAGUE", color = Muted, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("SEASON 01", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("ROUND ${round + 1}/9", color = Muted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("HOME","TEAM","LEAGUE","DRAFT","MATCH").forEach { tab ->
                Button(onClick = { page = tab }, colors = ButtonDefaults.buttonColors(containerColor = if (page == tab) Blue else Panel2), contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)) { Text(tab, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(12.dp))
        when (page) {
            "HOME" -> ScrollPage {
                Text("WELCOME, MANAGER", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                CustomTeamLogo(
    logoKey = customLogoKey,
    modifier = Modifier.size(100.dp)
)
                Text("Bangun tim, jalani satu musim penuh, dan bawa klubmu menjadi juara.", color = Muted, fontSize = 12.sp)
                PanelCard {
                    Text("YOUR CLUB", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(clubName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("${roster.size} pemain • ${roster.sumOf { it.ovr } / 5} rata-rata OVR", color = Muted, fontSize = 12.sp)
                }
                PanelCard {
                    Text("MUSIM MPL", color = Gold, fontWeight = FontWeight.Bold)
                    Text("10 tim • 9 ronde • 45 pertandingan", color = Color.White)
                    Text("Semua tim saling bertemu satu kali. Lawan timmu ditentukan otomatis.", color = Muted, fontSize = 12.sp)
                    Text("Pertandingan tim lain disimulasikan otomatis setelah match kamu selesai.", color = Muted, fontSize = 12.sp)
                }
                PrimaryAction("KELOLA TIM", Blue) { page = "TEAM" }
                PrimaryAction("LIHAT JADWAL & KLASEMEN", Panel2) { page = "LEAGUE" }
                PrimaryAction("MASUK DRAFT", Gold) { page = "DRAFT" }
            }
            "TEAM" -> ScrollPage {
                Text("MANAJEMEN TIM", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                PanelCard {
    Text("LOGO KLUB", color = Gold, fontWeight = FontWeight.Bold)

    CustomTeamLogo(
        logoKey = customLogoKey,
        modifier = Modifier.size(112.dp)
    )

    CustomTeamLogoPicker(
        selectedKey = customLogoKey,
        onSelect = setCustomLogoKey
    )
                }
                PanelCard {
                    Text("NAMA KLUB", color = Gold, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = teamNameInput, onValueChange = { teamNameInput = it }, singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("Nama tim") })
                    PrimaryAction("SIMPAN NAMA", Blue) { clubName = teamNameInput.trim().ifBlank { "YOUR TEAM" } }
                }
                Text("ROSTER UTAMA", color = Gold, fontWeight = FontWeight.Bold)
                roster.forEachIndexed { i, p ->
                    PanelCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.role, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(p.name, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("OVR ${p.ovr}", color = Muted, fontSize = 11.sp)
                            }
                            TextButton(onClick = { editingIndex = i; editName = p.name; editOvr = p.ovr.toFloat() }) { Text("EDIT", color = Blue) }
                        }
                    }
                }
            }
            "LEAGUE" -> ScrollPage {
                Text("MPL LEAGUE", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                PanelCard {
                    Text("KLASEMEN", color = Gold, fontWeight = FontWeight.Bold)
                    val sorted = clubs.indices.sortedWith(compareByDescending<Int> { standings[it].points }.thenByDescending { standings[it].wins })
                    sorted.forEachIndexed { rank, idx ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${rank + 1}.", color = Gold, modifier = Modifier.width(26.dp), fontWeight = FontWeight.Bold)
                            Text(clubs[idx].name, color = if (idx == 0) Blue else Color.White, modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${standings[idx].played}  ${standings[idx].wins}  ${standings[idx].losses}  ${standings[idx].points}", color = Muted, fontSize = 10.sp)
                        }
                        Divider(color = Color(0xFF2B405A))
                    }
                    Text("M  W  L  PTS", color = Muted, fontSize = 9.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
                Text("JADWAL PERTANDINGAN", color = Gold, fontWeight = FontWeight.Bold)
                schedule.forEachIndexed { r, fixtures ->
                    PanelCard {
                        Text("ROUND ${r + 1}${if (r == round) " • BERJALAN" else if (r < round) " • SELESAI" else ""}", color = if (r == round) Gold else Muted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        fixtures.forEach { f ->
                            val isUserMatch = f.home == 0 || f.away == 0
                            Text("${clubs[f.home].name}  vs  ${clubs[f.away].name}${if (isUserMatch) "  ★" else ""}", color = if (isUserMatch) Blue else Color.White, fontSize = 11.sp, modifier = Modifier.padding(vertical = 3.dp))
                        }
                    }
                }
            }
            "DRAFT" -> ScrollPage {
                Text("HERO DRAFT", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                PanelCard {
                    Text("GILIRAN DRAFT", color = Gold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    if (draftTurn in roster.indices && roster[draftTurn].hero == "Belum dipilih") {
                        Text("${roster[draftTurn].role} • ${roster[draftTurn].name}", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("$draftSeconds detik", color = if (draftSeconds <= 10) Red else Gold, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Jika waktu habis, sistem memilihkan hero otomatis.", color = Muted, fontSize = 10.sp)
                    } else {
                        Text("Semua hero sudah dipilih. Draft siap dimulai.", color = Gold, fontSize = 12.sp)
                    }
                }
                PanelCard {
                    Text("MATCH BERIKUTNYA", color = Gold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Text("$clubName  vs  $opponentName", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Lawan dan jadwal ditentukan otomatis oleh sistem liga.", color = Muted, fontSize = 11.sp)
                }
                roster.forEachIndexed { i, p ->
                    PanelCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${p.role} • ${p.name}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("${p.hero}  |  OVR ${p.ovr}", color = if (p.hero == "Belum dipilih") Red else Gold, fontSize = 11.sp)
                            }
                            TextButton(onClick = { if (i == draftTurn && p.hero == "Belum dipilih") draftIndex = i }) {
                                Text(if (p.hero != "Belum dipilih") "TERPILIH" else if (i == draftTurn) "PILIH HERO" else "MENUNGGU")
                            }
                        }
                    }
                }
                PanelCard {
                    Text("ENEMY AUTO PICK", color = Red, fontWeight = FontWeight.Bold)
                    Text("${if (enemy.isEmpty()) "Hero lawan dipilih otomatis saat match dimulai." else enemy.joinToString(" • ") { "${it.role}: ${it.hero}" }}", color = Muted, fontSize = 11.sp)
                }
                PrimaryAction("MULAI PERTANDINGAN", Gold) { beginMatch() }
                if (roster.any { it.hero == "Belum dipilih" }) Text("Pilih satu hero untuk setiap role sebelum mulai.", color = Red, fontSize = 11.sp)
            }
            "MATCH" -> ScrollPage {
                Text("MATCH CENTER", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                PanelCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(clubName, color = Blue, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text("$blueKills K", color = Color.White, fontSize = 22.sp) }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Text("%02d:%02d".format(tick / 60, tick % 60), color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Black); Text("GAME TIME", color = Muted, fontSize = 9.sp) }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) { Text(opponentName, color = Red, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text("$redKills K", color = Color.White, fontSize = 22.sp) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("GOLD  $goldBlue  —  $goldRed", color = Gold, fontWeight = FontWeight.Bold)
                    Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp)
) {
    listOf(1, 2, 4).forEach { multiplier ->
        Button(
            onClick = { speed = multiplier },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (speed == multiplier) Blue else Panel2
            )
        ) {
            Text("${multiplier}X", color = Color.White)
        }
    }
                    }
                    Spacer(Modifier.height(10.dp))
                    Canvas(Modifier.fillMaxWidth().height(100.dp).background(Color(0xFF0D1B2B), RoundedCornerShape(8.dp))) {
                        drawLine(Color(0xFF38516B), androidx.compose.ui.geometry.Offset(size.width / 2, 0f), androidx.compose.ui.geometry.Offset(size.width / 2, size.height), 2f)
                        for (i in 0..4) {
                            drawCircle(Blue, 8f, androidx.compose.ui.geometry.Offset(size.width * (0.12f + i * 0.08f), size.height * (0.2f + (i % 3) * 0.28f)))
                            drawCircle(Red, 8f, androidx.compose.ui.geometry.Offset(size.width * (0.88f - i * 0.08f), size.height * (0.2f + ((i + 1) % 3) * 0.28f)))
                        }
                    }
                }
                                // STATISTIK INDIVIDU PEMAIN
                PanelCard {
                    Text(
                        "STATISTIK PEMAIN",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )

                    val allPlayers = roster + enemy

val mvp = allPlayers.maxByOrNull {
    it.kills * 3 + it.assists + it.damage / 1000
}

                    Text("YOUR TEAM", color = Blue, fontWeight = FontWeight.Bold)

                    roster.forEach { player ->
                        Column {
                            Text(
                                "${player.name} • ${player.hero}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                "K/D/A ${player.kills}/${player.deaths}/${player.assists}  |  Gold ${player.gold}  |  DMG ${player.damage}",
                                color = Muted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Divider(color = Color(0xFF2B405A))

                    Text("ENEMY TEAM", color = Red, fontWeight = FontWeight.Bold)

                    enemy.forEach { player ->
                        Column {
                            Text(
                                "${player.name} • ${player.hero}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                "K/D/A ${player.kills}/${player.deaths}/${player.assists}  |  Gold ${player.gold}  |  DMG ${player.damage}",
                                color = Muted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Divider(color = Color(0xFF2B405A))

                    Text(
                        "MVP: ${mvp?.name ?: "-"}",
                        color = Gold,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
                PanelCard {
                    Text("KONTROL", color = Gold, fontWeight = FontWeight.Bold)
                    if (running) PrimaryAction(if (paused) "LANJUTKAN" else "JEDA", Blue) { paused = !paused }
                    if (!running && !finished) PrimaryAction("MULAI DRAFT / MATCH", Gold) { page = "DRAFT" }
                    if (finished) {
                        Text(if (userWon) "${clubName.uppercase()} MENANG!" else "${opponentName.uppercase()} MENANG", color = if (userWon) Gold else Red, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("Hasil ronde ${round + 1} sudah masuk klasemen.", color = Muted, fontSize = 11.sp)
                        PrimaryAction(if (round < 8) "LANJUT KE ROUND BERIKUTNYA" else "LIHAT HASIL MUSIM", Blue) { if (round < 8) round++; finished = false; roster = roster.map { it.copy(hero = "Belum dipilih") }; enemy = emptyList(); page = if (round < 9) "DRAFT" else "LEAGUE" }
                    }
                    Text("Kecepatan pertandingan: ${speed}X", color = Muted, fontSize = 10.sp)
                }
                PanelCard {
                    Text("TIMELINE", color = Gold, fontWeight = FontWeight.Bold)
                    matchEvents.takeLast(8).reversed().forEach { Text(it, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(vertical = 3.dp)) }
                }
            }
        }
    }

    if (draftIndex in roster.indices) {
        val p = roster[draftIndex]
        AlertDialog(onDismissRequest = { draftIndex = -1 }, title = { Text("Pilih hero ${p.role}") }, text = {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                val usedHeroes = roster.filterIndexed { index, item -> index != draftIndex }.map { it.hero }.filter { it != "Belum dipilih" }
                Heroes[p.role].orEmpty().filterNot { it in usedHeroes }.forEach { hero ->
                    TextButton(onClick = {
                        roster = roster.toMutableList().also { it[draftIndex] = p.copy(hero = hero) }
                        draftIndex = -1
                        draftTurn = roster.indexOfFirst { it.hero == "Belum dipilih" }.let { if (it < 0) roster.size else it }
                        draftSeconds = 30
                    }, modifier = Modifier.fillMaxWidth()) { Text(hero) }
                }
            }
        }, confirmButton = { TextButton(onClick = { draftIndex = -1 }) { Text("TUTUP") } })
    }
    if (editingIndex in roster.indices) {
        AlertDialog(onDismissRequest = { editingIndex = -1 }, title = { Text("Edit pemain ${roster[editingIndex].role}") }, text = {
            Column {
                OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Nama pemain") }, singleLine = true)
                Spacer(Modifier.height(12.dp)); Text("OVR: ${editOvr.toInt()}", color = Gold)
                Slider(value = editOvr, onValueChange = { editOvr = it }, valueRange = 50f..99f, steps = 48)
            }
        }, confirmButton = { TextButton(onClick = { roster = roster.toMutableList().also { it[editingIndex] = it[editingIndex].copy(name = editName.trim().ifBlank { it[editingIndex].name }, ovr = editOvr.toInt()) }; editingIndex = -1 }) { Text("SIMPAN") } }, dismissButton = { TextButton(onClick = { editingIndex = -1 }) { Text("BATAL") } })
    }
}

private fun makeSchedule(size: Int): List<List<Fixture>> {
    val teams = (0 until size).toMutableList()
    val rounds = mutableListOf<List<Fixture>>()
    repeat(size - 1) {
        val games = mutableListOf<Fixture>()
        for (i in 0 until size / 2) games.add(Fixture(teams[i], teams[size - 1 - i]))
        rounds.add(games)
        val last = teams.removeAt(teams.lastIndex)
        teams.add(1, last)
    }
    return rounds
}

@Composable
private fun ScrollPage(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).border(1.dp, Color(0xFF223B58), RoundedCornerShape(14.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
}

@Composable
private fun PrimaryAction(label: String, color: Color, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = color), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(vertical = 12.dp)) { Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
}
