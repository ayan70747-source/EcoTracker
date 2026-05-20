package com.example.ecotracker.data

/**
 * The three areas of daily life EcoTrack measures.
 * Stored in the database as the enum [name] (e.g. "TRANSPORT").
 */
enum class ActivityCategory(val displayName: String) {
    TRANSPORT("Transport"),
    DIET("Diet"),
    ENERGY("Energy");

    companion object {
        fun fromName(name: String): ActivityCategory =
            entries.firstOrNull { it.name == name } ?: TRANSPORT
    }
}

/**
 * Converts a user's everyday activity into kilograms of CO2-equivalent.
 *
 * Emission factors are approximate averages drawn from UK DEFRA 2023 conversion
 * factors and comparable public datasets. They are intentionally rounded so the
 * figures stay easy to reason about for everyday tracking rather than auditing.
 */
object CarbonCalculator {

    /** A single loggable option, e.g. "Car (Petrol)" emitting 0.171 kg CO2 per km. */
    data class ActivityOption(
        val label: String,
        val factorKgPerUnit: Double,
        val unit: String,
    )

    private val transportOptions = listOf(
        ActivityOption("Car (Petrol)", 0.171, "km"),
        ActivityOption("Car (Diesel)", 0.168, "km"),
        ActivityOption("Bus", 0.097, "km"),
        ActivityOption("Train", 0.035, "km"),
        ActivityOption("Motorbike", 0.103, "km"),
        ActivityOption("Cycling / Walking", 0.0, "km"),
    )

    private val dietOptions = listOf(
        ActivityOption("Beef meal", 6.0, "meal"),
        ActivityOption("Lamb meal", 5.2, "meal"),
        ActivityOption("Pork meal", 2.4, "meal"),
        ActivityOption("Chicken meal", 1.8, "meal"),
        ActivityOption("Fish meal", 1.7, "meal"),
        ActivityOption("Vegetarian meal", 1.2, "meal"),
        ActivityOption("Vegan meal", 0.7, "meal"),
    )

    private val energyOptions = listOf(
        ActivityOption("Grid Electricity", 0.233, "kWh"),
        ActivityOption("Natural Gas", 0.184, "kWh"),
        ActivityOption("Heating Oil", 0.246, "kWh"),
    )

    /** All loggable options for a category, in display order. */
    fun optionsFor(category: ActivityCategory): List<ActivityOption> = when (category) {
        ActivityCategory.TRANSPORT -> transportOptions
        ActivityCategory.DIET -> dietOptions
        ActivityCategory.ENERGY -> energyOptions
    }

    fun optionFor(category: ActivityCategory, label: String): ActivityOption? =
        optionsFor(category).firstOrNull { it.label == label }

    /** kg CO2-e for [amount] units of the given activity. Negative input is clamped to 0. */
    fun calculate(category: ActivityCategory, optionLabel: String, amount: Double): Double {
        val factor = optionFor(category, optionLabel)?.factorKgPerUnit ?: 0.0
        return factor * amount.coerceAtLeast(0.0)
    }
}
