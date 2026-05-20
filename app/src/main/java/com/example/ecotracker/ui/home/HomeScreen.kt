package com.example.ecotracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.ui.EcoViewModelProvider
import com.example.ecotracker.ui.components.CategoryBreakdownRow
import com.example.ecotracker.ui.components.DonutChart
import com.example.ecotracker.ui.components.DonutSlice
import com.example.ecotracker.ui.components.ProgressRing
import com.example.ecotracker.ui.components.WeeklyBarChart
import com.example.ecotracker.ui.components.color
import com.example.ecotracker.ui.components.equivalencyIcon
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(factory = EcoViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GreetingHeader(state)
        StatRow(state)
        GoalRingCard(state)
        WeeklyChartCard(state)
        BreakdownCard(state)
        InsightCard(state.insight)
        EquivalenciesCard(state)
        ChallengeProgressCard(state)
    }
}

@Composable
private fun GreetingHeader(state: HomeUiState) {
    val greeting = if (state.userName.isBlank()) "Welcome back" else "Hi ${state.userName}"
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(greeting, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Level ${state.progress.level.title} · ${state.progress.points} pts",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (state.progress.streakDays > 0) {
            AssistChip(
                onClick = {},
                label = { Text("${state.progress.streakDays}-day streak") },
                leadingIcon = {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFE65100))
                },
                colors = AssistChipDefaults.assistChipColors(),
            )
        }
    }
}

@Composable
private fun StatRow(state: HomeUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard("Today", String.format(Locale.getDefault(), "%.1f", state.todayCo2), "kg CO2", Modifier.weight(1f))
        StatCard("This Week", String.format(Locale.getDefault(), "%.1f", state.weekCo2), "kg CO2", Modifier.weight(1f))
    }
}

@Composable
private fun GoalRingCard(state: HomeUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(
                progress = state.goalProgress,
                ringColor = if (state.overGoal) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(state.goalProgress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("of goal", style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text("Weekly Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    String.format(Locale.getDefault(), "%.1f / %.0f kg CO2", state.weekCo2, state.weeklyGoalKg),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    if (state.overGoal) "Over budget — try a Green Challenge"
                    else "On track — keep it under your goal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeeklyChartCard(state: HomeUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Last 7 Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Daily carbon footprint (kg CO2)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            WeeklyBarChart(bars = state.weeklyBars, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
        }
    }
}

@Composable
private fun BreakdownCard(state: HomeUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Breakdown by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (state.weekCo2 <= 0.0) {
                Text(
                    "No activity logged yet this week. Add a log to see your breakdown.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                val slices = ActivityCategory.entries.map {
                    DonutSlice(state.categoryBreakdown[it] ?: 0.0, it.color())
                }
                DonutChart(slices = slices, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(String.format(Locale.getDefault(), "%.1f", state.weekCo2), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("kg CO2", style = MaterialTheme.typography.labelSmall)
                    }
                }
                ActivityCategory.entries.forEach { category ->
                    val value = state.categoryBreakdown[category] ?: 0.0
                    CategoryBreakdownRow(
                        label = category.displayName,
                        value = value,
                        fraction = (value / state.weekCo2).toFloat(),
                        color = category.color(),
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightCard(insight: String) {
    if (insight.isBlank()) return
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lightbulb, contentDescription = null)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text("Smart Insight", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(insight, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun EquivalenciesCard(state: HomeUiState) {
    if (state.weekCo2 <= 0.0) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("This Week In Perspective", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "${String.format(Locale.getDefault(), "%.1f", state.weekCo2)} kg CO2 is roughly:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            state.equivalencies.forEach { eq ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(equivalencyIcon(eq.iconKey), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Text(eq.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    Text(eq.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ChallengeProgressCard(state: HomeUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Green Challenges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            val progress = if (state.totalChallenges == 0) 0f
            else state.challengesCompleted.toFloat() / state.totalChallenges
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            )
            Text(
                "${state.challengesCompleted} of ${state.totalChallenges} completed · " +
                    "${String.format(Locale.getDefault(), "%.1f", state.co2Saved)} kg CO2 saved · " +
                    "${state.progress.unlockedCount} badges",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(unit, style = MaterialTheme.typography.bodySmall)
        }
    }
}
