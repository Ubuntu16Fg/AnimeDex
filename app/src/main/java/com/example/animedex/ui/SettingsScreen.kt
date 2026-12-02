package com.example.animedex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.animedex.data.SortOrder
import com.example.animedex.data.UserSettings
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSortChange: (SortOrder) -> Unit,
    onMinScoreChange: (Float) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineSmall)

        // 1. Selector de orden
        Column {
            Text("Ordenar catálogo por", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortOrder.entries.forEach { order ->
                    FilterChip(
                        selected = settings.sort == order,
                        onClick = { onSortChange(order) },
                        label = {
                            Text(
                                when (order) {
                                    SortOrder.RANK -> "Rank"
                                    SortOrder.SCORE -> "Score"
                                    SortOrder.POPULARITY -> "Popularidad"
                                }
                            )
                        }
                    )
                }
            }
        }

        // 2. Slider puntuación mínima (pasos de 0.5 de 0.0 a 9.5)
        Column {
            val formattedScore = String.format(Locale.US, "%.1f", settings.minScore)
            Text("Puntuación mínima: $formattedScore", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = settings.minScore,
                onValueChange = { raw ->
                    // Redondea a múltiplos de 0.5 para llegar exacto a 8.5
                    val stepped = (Math.round(raw * 2f) / 2f)
                    onMinScoreChange(stepped)
                },
                valueRange = 0f..9.5f
            )
        }

        // 3. Switch de tema oscuro
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Tema oscuro", style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = settings.darkTheme,
                onCheckedChange = onDarkThemeChange
            )
        }
    }
}

