package com.cojocari.alphabet.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The free/demo/unlock rules that decide what a child can play without the purchase. */
class GameAccessRulesTest {

    @Test fun freeGameWithoutPurchaseIsNotADemo() {
        val rules = accessRules(premium = false, isFree = true, chosen = Difficulty.Easy)
        assertFalse(rules.demo)
        assertTrue(rules.hardLocked)
        assertEquals(Difficulty.Easy, rules.level)
    }

    @Test fun paidGameWithoutPurchaseIsADemo() {
        val rules = accessRules(premium = false, isFree = false, chosen = Difficulty.Medium)
        assertTrue(rules.demo)
        assertTrue(rules.hardLocked)
        assertEquals(Difficulty.Medium, rules.level)
    }

    @Test fun hardFallsBackToMediumWithoutPurchase() {
        for (isFree in listOf(true, false)) {
            val rules = accessRules(premium = false, isFree = isFree, chosen = Difficulty.Hard)
            assertEquals(Difficulty.Medium, rules.level)
        }
    }

    @Test fun purchaseUnlocksEverything() {
        for (isFree in listOf(true, false)) {
            for (chosen in Difficulty.entries) {
                val rules = accessRules(premium = true, isFree = isFree, chosen = chosen)
                assertFalse(rules.demo)
                assertFalse(rules.hardLocked)
                assertEquals(chosen, rules.level)
            }
        }
    }
}
