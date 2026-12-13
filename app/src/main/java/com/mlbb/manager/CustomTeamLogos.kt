package com.mlbb.manager

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp

private data class CustomLogoOption(
    val key: String,
    val label: String,
    val drawable: Int
)

private val customLogoOptions = listOf(
    CustomLogoOption("phoenix", "Phoenix", R.drawable.ic_custom_phoenix),
    CustomLogoOption("wolf", "Wolf", R.drawable.ic_custom_wolf),
    CustomLogoOption("dragon", "Dragon", R.drawable.ic_custom_dragon),
    CustomLogoOption("panther", "Panther", R.drawable.ic_custom_panther),
    CustomLogoOption("cobra", "Cobra", R.drawable.ic_custom_cobra),
    CustomLogoOption("samurai", "Samurai", R.drawable.ic_custom_samurai)
)

@Composable
fun CustomTeamLogo(
    logoKey: String,
    modifier: Modifier = Modifier
) {
    val option = customLogoOptions.firstOrNull { it.key == logoKey } ?: customLogoOptions.first()
    Image(
        painter = painterResource(option.drawable),
        contentDescription = "Logo ${option.label}",
        modifier = modifier.clip(RoundedCornerShape(14.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun CustomTeamLogoPicker(
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("PILIH LOGO TIM", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            customLogoOptions.take(3).forEach { option ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedKey == option.key) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .clickable { onSelect(option.key) }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(painterResource(option.drawable), option.label, Modifier.size(76.dp), contentScale = ContentScale.Crop)
                    Text(option.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            customLogoOptions.drop(3).forEach { option ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedKey == option.key) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .clickable { onSelect(option.key) }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(painterResource(option.drawable), option.label, Modifier.size(76.dp), contentScale = ContentScale.Crop)
                    Text(option.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** Stores the selected team logo locally so it survives app restarts and works offline. */
@Composable
fun rememberCustomTeamLogo(): Pair<String, (String) -> Unit> {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("mlbb_manager_preferences", android.content.Context.MODE_PRIVATE)
    }
    var selectedKey by remember(preferences) {
        mutableStateOf(preferences.getString("custom_team_logo", "phoenix") ?: "phoenix")
    }
    val updateSelection: (String) -> Unit = { key ->
        val validKey = customLogoOptions.firstOrNull { it.key == key }?.key ?: "phoenix"
        selectedKey = validKey
        preferences.edit().putString("custom_team_logo", validKey).apply()
    }
    return selectedKey to updateSelection
}
