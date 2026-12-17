package org.fossify.keyboard.inputmethods.chinese.bopomofo

import org.fossify.keyboard.inputmethods.chinese.core.realLexicon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SyllableCorrectorTest {
    private val corrector = SyllableCorrector(realLexicon::hasUnigrams)

    @Test
    fun keepsValidReadings() {
        assertNull(corrector.correct("ㄓㄨˋ"))
        assertNull(corrector.correct(""))
    }

    @Test
    fun swapsConfusedFinal() {
        assertEquals("ㄅㄧㄢˋ", corrector.correct("ㄅㄧㄤˋ"))
    }

    @Test
    fun swapsConfusedInitial() {
        assertEquals("ㄏㄨㄥ", corrector.correct("ㄈㄨㄥ"))
    }

    @Test
    fun prefersMoreCommonSyllable() {
        // ㄅㄧㄢˋ is a final swap away and ㄅㄧㄤ a tone change away: the more common one wins.
        val weighted = SyllableCorrector({ it == "ㄅㄧㄢˋ" || it == "ㄅㄧㄤ" }) { if (it == "ㄅㄧㄤ") 2.0 else 1.0 }
        assertEquals("ㄅㄧㄤ", weighted.correct("ㄅㄧㄤˋ"))
    }

    @Test
    fun givesUpWithoutValidNeighbour() {
        assertNull(SyllableCorrector({ false }).correct("ㄅㄧㄤˋ"))
    }
}
