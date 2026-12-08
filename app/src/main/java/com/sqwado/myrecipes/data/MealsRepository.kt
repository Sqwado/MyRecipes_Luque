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
        /**
         * Cuisines TheMealDB avec au moins une recette (sondage filter.php
         * sur gentilé et/ou pays — hors ~130 stubs vides).
         */
        val KNOWN_CUISINES_WITH_MEALS = setOf(
            "afghan",
            "albanian",
            "algerian",
            "american",
            "andorran",
            "angolan",
            "antiguan, barbudan",
            "argentine",
            "armenian",
            "aruban",
            "australian",
            "austrian",
            "azerbaijani",
            "bahamian",
            "bangladeshi",
            "barbadian",
            "belgian",
            "brazilian",
            "british",
            "bulgarian",
            "cambodian",
            "canadian",
            "caymanian",
            "chilean",
            "chinese",
            "colombian",
            "costa rican",
            "croatian",
            "cuban",
            "danish",
            "dominican",
            "dutch",
            "egyptian",
            "estonian",
            "filipino",
            "french",
            "greek",
            "indian",
            "irish",
            "italian",
            "jamaican",
            "japanese",
            "kenyan",
            "laotian",
            "malaysian",
            "mexican",
            "moroccan",
            "motswana",
            "norwegian",
            "polish",
            "portuguese",
            "russian",
            "saudi arabian",
            "slovak",
            "spanish",
            "syrian",
            "thai",
            "tunisian",
            "turkish",
            "ukrainian",
            "uruguayan",
            "venezuelan",
            "vietnamese",
        )

        /** Gentilé → pays quand filter.php?a=gentilé renvoie vide. */
        val DEMONYM_TO_COUNTRY = mapOf(
            "afghan" to "Afghanistan",
            "albanian" to "Albania",
            "american" to "United States",
            "andorran" to "Andorra",
            "angolan" to "Angola",
            "antiguan, barbudan" to "Antigua and Barbuda",
            "argentine" to "Argentina",
            "armenian" to "Armenia",
            "aruban" to "Aruba",
            "austrian" to "Austria",
            "azerbaijani" to "Azerbaijan",
            "bahamian" to "Bahamas",
            "bangladeshi" to "Bangladesh",
            "barbadian" to "Barbados",
            "belgian" to "Belgium",
            "brazilian" to "Brazil",
            "bulgarian" to "Bulgaria",
            "cambodian" to "Cambodia",
            "caymanian" to "Cayman Islands",
            "chilean" to "Chile",
            "colombian" to "Colombia",
            "costa rican" to "Costa Rica",
            "cuban" to "Cuba",
            "danish" to "Denmark",
            "dominican" to "Dominica",
            "dutch" to "Netherlands",
            "estonian" to "Estonia",
            "french" to "France",
            "indian" to "India",
            "laotian" to "Laos",
            "motswana" to "Botswana",
            "norwegian" to "Norway",
            "slovak" to "Slovakia",
            "venezuelan" to "Venezuela",
        )

        val COUNTRY_TO_DEMONYM = mapOf(
            "afghanistan" to "Afghan",
            "albania" to "Albanian",
            "andorra" to "Andorran",
            "angola" to "Angolan",
            "antigua and barbuda" to "Antiguan, Barbudan",
            "argentina" to "Argentine",
            "armenia" to "Armenian",
            "aruba" to "Aruban",
            "austria" to "Austrian",
            "azerbaijan" to "Azerbaijani",
            "bahamas" to "Bahamian",
            "bangladesh" to "Bangladeshi",
            "barbados" to "Barbadian",
            "belgium" to "Belgian",
            "botswana" to "Motswana",
            "brazil" to "Brazilian",
            "bulgaria" to "Bulgarian",
            "cambodia" to "Cambodian",
            "cayman islands" to "Caymanian",
            "chile" to "Chilean",
            "colombia" to "Colombian",
            "costa rica" to "Costa Rican",
            "cuba" to "Cuban",
            "denmark" to "Danish",
            "dominica" to "Dominican",
            "estonia" to "Estonian",
            "france" to "French",
            "india" to "Indian",
            "laos" to "Laotian",
            "netherlands" to "Dutch",
            "norway" to "Norwegian",
            "slovakia" to "Slovak",
            "united states" to "American",
            "venezuela" to "Venezuelan",
        )
    }
}
