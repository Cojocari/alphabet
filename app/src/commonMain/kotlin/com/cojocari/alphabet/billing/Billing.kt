package com.cojocari.alphabet.billing

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The in-app product, created in Play Console (Monetize → In-app products) and in App Store
 * Connect (In-App Purchases) as a one-time, non-consumable purchase.
 */
const val UnlockProductId = "unlock_all"

/**
 * The one-time "unlock everything" purchase: Google Play Billing on Android, the App Store on
 * iOS. The platform calls back when a purchase completes or an earlier one is restored.
 */
interface Billing {
    /** Localised price from the store (e.g. "14,99 lei"), or null until the store answers. */
    val price: String?

    /** False when the store isn't reachable (offline, or the product isn't set up yet). */
    val available: Boolean

    /** Checks the store for an earlier purchase on this account. */
    fun restore()

    /**
     * Opens the store's purchase sheet. Returns false if it can't (the product isn't loaded yet, or
     * purchases are blocked); [problem] may then say why.
     */
    fun buy(): Boolean

    /**
     * Why the last Unlock tap couldn't open the purchase sheet, or null. On iOS a tap before the product
     * has arrived waits for it, so the problem can appear a few seconds after the tap.
     */
    val problem: BuyProblem? get() = null
}

enum class BuyProblem {
    /** The store didn't answer (offline, or the product isn't available yet). */
    Unreachable,

    /** Purchases are turned off on this device (iOS Screen Time). */
    Blocked,
}

val LocalBilling = staticCompositionLocalOf<Billing> { error("No Billing provided") }
