package com.northfield.loreturn.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.loreturn.BuildConfig
import com.northfield.loreturn.data.local.PreferencesRepository
import com.northfield.loreturn.domain.model.AppTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Google Play Billing Library v8 (8.0.0) entitlement manager with ON_RESUME purchase reconciliation,
 * pending-purchase safety, Restore Purchases, and Debug/Test Pro Preview support.
 */
class PlayBillingManager(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var billingClient: BillingClient? = null
    private var isConnecting = false

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty(), clearMissing = false)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Billing status: ${billingResult.debugMessage.ifBlank { "Try again" }}")
                }
            }
        }
    }

    init {
        scope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _state.update { current ->
                    val effectivePro = current.hasLivePurchase ||
                        prefs.cachedProEntitlement ||
                        prefs.proPreviewEnabled
                    current.copy(
                        proPreviewEnabled = prefs.proPreviewEnabled,
                        tier = if (effectivePro) AppTier.PRO else AppTier.FREE,
                    )
                }
            }
        }
        ensureConnected()
    }

    fun ensureConnected() {
        if (billingClient?.isReady == true || isConnecting) return
        isConnecting = true
        runCatching {
            val client = BillingClient.newBuilder(appContext)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .enablePrepaidPlans()
                        .build(),
                )
                .build()
            billingClient = client
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        isConnecting = false
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            queryCatalog()
                            refreshPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        isConnecting = false
                    }
                },
            )
        }.onFailure {
            isConnecting = false
        }
    }

    fun refreshOnResume() {
        if (billingClient?.isReady == true) {
            refreshPurchases()
        } else {
            ensureConnected()
        }
    }

    fun restorePurchases() {
        _state.update { it.copy(statusMessage = "Checking Google Play purchases...") }
        if (billingClient?.isReady == true) {
            refreshPurchases(userInitiated = true)
        } else {
            ensureConnected()
        }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        if (!BuildConfig.DEBUG && enabled) return
        scope.launch {
            preferencesRepository.setProPreviewEnabled(enabled)
            _state.update {
                val effective = it.hasLivePurchase || enabled
                it.copy(
                    proPreviewEnabled = enabled,
                    tier = if (effective) AppTier.PRO else AppTier.FREE,
                    statusMessage = if (enabled) "Pro Preview enabled" else "Switched back to Free tier",
                )
            }
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val client = billingClient
        val details = productDetailsMap[productId]
        if (client == null || !client.isReady || details == null) {
            ensureConnected()
            _state.update {
                it.copy(
                    statusMessage = "Google Play store unavailable offline. Use Debug Pro Preview to test Pro tools.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        if (offerToken != null) {
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        client.launchBillingFlow(activity, flowParams)
    }

    private fun queryCatalog() {
        val client = billingClient ?: return
        val subProducts = LoreBillingProducts.subscriptionIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppProducts = LoreBillingProducts.inAppIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subProducts).build(),
        ) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                result.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                publishCatalogOffers()
            }
        }

        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
        ) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                result.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                publishCatalogOffers()
            }
        }
    }

    private fun publishCatalogOffers() {
        val defaults = EntitlementState.defaultOffers()
        val merged = defaults.map { base ->
            val live = productDetailsMap[base.productId] ?: return@map base
            val livePrice = if (base.isSubscription) {
                live.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                live.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (!livePrice.isNullOrBlank()) {
                base.copy(formattedPrice = livePrice)
            } else {
                base
            }
        }
        _state.update { it.copy(offers = merged) }
    }

    private fun refreshPurchases(userInitiated: Boolean = false) {
        val client = billingClient ?: return
        val collected = mutableListOf<Purchase>()
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        ) { subResult, subPurchases ->
            val subOk = subResult.responseCode == BillingClient.BillingResponseCode.OK
            if (subOk) {
                collected.addAll(subPurchases)
            }
            client.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            ) { inAppResult, inAppPurchases ->
                val inAppOk = inAppResult.responseCode == BillingClient.BillingResponseCode.OK
                if (inAppOk) {
                    collected.addAll(inAppPurchases)
                }
                handlePurchases(
                    purchases = collected,
                    clearMissing = subOk && inAppOk,
                    userInitiated = userInitiated,
                )
            }
        }
    }

    private fun handlePurchases(
        purchases: List<Purchase>,
        clearMissing: Boolean,
        userInitiated: Boolean = false,
    ) {
        val client = billingClient
        var activeProduct: String? = null
        var pending = false

        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    activeProduct = purchase.products.firstOrNull() ?: activeProduct
                    if (!purchase.isAcknowledged && client != null && client.isReady) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        client.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
                else -> Unit
            }
        }

        val hasLive = activeProduct != null
        scope.launch {
            if (hasLive || clearMissing) {
                preferencesRepository.setCachedProEntitlement(hasLive)
            }
        }

        _state.update { current ->
            val liveGranted = if (clearMissing) hasLive else (hasLive || current.hasLivePurchase)
            val effectivePro = liveGranted || current.proPreviewEnabled
            val msg = when {
                pending -> "Purchase pending confirmation."
                userInitiated && liveGranted -> "Pro entitlement restored."
                userInitiated && !liveGranted -> "No active Play purchases found."
                else -> current.statusMessage
            }
            current.copy(
                hasLivePurchase = liveGranted,
                hasPendingPurchase = pending,
                activeProductId = activeProduct ?: current.activeProductId,
                tier = if (effectivePro) AppTier.PRO else AppTier.FREE,
                statusMessage = msg,
            )
        }
    }
}
