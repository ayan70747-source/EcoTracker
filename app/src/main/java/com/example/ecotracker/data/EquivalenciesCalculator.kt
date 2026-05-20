package com.example.ecotracker.data

import java.util.Locale

/** A relatable real-world comparison for an amount of CO2. */
data class Equivalency(val iconKey: String, val label: String, val value: String)

/**
 * Translates kilograms of CO2 into tangible, everyday equivalents so the numbers
 * mean something to the user. Factors are rounded public-domain averages.
 */
object EquivalenciesCalculator {

    private const val KG_ABSORBED_PER_TREE_YEAR = 21.0   // mature tree, per year
    private const val KG_PER_KM_PETROL_CAR = 0.171
    private const val KG_PER_PHONE_CHARGE = 0.008
    private const val KG_PER_KETTLE_BOIL = 0.06

    fun forCo2(kg: Double): List<Equivalency> = listOf(
        Equivalency("tree", "Trees needed for a year to absorb this", fmt(kg / KG_ABSORBED_PER_TREE_YEAR, 1)),
        Equivalency("car", "Equivalent km driven in a petrol car", fmt(kg / KG_PER_KM_PETROL_CAR, 0)),
        Equivalency("phone", "Smartphone charges", fmt(kg / KG_PER_PHONE_CHARGE, 0)),
        Equivalency("kettle", "Kettle boils", fmt(kg / KG_PER_KETTLE_BOIL, 0)),
    )

    private fun fmt(value: Double, decimals: Int): String =
        if (value < 0.05) "0"
        else String.format(Locale.getDefault(), "%,.${decimals}f", value)
}
