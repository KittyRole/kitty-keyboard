package org.fossify.keyboard.inputmethods.chinese.bopomofo

/**
 * Fixes a mistyped Bopomofo syllable that has no phrases, e.g. "ㄅㄧㄤˋ" becomes "ㄅㄧㄢˋ".
 *
 * Tries readings one change away: a commonly confused symbol (retroflex and dental initials, ㄋ/ㄌ,
 * ㄈ/ㄏ, front and back nasal finals) or another tone. Of the valid ones the most common syllable wins.
 */
class SyllableCorrector(
    private val isValid: (String) -> Boolean,
    private val weight: (String) -> Double? = { null },
) {
    /** The corrected reading of [reading], or null if it is valid already or none was found. */
    fun correct(reading: String): String? {
        if (reading.isEmpty() || isValid(reading)) {
            return null
        }

        // Without weights the order of the candidates decides: symbol swaps come before tone changes.
        return candidates(reading).distinct().filter(isValid)
            .withIndex()
            .maxWithOrNull(compareBy<IndexedValue<String>> { weight(it.value) ?: 0.0 }.thenByDescending { it.index })
            ?.value
    }

    private fun candidates(reading: String): List<String> {
        val swaps = reading.indices.mapNotNull { index ->
            CONFUSABLE[reading[index]]?.let { reading.replaceRange(index, index + 1, it.toString()) }
        }
        val base = reading.filterNot { it in BopomofoSyllable.TONES }
        val tones = (listOf(base) + BopomofoSyllable.TONES.map { base + it }).filter { it != reading }
        return swaps + tones
    }

    companion object {
        private val CONFUSABLE: Map<Char, Char> = listOf(
            'ㄓ' to 'ㄗ', 'ㄔ' to 'ㄘ', 'ㄕ' to 'ㄙ', 'ㄋ' to 'ㄌ', 'ㄈ' to 'ㄏ', 'ㄣ' to 'ㄥ', 'ㄢ' to 'ㄤ',
        ).flatMap { (a, b) -> listOf(a to b, b to a) }.toMap()
    }
}
