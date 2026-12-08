package com.sqwado.myrecipes.data

import com.sqwado.myrecipes.data.model.Area
import com.sqwado.myrecipes.data.model.Category
import com.sqwado.myrecipes.data.model.MealDetail
import com.sqwado.myrecipes.data.model.MealSummary
import com.sqwado.myrecipes.data.remote.MealDbApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.text.Collator
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference

/**
 * Point d'accès unique aux recettes distantes (TheMealDB).
 * Les ViewModels ne parlent plus à Retrofit directement.
 */
class MealsRepository(
    private val api: MealDbApi,
) {

    private val cachedNonEmptyAreas = AtomicReference<List<Area>?>(null)

    suspend fun getCategories(): List<Category> =
        api.getCategories().categories.orEmpty()

    /**
     * Cuisines ayant au moins une recette.
     *
     * TheMealDB renvoie ~200 pays (beaucoup vides) et filtre parfois sur le **pays**
     * (`France`) plutôt que le gentilé (`French`). On résout la bonne clé API.
     */
    suspend fun getAreas(forceRefresh: Boolean = false): List<Area> {
        if (!forceRefresh) {
            cachedNonEmptyAreas.get()?.let { return it }
        }

        val fromApi = api.getAreas().meals.orEmpty()
            .map { area ->
                area.copy(
                    name = area.name.trim(),
                    country = area.country?.trim()?.takeIf { it.isNotEmpty() },
                    filterKey = area.name.trim(),
                )
            }
            .filter { it.name.isNotBlank() }
            .distinctBy { it.name.lowercase(Locale.ROOT) }

        val candidates = fromApi.filter { area ->
            area.name.lowercase(Locale.ROOT) in KNOWN_CUISINES_WITH_MEALS
        }.ifEmpty { fromApi }

        val nonEmpty = resolveAreasWithMeals(candidates)
        val collator = Collator.getInstance(Locale.getDefault()).apply {
            strength = Collator.PRIMARY
        }
        val sorted = nonEmpty.sortedWith { a, b ->
            collator.compare(a.displayLabel, b.displayLabel)
        }
        cachedNonEmptyAreas.set(sorted)
        return sorted
    }

    private suspend fun resolveAreasWithMeals(candidates: List<Area>): List<Area> =
        coroutineScope {
            val semaphore = Semaphore(permits = 6)
            candidates.map { area ->
                async {
                    semaphore.withPermit { resolveAreaFilterKey(area) }
                }
            }.awaitAll().filterNotNull()
        }

    /**
     * Détermine la clé `filter.php?a=` qui renvoie des plats
     * (gentilé d’abord, puis pays — ex. French → France).
     */
    private suspend fun resolveAreaFilterKey(area: Area): Area? {
        if (hasMealsForQuery(area.name)) {
            return area.copy(filterKey = area.name)
        }
        val country = area.country?.takeIf { it.isNotBlank() }
        if (country != null && hasMealsForQuery(country)) {
            return area.copy(filterKey = country)
        }
        return null
    }

    private suspend fun hasMealsForQuery(query: String): Boolean {
        var attempt = 0
        while (attempt < 3) {
            try {
                return !api.getMealsByArea(query).meals.isNullOrEmpty()
            } catch (_: Exception) {
                attempt++
                delay(350L * attempt)
            }
        }
        return false
    }

    suspend fun getMealsByCategory(category: String): List<MealSummary> =
        api.getMealsByCategory(category).meals.orEmpty()

    /**
     * Liste des recettes d’une zone. Si le gentilé est vide (ex. `French`),
     * retente avec le pays (`France`) et d’autres alias connus.
     */
    suspend fun getMealsByArea(area: String): List<MealSummary> {
        val primary = api.getMealsByArea(area).meals.orEmpty()
        if (primary.isNotEmpty()) return primary

        for (alias in areaFilterAliases(area)) {
            val meals = runCatching { api.getMealsByArea(alias).meals.orEmpty() }
                .getOrDefault(emptyList())
            if (meals.isNotEmpty()) return meals
        }
        return emptyList()
    }

    suspend fun getMealById(mealId: String): MealDetail? =
        api.getMealById(mealId).meals?.firstOrNull()

    suspend fun searchMealsByName(query: String): List<MealSummary> =
        api.searchMealsByName(query).meals.orEmpty().map { meal ->
            MealSummary(
                id = meal.id,
                name = meal.name,
                thumbUrl = meal.thumbUrl,
            )
        }

    suspend fun getRandomMeal(): MealDetail? =
        api.getRandomMeal().meals?.firstOrNull()

    private fun areaFilterAliases(area: String): List<String> {
        val key = area.trim().lowercase(Locale.ROOT)
        val aliases = mutableListOf<String>()
        DEMONYM_TO_COUNTRY[key]?.let { aliases += it }
        COUNTRY_TO_DEMONYM[key]?.let { aliases += it }
        return aliases.distinct().filter { !it.equals(area, ignoreCase = true) }
    }

    private companion object {
        /** Cuisines TheMealDB qui exposent des recettes (hors stubs pays vides). */
        val KNOWN_CUISINES_WITH_MEALS = setOf(
            "american",
            "algerian",
            "australian",
            "british",
            "canadian",
            "chinese",
            "croatian",
            "dutch",
            "egyptian",
            "filipino",
            "french",
            "greek",
            "indian",
            "irish",
            "italian",
            "jamaican",
            "japanese",
            "kenyan",
            "malaysian",
            "mexican",
            "moroccan",
            "polish",
            "portuguese",
            "russian",
            "spanish",
            "thai",
            "tunisian",
            "turkish",
            "ukrainian",
            "vietnamese",
        )

        /** Gentilé liste → pays attendu par filter.php (cas cassés côté API). */
        val DEMONYM_TO_COUNTRY = mapOf(
            "french" to "France",
            "american" to "United States",
            "indian" to "India",
            "british" to "United Kingdom",
        )

        val COUNTRY_TO_DEMONYM = mapOf(
            "france" to "French",
            "united states" to "American",
            "india" to "Indian",
            "united kingdom" to "British",
        )
    }
}
