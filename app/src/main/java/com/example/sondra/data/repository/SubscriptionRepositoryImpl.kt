package com.example.sondra.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.android.billingclient.api.Purchase
import com.example.sondra.core.di.ApplicationScope
import com.example.sondra.data.billing.BillingClientWrapper
import com.example.sondra.data.billing.PurchaseResult
import com.example.sondra.data.remote.CloudFunctionsService
import com.example.sondra.domain.model.SubscriptionStatus
import com.example.sondra.domain.model.SubscriptionTier
import com.example.sondra.domain.repository.SubscriptionRepository
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepositoryImpl @Inject constructor(
    private val billingClientWrapper: BillingClientWrapper,
    private val cloudFunctionsService: CloudFunctionsService,
    private val dataStore: DataStore<Preferences>,
    private val firebaseAuth: FirebaseAuth,
    @ApplicationScope private val applicationScope: CoroutineScope
) : SubscriptionRepository {

    private companion object {
        val KEY_TIER = stringPreferencesKey("subscription_tier")
        val KEY_USAGE_COUNT = intPreferencesKey("ai_usage_count")
        val KEY_USAGE_LIMIT = intPreferencesKey("ai_usage_limit")
        val KEY_PRODUCT_ID = stringPreferencesKey("subscription_product_id")
        val KEY_EXPIRES_AT = longPreferencesKey("subscription_expires_at")
    }

    override val subscriptionStatus: Flow<SubscriptionStatus> = dataStore.data
        .map { prefs ->
            SubscriptionStatus(
                tier = if (prefs[KEY_TIER] == "pro") SubscriptionTier.PRO else SubscriptionTier.FREE,
                aiUsageCount = prefs[KEY_USAGE_COUNT] ?: 0,
                aiUsageLimit = prefs[KEY_USAGE_LIMIT] ?: 5,
                productId = prefs[KEY_PRODUCT_ID],
                expiresAt = prefs[KEY_EXPIRES_AT]
            )
        }
        .catch { emit(SubscriptionStatus()) }

    init {
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                if (firebaseAuth.currentUser != null) {
                    applicationScope.launch { refreshStatus() }
                }
            }
        })

        applicationScope.launch {
            billingClientWrapper.purchaseResults.collect { result ->
                if (result is PurchaseResult.Purchased) {
                    val purchase = result.purchase
                    if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return@collect
                    val productId = purchase.products.firstOrNull() ?: return@collect
                    try {
                        validatePurchase(purchase.purchaseToken, productId)
                    } catch (_: Exception) {}
                }
            }
        }

        var previousUserId: String? = firebaseAuth.currentUser?.uid
        firebaseAuth.addAuthStateListener { auth ->
            val currentUserId = auth.currentUser?.uid
            if (previousUserId == null && currentUserId != null) {
                // signed in — restore real count from Firebase
                applicationScope.launch { refreshStatus() }
            } else if (previousUserId != null && currentUserId == null) {
                // signed out — clear stale local counts
                applicationScope.launch {
                    dataStore.edit { prefs ->
                        prefs.remove(KEY_TIER)
                        prefs.remove(KEY_USAGE_COUNT)
                        prefs.remove(KEY_USAGE_LIMIT)
                        prefs.remove(KEY_PRODUCT_ID)
                        prefs.remove(KEY_EXPIRES_AT)
                    }
                }
            }
            previousUserId = currentUserId
        }
    }

    override suspend fun refreshStatus() {
        try {
            // Query Play Store for the current active purchase token.
            // This returns the latest token (including post-renewal tokens), so
            // validatePurchase will fetch an up-to-date expiresAt from the Play API.
            val activePurchases = billingClientWrapper.queryActivePurchases()
            val active = activePurchases.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            if (active != null) {
                val productId = active.products.firstOrNull() ?: return
                validatePurchase(active.purchaseToken, productId)
            } else {
                // No active purchase in Play Store — fetch server status, which
                // will now downgrade the tier if subscriptionExpiresAt has passed.
                val dto = cloudFunctionsService.getSubscriptionStatus()
                persistStatus(dto.tier, dto.aiUsageCount, dto.aiUsageLimit, dto.productId, dto.expiresAt)
            }
        } catch (_: Exception) {}
    }

    override suspend fun validatePurchase(purchaseToken: String, productId: String) {
        val dto = cloudFunctionsService.validatePurchase(purchaseToken, productId)
        persistStatus(dto.tier, dto.aiUsageCount, dto.aiUsageLimit, dto.productId, dto.expiresAt)
    }

    override suspend fun restorePurchases() {
        val purchases = billingClientWrapper.queryActivePurchases()
        purchases
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            .forEach { purchase ->
                val productId = purchase.products.firstOrNull() ?: return@forEach
                try {
                    validatePurchase(purchase.purchaseToken, productId)
                } catch (_: Exception) {}
            }
    }

    private suspend fun persistStatus(
        tier: String,
        usageCount: Int,
        usageLimit: Int,
        productId: String?,
        expiresAt: Long?
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_TIER] = tier
            prefs[KEY_USAGE_COUNT] = usageCount
            prefs[KEY_USAGE_LIMIT] = usageLimit
            if (productId != null) prefs[KEY_PRODUCT_ID] = productId else prefs.remove(KEY_PRODUCT_ID)
            if (expiresAt != null) prefs[KEY_EXPIRES_AT] = expiresAt else prefs.remove(KEY_EXPIRES_AT)
        }
    }
}
