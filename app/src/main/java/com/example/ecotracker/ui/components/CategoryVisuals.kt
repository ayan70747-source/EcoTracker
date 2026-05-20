package com.example.ecotracker.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.ui.theme.DietColor
import com.example.ecotracker.ui.theme.EnergyColor
import com.example.ecotracker.ui.theme.TransportColor

/** Accent colour for a category, shared by chart bars and breakdown rows. */
fun ActivityCategory.color(): Color = when (this) {
    ActivityCategory.TRANSPORT -> TransportColor
    ActivityCategory.DIET -> DietColor
    ActivityCategory.ENERGY -> EnergyColor
}

fun ActivityCategory.icon(): ImageVector = when (this) {
    ActivityCategory.TRANSPORT -> Icons.Default.DirectionsCar
    ActivityCategory.DIET -> Icons.Default.Restaurant
    ActivityCategory.ENERGY -> Icons.Default.Bolt
}

/** Icon for an [com.example.ecotracker.data.Equivalency] by its iconKey. */
fun equivalencyIcon(key: String): ImageVector = when (key) {
    "tree" -> Icons.Default.Forest
    "car" -> Icons.Default.DirectionsCar
    "phone" -> Icons.Default.Smartphone
    "kettle" -> Icons.Default.Coffee
    else -> Icons.Default.Bolt
}
