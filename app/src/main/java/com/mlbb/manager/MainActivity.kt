
package com.mlbb.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ManagerGame()
        }
    }
}

@Composable
fun ManagerGame() {
    var teamName by remember { mutableStateOf("My Esports Team") }
    var coachName by remember { mutableStateOf("Head Coach") }
    var money by remember { mutableIntStateOf(5000000) }
    var wins by remember { mutableIntStateOf(0) }
    var losses by remember { mutableIntStateOf(0) }
    var message by remember {
        mutableStateOf("Selamat datang, Coach!")
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF101522)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "MLBB ESPORTS MANAGER",
                        color = Color(0xFFFFC857),
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "MANAGER CAREER",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF202B40)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                teamName,
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                coachName,
                                color = Color.LightGray
                            )
                        }
                    }

                    StatCard("SALDO TIM", "Rp $money")
                    StatCard("KEMENANGAN", wins.toString())
                    StatCard("KEKALAHAN", losses.toString())

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        "OFFLINE CAREER MODE",
                        color = Color(0xFF7F91AE),
                        fontSize = 11.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxHeight()
                ) {
                    Text(
                        "DASHBOARD",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF202B40)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                "BERITA TIM",
                                color = Color(0xFFFFC857),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                message,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        "MANAJEMEN TIM",
                        color = Color(0xFFFFC857),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        item {
                            GameButton("SIMULASI PERTANDINGAN") {
                                if ((0..1).random() == 1) {
                                    wins++
                                    money += 500000
                                    message = "Tim menang! Bonus Rp500.000 diterima."
                                } else {
                                    losses++
                                    message = "Tim kalah. Evaluasi strategi diperlukan."
                                }
                            }
                        }

                        item {
                            GameButton("LATIHAN TIM") {
                                money -= 100000
                                message = "Latihan selesai. Tim semakin siap bertanding!"
                            }
                        }

                        item {
                            GameButton("SPONSOR") {
                                money += 1000000
                                message = "Sponsor baru memberikan dana Rp1.000.000!"
                            }
                        }

                        item {
                            GameButton("PENGATURAN TIM") {
                                teamName = if (teamName == "My Esports Team") {
                                    "Garuda Esports"
                                } else {
                                    "My Esports Team"
                                }
                                message = "Nama tim berhasil diubah."
                            }
                        }

                        item {
                            GameButton("RESET KARIER") {
                                money = 5000000
                                wins = 0
                                losses = 0
                                message = "Karier baru dimulai!"
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF202B40)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                title,
                color = Color.LightGray,
                fontSize = 11.sp
            )
            Text(
                value,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GameButton(
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF304A70)
        )
    ) {
        Text(
            title,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
