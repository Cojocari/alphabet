package com.cojocari.alphabet.experiments

import com.cojocari.alphabet.i18n.Language
import com.cojocari.alphabet.ui.experiments.Exp
import com.cojocari.alphabet.ui.experiments.text
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every home experiment is complete in both languages, and none goes out without its warning. */
class ExperimentsTest {
    @Test fun fiftyExperimentsTenFree() {
        assertEquals(50, Exp.entries.size)
        assertEquals(10, Exp.entries.count { it.isFree })
        assertTrue("the free ones come first", Exp.entries.take(10).all { it.isFree })
    }

    @Test fun completeInBothLanguages() {
        for (e in Exp.entries) {
            assertTrue("$e needs", e.needs.size in 3..6 && e.needs.toSet().size == e.needs.size)
            assertEquals("$e steps", e.text(Language.English).steps.size, e.text(Language.Romanian).steps.size)
            for (language in Language.entries) {
                val t = e.text(language)
                assertTrue("$e steps", t.steps.size in 2..4)
                assertTrue("$e warning", t.care.length > 15)
                (t.steps + t.title + t.wow + t.why + t.care).forEach { assertTrue("$e: '$it'", it.isNotBlank() && '|' !in it) }
                t.steps.forEach { assertTrue("$e too long to read out: $it", it.length <= 125) }
            }
        }
    }

    /** The Romanian texts use ș and ț with a comma below, like the rest of the app. */
    @Test fun romanianLetters() = Exp.entries.forEach { e ->
        val t = e.text(Language.Romanian)
        (t.steps + t.title + t.wow + t.why + t.care).forEach { assertTrue(it, it.none { c -> c in "şţŞŢ" }) }
    }
}
