package com.sqwado.myrecipes.util

import com.sqwado.myrecipes.data.model.MealDetail
import org.junit.Assert.assertTrue
import org.junit.Test

class NutriScoreCalculatorTest {

    @Test
    fun dessertWithButterScoresLowerThanVeganSalad() {
        val dessert = meal(
            category = "Dessert",
            ingredients = listOf("Butter", "Sugar", "Cream", "Flour", "Egg", "Chocolate"),
        )
        val vegan = meal(
            category = "Vegan",
            ingredients = listOf("Lettuce", "Tomato", "Cucumber", "Lemon"),
        )

        val dessertScore = NutriScoreCalculator.compute(dessert)
        val veganScore = NutriScoreCalculator.compute(vegan)

        assertTrue(veganScore > dessertScore)
        assertTrue(dessertScore in 0..100)
        assertTrue(veganScore in 0..100)
    }

    @Test
    fun scoreIsAlwaysBetween0And100() {
        val heavy = meal(
            category = "Dessert",
            ingredients = List(20) { index ->
                listOf("Butter", "Cream", "Sugar", "Oil", "Cheese")[index % 5]
            },
        )
        val light = meal(
            category = "Vegan",
            ingredients = listOf("Lettuce", "Spinach", "Tomato", "Cucumber", "Lemon", "Tofu"),
        )

        assertTrue(NutriScoreCalculator.compute(heavy) in 0..100)
        assertTrue(NutriScoreCalculator.compute(light) in 0..100)
    }

    private fun meal(category: String, ingredients: List<String>): MealDetail {
        val padded = ingredients + List((20 - ingredients.size).coerceAtLeast(0)) { "" }
        return MealDetail(
            id = "1",
            name = "Test",
            category = category,
            area = "Test",
            instructions = "Mix",
            thumbUrl = null,
            ingredient1 = padded.getOrNull(0),
            ingredient2 = padded.getOrNull(1),
            ingredient3 = padded.getOrNull(2),
            ingredient4 = padded.getOrNull(3),
            ingredient5 = padded.getOrNull(4),
            ingredient6 = padded.getOrNull(5),
            ingredient7 = padded.getOrNull(6),
            ingredient8 = padded.getOrNull(7),
            ingredient9 = padded.getOrNull(8),
            ingredient10 = padded.getOrNull(9),
            ingredient11 = padded.getOrNull(10),
            ingredient12 = padded.getOrNull(11),
            ingredient13 = padded.getOrNull(12),
            ingredient14 = padded.getOrNull(13),
            ingredient15 = padded.getOrNull(14),
            ingredient16 = padded.getOrNull(15),
            ingredient17 = padded.getOrNull(16),
            ingredient18 = padded.getOrNull(17),
            ingredient19 = padded.getOrNull(18),
            ingredient20 = padded.getOrNull(19),
        )
    }
}
