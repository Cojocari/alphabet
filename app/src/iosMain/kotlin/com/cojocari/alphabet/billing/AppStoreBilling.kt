@file:OptIn(ExperimentalForeignApi::class)

package com.cojocari.alphabet.billing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSError
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.StoreKit.SKPayment
import platform.StoreKit.SKPaymentQueue
import platform.StoreKit.SKPaymentTransaction
import platform.StoreKit.SKPaymentTransactionObserverProtocol
import platform.StoreKit.SKPaymentTransactionState
import platform.StoreKit.SKProduct
import platform.StoreKit.SKProductsRequest
import platform.StoreKit.SKProductsRequestDelegateProtocol
import platform.StoreKit.SKProductsResponse
import platform.StoreKit.SKRequest
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSEC_PER_SEC
import platform.darwin.NSObject
import platform.darwin.dispatch_after
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

/** First wait before asking the App Store again for the product; doubles up to [MaxRetrySeconds]. */
private const val FirstRetrySeconds = 3L
private const val MaxRetrySeconds = 60L

/** How long an Unlock tap waits for the product before saying the App Store isn't reachable. */
private const val BuyWaitSeconds = 12L

/**
 * [Billing] on iOS: the App Store's one-time, non-consumable "unlock_all" purchase.
 * Calls [onUnlocked] when it is bought or restored (e.g. on a new iPad with the same Apple ID).
 *
 * The product is asked for at launch and again, with growing pauses, until the App Store sends it
 * (4.8 asked only once: if that first answer failed, every Unlock tap said "isn't reachable").
 * An Unlock tap before the product has arrived opens the purchase sheet as soon as it does.
 */
class AppStoreBilling(private val onUnlocked: () -> Unit) : Billing {
    override var price by mutableStateOf<String?>(null)
        private set
    override var available by mutableStateOf(false)
        private set
    override var problem by mutableStateOf<BuyProblem?>(null)
        private set

    private var product: SKProduct? = null
    private var request: SKProductsRequest? = null
    private var loading = false
    private var retrySeconds = FirstRetrySeconds

    /** Unlock was tapped before the product arrived: open the sheet when it does. */
    private var buyWhenLoaded = false

    private val observer = TransactionObserver { problem = null; onUnlocked() }
    private val productsDelegate = ProductsDelegate(onProduct = ::productArrived, onFailed = ::loadFailed)

    /** Listens for purchases (also ones finished while the app was closed) and loads the price. */
    fun start() {
        SKPaymentQueue.defaultQueue().addTransactionObserver(observer)
        loadProduct()
    }

    private fun loadProduct() {
        if (loading || product != null) return
        loading = true
        val r = SKProductsRequest(productIdentifiers = setOf(UnlockProductId))
        r.delegate = productsDelegate
        request = r
        r.start()
    }

    /** On the main queue. */
    private fun productArrived(p: SKProduct?) {
        loading = false
        if (p == null) return loadFailed()
        product = p
        price = formatPrice(p)
        available = true
        retrySeconds = FirstRetrySeconds
        if (buyWhenLoaded) {
            buyWhenLoaded = false
            pay(p)
        }
    }

    /** On the main queue: no answer, or the answer didn't include the product. Ask again later. */
    private fun loadFailed() {
        loading = false
        available = false
        val wait = retrySeconds
        retrySeconds = minOf(retrySeconds * 2, MaxRetrySeconds)
        after(wait) { loadProduct() }
    }

    override fun restore() {
        SKPaymentQueue.defaultQueue().restoreCompletedTransactions()
    }

    override fun buy(): Boolean {
        problem = null
        if (!SKPaymentQueue.canMakePayments()) {
            problem = BuyProblem.Blocked
            return false
        }
        val p = product
        if (p != null) {
            pay(p)
            return true
        }
        // Not here yet: ask now (without waiting for the next retry) and open the sheet when it comes.
        buyWhenLoaded = true
        retrySeconds = FirstRetrySeconds
        loadProduct()
        after(BuyWaitSeconds) {
            if (buyWhenLoaded) {
                buyWhenLoaded = false
                problem = BuyProblem.Unreachable
            }
        }
        return true
    }

    private fun pay(p: SKProduct) {
        problem = null
        SKPaymentQueue.defaultQueue().addPayment(SKPayment.paymentWithProduct(p))
    }

    private fun formatPrice(p: SKProduct): String? = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        locale = p.priceLocale
    }.stringFromNumber(p.price)
}

/** Runs [block] on the main queue after [seconds]. */
private fun after(seconds: Long, block: () -> Unit) {
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, seconds * NSEC_PER_SEC.toLong()), dispatch_get_main_queue(), block)
}

private class ProductsDelegate(
    private val onProduct: (SKProduct?) -> Unit,
    private val onFailed: () -> Unit,
) : NSObject(), SKProductsRequestDelegateProtocol {
    override fun productsRequest(request: SKProductsRequest, didReceiveResponse: SKProductsResponse) {
        val p = didReceiveResponse.products.filterIsInstance<SKProduct>().firstOrNull { it.productIdentifier == UnlockProductId }
        dispatch_async(dispatch_get_main_queue()) { onProduct(p) }
    }

    override fun request(request: SKRequest, didFailWithError: NSError) {
        dispatch_async(dispatch_get_main_queue()) { onFailed() }
    }
}

private class TransactionObserver(private val onOwned: () -> Unit) : NSObject(), SKPaymentTransactionObserverProtocol {
    override fun paymentQueue(queue: SKPaymentQueue, updatedTransactions: List<*>) {
        updatedTransactions.filterIsInstance<SKPaymentTransaction>().forEach { t ->
            when (t.transactionState) {
                SKPaymentTransactionState.SKPaymentTransactionStatePurchased,
                SKPaymentTransactionState.SKPaymentTransactionStateRestored -> {
                    if (t.payment.productIdentifier == UnlockProductId) onOwned()
                    queue.finishTransaction(t)
                }
                SKPaymentTransactionState.SKPaymentTransactionStateFailed -> queue.finishTransaction(t)
                else -> {}
            }
        }
    }
}
