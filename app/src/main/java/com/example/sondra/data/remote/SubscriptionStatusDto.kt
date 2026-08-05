package com.example.sondra.data.remote

import com.example.sondra.domain.model.SubscriptionStatus
import com.example.sondra.domain.model.SubscriptionTier

data class SubscriptionStatusDto(
    val tier: String,
    val aiUsageCount: Int,
    val aiUsageLimit: Int,
    val productId: String?,
    val expiresAt: Long?
) {
    fun toDomain() = SubscriptionStatus(
        tier = if (tier == "pro") SubscriptionTier.PRO else SubscriptionTier.FREE,
        aiUsageCount = aiUsageCount,
        aiUsageLimit = aiUsageLimit,
        productId = productId,
        expiresAt = expiresAt
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromMap(data: Map<String, Any>): SubscriptionStatusDto = SubscriptionStatusDto(
            tier = data["tier"] as? String ?: "free",
            aiUsageCount = (data["aiUsageCount"] as? Number)?.toInt() ?: 0,
            aiUsageLimit = (data["aiUsageLimit"] as? Number)?.toInt() ?: 5,
            productId = data["productId"] as? String,
            expiresAt = (data["expiresAt"] as? Number)?.toLong()
        )
    }
}
