package com.example.ecotracker

import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.data.CarbonCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for the carbon calculation logic (pure JVM, no Android dependencies). */
class CarbonCalculatorTest {

    private val delta = 0.0001

    @Test
    fun petrolCar_multipliesDistanceByFactor() {
        // 0.171 kg/km * 10 km = 1.71 kg
        val result = CarbonCalculator.calculate(ActivityCategory.TRANSPORT, "Car (Petrol)", 10.0)
        assertEquals(1.71, result, delta)
    }

    @Test
    fun cyclingProducesNoEmissions() {
        val result = CarbonCalculator.calculate(ActivityCategory.TRANSPORT, "Cycling / Walking", 25.0)
        assertEquals(0.0, result, delta)
    }

    @Test
    fun negativeAmountIsClampedToZero() {
        val result = CarbonCalculator.calculate(ActivityCategory.ENERGY, "Grid Electricity", -5.0)
        assertEquals(0.0, result, delta)
    }

    @Test
    fun unknownOptionReturnsZero() {
        val result = CarbonCalculator.calculate(ActivityCategory.DIET, "Does not exist", 3.0)
        assertEquals(0.0, result, delta)
    }

    @Test
    fun beefHasHigherFootprintThanVegan() {
        val beef = CarbonCalculator.calculate(ActivityCategory.DIET, "Beef meal", 1.0)
        val vegan = CarbonCalculator.calculate(ActivityCategory.DIET, "Vegan meal", 1.0)
        assertTrue("Beef should emit more than a vegan meal", beef > vegan)
    }

    @Test
    fun everyCategoryExposesOptions() {
        ActivityCategory.entries.forEach { category ->
            assertTrue(
                "Category ${category.displayName} should have options",
                CarbonCalculator.optionsFor(category).isNotEmpty(),
            )
        }
    }
}
