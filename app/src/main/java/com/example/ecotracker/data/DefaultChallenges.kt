package com.example.ecotracker.data

/** Seed challenges inserted the first time the database is created. */
object DefaultChallenges {
    val list: List<Challenge> = listOf(
        Challenge(title = "Meatless Monday", description = "Eat no meat for a whole day.", co2SavingKg = 4.0),
        Challenge(title = "Walk or Cycle", description = "Replace one car trip with walking or cycling.", co2SavingKg = 2.5),
        Challenge(title = "Cold Wash", description = "Run your laundry on a cold cycle.", co2SavingKg = 0.6),
        Challenge(title = "Unplug Devices", description = "Switch off devices at the wall overnight.", co2SavingKg = 0.4),
        Challenge(title = "Shorter Shower", description = "Keep your shower under 5 minutes.", co2SavingKg = 0.5),
        Challenge(title = "Reusable Bottle", description = "Use a refillable bottle instead of buying a plastic one.", co2SavingKg = 0.2),
        Challenge(title = "Local Produce", description = "Cook a meal using only locally sourced ingredients.", co2SavingKg = 1.5),
        Challenge(title = "Public Transport", description = "Take the bus or train instead of driving today.", co2SavingKg = 3.0),
    )
}
