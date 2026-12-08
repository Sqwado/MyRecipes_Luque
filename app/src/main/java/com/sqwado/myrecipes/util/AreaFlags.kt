package com.sqwado.myrecipes.util

import com.sqwado.myrecipes.data.model.Area
import java.util.Locale

/**
 * Drapeaux emoji à partir du code ISO pays (ex. FR → 🇫🇷).
 * Mapping basé sur les cuisines / pays TheMealDB.
 */
object AreaFlags {

    fun emojiFor(area: Area): String =
        emojiForLabel(area.country, area.name, area.displayLabel)

    fun emojiForLabel(vararg labels: String?): String {
        val iso = labels.firstNotNullOfOrNull(::isoCodeFor)
        return iso?.let(::emojiFromIso) ?: "🌍"
    }

    fun emojiFromIso(iso: String): String {
        val code = iso.trim().uppercase(Locale.ROOT)
        if (code.length != 2 || !code.all { it in 'A'..'Z' }) return "🌍"
        val first = Character.toChars(0x1F1E6 + (code[0].code - 'A'.code))
        val second = Character.toChars(0x1F1E6 + (code[1].code - 'A'.code))
        return String(first) + String(second)
    }

    fun isoCodeFor(label: String?): String? {
        val key = label?.trim()?.lowercase(Locale.ROOT)?.takeIf { it.isNotEmpty() } ?: return null
        return ISO_BY_LABEL[key]
    }

    private val ISO_BY_LABEL = mapOf(
        // Gentilés TheMealDB
        "american" to "US",
        "algerian" to "DZ",
        "australian" to "AU",
        "british" to "GB",
        "canadian" to "CA",
        "chinese" to "CN",
        "croatian" to "HR",
        "dutch" to "NL",
        "egyptian" to "EG",
        "filipino" to "PH",
        "french" to "FR",
        "greek" to "GR",
        "indian" to "IN",
        "irish" to "IE",
        "italian" to "IT",
        "jamaican" to "JM",
        "japanese" to "JP",
        "kenyan" to "KE",
        "malaysian" to "MY",
        "mexican" to "MX",
        "moroccan" to "MA",
        "polish" to "PL",
        "portuguese" to "PT",
        "russian" to "RU",
        "spanish" to "ES",
        "thai" to "TH",
        "tunisian" to "TN",
        "turkish" to "TR",
        "ukrainian" to "UA",
        "vietnamese" to "VN",
        // Pays (strCountry / alias filter)
        "algeria" to "DZ",
        "australia" to "AU",
        "canada" to "CA",
        "china" to "CN",
        "croatia" to "HR",
        "egypt" to "EG",
        "france" to "FR",
        "greece" to "GR",
        "india" to "IN",
        "ireland" to "IE",
        "italy" to "IT",
        "jamaica" to "JM",
        "japan" to "JP",
        "kenya" to "KE",
        "malaysia" to "MY",
        "mexico" to "MX",
        "morocco" to "MA",
        "netherlands" to "NL",
        "philippines" to "PH",
        "poland" to "PL",
        "portugal" to "PT",
        "russia" to "RU",
        "spain" to "ES",
        "thailand" to "TH",
        "tunisia" to "TN",
        "turkey" to "TR",
        "ukraine" to "UA",
        "united kingdom" to "GB",
        "united states" to "US",
        "usa" to "US",
        "uk" to "GB",
        "vietnam" to "VN",
    )
}
