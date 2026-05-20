package com.example.ecotracker.ui.challenges

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecotracker.data.Challenge
import com.example.ecotracker.ui.EcoViewModelProvider
import java.util.Locale

@Composable
fun ChallengesScreen(
    viewModel: ChallengesViewModel = viewModel(factory = EcoViewModelProvider.Factory),
) {
    val challenges by viewModel.challenges.collectAsStateWithLifecycle()
    var pending by remember { mutableStateOf<Challenge?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                "Green Challenges",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        items(challenges, key = { it.id }) { challenge ->
            ChallengeRow(
                challenge = challenge,
                onClick = {
                    if (challenge.isCompleted) {
                        viewModel.setCompleted(challenge, false) // allow un-completing directly
                    } else {
                        pending = challenge // confirm completion via dialog
                    }
                },
            )
        }
    }

    pending?.let { challenge ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Complete challenge?") },
            text = {
                Text(
                    "Mark \"${challenge.title}\" as done? " +
                        "You'll save about ${String.format(Locale.getDefault(), "%.1f", challenge.co2SavingKg)} kg CO2.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setCompleted(challenge, true)
                    pending = null
                }) { Text("Complete") }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ChallengeRow(challenge: Challenge, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (challenge.isCompleted)
                MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (challenge.isCompleted) Icons.Default.CheckCircle
                else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (challenge.isCompleted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            ) {
                Text(
                    challenge.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (challenge.isCompleted) TextDecoration.LineThrough else null,
                )
                Text(
                    challenge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "-${String.format(Locale.getDefault(), "%.1f", challenge.co2SavingKg)} kg",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
