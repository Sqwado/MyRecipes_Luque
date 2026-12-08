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
        // Gentilés
        "afghan" to "AF",
        "albanian" to "AL",
        "algerian" to "DZ",
        "american" to "US",
        "andorran" to "AD",
        "angolan" to "AO",
        "antiguan, barbudan" to "AG",
        "argentine" to "AR",
        "armenian" to "AM",
        "aruban" to "AW",
        "australian" to "AU",
        "austrian" to "AT",
        "azerbaijani" to "AZ",
        "bahamian" to "BS",
        "bangladeshi" to "BD",
        "barbadian" to "BB",
        "belgian" to "BE",
        "brazilian" to "BR",
        "british" to "GB",
        "bulgarian" to "BG",
        "cambodian" to "KH",
        "canadian" to "CA",
        "caymanian" to "KY",
        "chilean" to "CL",
        "chinese" to "CN",
        "colombian" to "CO",
        "costa rican" to "CR",
        "croatian" to "HR",
        "cuban" to "CU",
        "danish" to "DK",
        "dominican" to "DM",
        "dutch" to "NL",
        "egyptian" to "EG",
        "estonian" to "EE",
        "filipino" to "PH",
        "french" to "FR",
        "greek" to "GR",
        "indian" to "IN",
        "irish" to "IE",
        "italian" to "IT",
        "jamaican" to "JM",
        "japanese" to "JP",
        "kenyan" to "KE",
        "laotian" to "LA",
        "malaysian" to "MY",
        "mexican" to "MX",
        "moroccan" to "MA",
        "motswana" to "BW",
        "norwegian" to "NO",
        "polish" to "PL",
        "portuguese" to "PT",
        "russian" to "RU",
        "saudi arabian" to "SA",
        "slovak" to "SK",
        "spanish" to "ES",
        "syrian" to "SY",
        "thai" to "TH",
        "tunisian" to "TN",
        "turkish" to "TR",
        "ukrainian" to "UA",
        "uruguayan" to "UY",
        "venezuelan" to "VE",
        "vietnamese" to "VN",
        // Pays
        "afghanistan" to "AF",
        "albania" to "AL",
        "algeria" to "DZ",
        "andorra" to "AD",
        "angola" to "AO",
        "antigua and barbuda" to "AG",
        "argentina" to "AR",
        "armenia" to "AM",
        "aruba" to "AW",
        "australia" to "AU",
        "austria" to "AT",
        "azerbaijan" to "AZ",
        "bahamas" to "BS",
        "bangladesh" to "BD",
        "barbados" to "BB",
        "belgium" to "BE",
        "botswana" to "BW",
        "brazil" to "BR",
        "bulgaria" to "BG",
        "cambodia" to "KH",
        "canada" to "CA",
        "cayman islands" to "KY",
        "chile" to "CL",
        "china" to "CN",
        "colombia" to "CO",
        "costa rica" to "CR",
        "croatia" to "HR",
        "cuba" to "CU",
        "denmark" to "DK",
        "dominica" to "DM",
        "egypt" to "EG",
        "estonia" to "EE",
        "france" to "FR",
        "greece" to "GR",
        "india" to "IN",
        "ireland" to "IE",
        "italy" to "IT",
        "jamaica" to "JM",
        "japan" to "JP",
        "kenya" to "KE",
        "laos" to "LA",
        "malaysia" to "MY",
        "mexico" to "MX",
        "morocco" to "MA",
        "netherlands" to "NL",
        "norway" to "NO",
        "philippines" to "PH",
        "poland" to "PL",
        "portugal" to "PT",
        "russia" to "RU",
        "saudi arabia" to "SA",
        "slovakia" to "SK",
        "spain" to "ES",
        "syria" to "SY",
        "thailand" to "TH",
        "tunisia" to "TN",
        "turkey" to "TR",
        "ukraine" to "UA",
        "united kingdom" to "GB",
        "united states" to "US",
        "uruguay" to "UY",
        "usa" to "US",
        "uk" to "GB",
        "venezuela" to "VE",
        "vietnam" to "VN",
    )
}
