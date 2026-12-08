package com.sqwado.myrecipes.data.model

import com.google.gson.annotations.SerializedName

data class AreasResponse(
    @SerializedName("meals")
    val meals: List<Area>?,
)

data class Area(
    @SerializedName("strArea")
    val name: String,
    /** Pays associé (présent sur les listes récentes TheMealDB). */
    @SerializedName("strCountry")
    val country: String? = null,
    /**
     * Valeur à passer à `filter.php?a=` pour obtenir des recettes.
     * TheMealDB est incohérent : parfois le gentilé (`Italian`), parfois le pays (`France`).
     */
    val filterKey: String = name,
) {
    /** Libellé affiché : pays si dispo, sinon nom de cuisine. */
    val displayLabel: String
        get() = country?.trim()?.takeIf { it.isNotEmpty() } ?: name
}
