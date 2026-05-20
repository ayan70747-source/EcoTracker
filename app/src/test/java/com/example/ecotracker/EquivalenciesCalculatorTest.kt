package com.example.ecotracker

import com.example.ecotracker.data.EquivalenciesCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EquivalenciesCalculatorTest {

    @Test
    fun returnsAllFourEquivalencies() {
        val result = EquivalenciesCalculator.forCo2(50.0)
        assertEquals(4, result.size)
        val keys = result.map { it.iconKey }.toSet()
        assertTrue(keys.containsAll(listOf("tree", "car", "phone", "kettle")))
    }

    @Test
    fun zeroCo2GivesZeroValues() {
        val result = EquivalenciesCalculator.forCo2(0.0)
        assertTrue(result.all { it.value == "0" })
    }

    @Test
    fun largerCo2ProducesNonZeroCarEquivalent() {
        val car = EquivalenciesCalculator.forCo2(100.0).first { it.iconKey == "car" }
        assertTrue(car.value != "0")
    }
}
