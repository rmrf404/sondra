package com.example.sondra.domain.model

enum class SubscriptionTier { FREE, PRO }

data class SubscriptionStatus(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val aiUsageCount: Int = 0,
    val aiUsageLimit: Int = 5,
    val productId: String? = null,
    val expiresAt: Long? = null
) {
    val canUseAi: Boolean
        get() = tier == SubscriptionTier.PRO || aiUsageCount < aiUsageLimit

    val remainingUses: Int?
        get() = if (tier == SubscriptionTier.FREE) (aiUsageLimit - aiUsageCount).coerceAtLeast(0) else null
}

object SubscriptionProducts {
    const val PRO_MONTHLY = "sondra_pro_monthly"
    const val PRO_ANNUAL = "sondra_pro_annual"
    val ALL = listOf(PRO_MONTHLY, PRO_ANNUAL)
}
