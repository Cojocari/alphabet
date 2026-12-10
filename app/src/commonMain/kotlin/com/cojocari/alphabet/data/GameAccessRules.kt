package com.cojocari.alphabet.data

/**
 * The free/demo/unlock rules for one game, kept pure so they can be unit-tested:
 * - Without the purchase, a paid game is a [demo] and Hard is locked everywhere
 *   (free games and demos alike); a chosen Hard falls back to Medium.
 * - With the purchase, nothing is a demo and nothing is locked.
 */
data class AccessRules(
    val demo: Boolean,
    val hardLocked: Boolean,
    val level: Difficulty,
)

fun accessRules(premium: Boolean, isFree: Boolean, chosen: Difficulty): AccessRules {
    val hardLocked = !premium
    return AccessRules(
        demo = !premium && !isFree,
        hardLocked = hardLocked,
        level = if (hardLocked && chosen == Difficulty.Hard) Difficulty.Medium else chosen,
    )
}
