package com.northfield.loreturn.data.billing

import com.northfield.loreturn.domain.model.AppTier

object LoreBillingProducts {
    const val MONTHLY_ID = "loreturn_pro_monthly"
    const val YEARLY_ID = "loreturn_pro_yearly"
    const val LIFETIME_ID = "loreturn_pro_lifetime"

    val subscriptionIds = listOf(MONTHLY_ID, YEARLY_ID)
    val inAppIds = listOf(LIFETIME_ID)
}

data class BillingProductOffer(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val billingPeriodLabel: String,
    val isBestValue: Boolean,
    val isSubscription: Boolean,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val hasLivePurchase: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val activeProductId: String? = null,
    val statusMessage: String? = null,
    val offers: List<BillingProductOffer> = defaultOffers(),
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO || hasLivePurchase || proPreviewEnabled

    companion object {
        fun defaultOffers(): List<BillingProductOffer> = listOf(
            BillingProductOffer(
                productId = LoreBillingProducts.YEARLY_ID,
                title = "Annual DM Guild",
                formattedPrice = "$29.99",
                billingPeriodLabel = "/yr",
                isBestValue = true,
                isSubscription = true,
            ),
            BillingProductOffer(
                productId = LoreBillingProducts.MONTHLY_ID,
                title = "Monthly Table Pass",
                formattedPrice = "$4.99",
                billingPeriodLabel = "/mo",
                isBestValue = false,
                isSubscription = true,
            ),
            BillingProductOffer(
                productId = LoreBillingProducts.LIFETIME_ID,
                title = "Lifetime Vault Unlock",
                formattedPrice = "$59.99",
                billingPeriodLabel = "once",
                isBestValue = false,
                isSubscription = false,
            ),
        )
    }
}
