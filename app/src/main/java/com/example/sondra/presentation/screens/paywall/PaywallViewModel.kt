package com.example.sondra.presentation.screens.paywall

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.ProductDetails
import com.example.sondra.data.billing.BillingClientWrapper
import com.example.sondra.domain.model.SubscriptionProducts
import com.example.sondra.domain.model.SubscriptionStatus
import com.example.sondra.domain.usecase.subscription.GetSubscriptionStatusUseCase
import com.example.sondra.domain.usecase.subscription.RestorePurchasesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PaywallReason { UPGRADE, QUOTA_REACHED }

enum class PurchaseState { IDLE, LOADING, SUCCESS, ERROR }

data class PaywallUiState(
    val monthlyProduct: ProductDetails? = null,
    val annualProduct: ProductDetails? = null,
    val selectedProductId: String = SubscriptionProducts.PRO_ANNUAL,
    val purchaseState: PurchaseState = PurchaseState.IDLE,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus(),
    val isDismissed: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billingClientWrapper: BillingClientWrapper,
    private val getSubscriptionStatusUseCase: GetSubscriptionStatusUseCase,
    private val restorePurchasesUseCase: RestorePurchasesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaywallUiState())
    val uiState: StateFlow<PaywallUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
        viewModelScope.launch {
            getSubscriptionStatusUseCase().collect { status ->
                _uiState.update { it.copy(subscriptionStatus = status) }
                if (status.tier.name == "PRO" && _uiState.value.purchaseState == PurchaseState.LOADING) {
                    _uiState.update { it.copy(purchaseState = PurchaseState.SUCCESS) }
                }
            }
        }
    }

    private fun loadProducts() {
        viewModelScope.launch {
            val products = billingClientWrapper.querySubscriptionProducts()
            _uiState.update { state ->
                state.copy(
                    monthlyProduct = products.find { it.productId == SubscriptionProducts.PRO_MONTHLY },
                    annualProduct = products.find { it.productId == SubscriptionProducts.PRO_ANNUAL }
                )
            }
        }
    }

    fun selectProduct(productId: String) {
        _uiState.update { it.copy(selectedProductId = productId) }
    }

    fun subscribe(activity: Activity) {
        val state = _uiState.value
        val product = when (state.selectedProductId) {
            SubscriptionProducts.PRO_MONTHLY -> state.monthlyProduct
            SubscriptionProducts.PRO_ANNUAL -> state.annualProduct
            else -> null
        } ?: return

        val offerToken = product.subscriptionOfferDetails
            ?.firstOrNull()
            ?.offerToken
            ?: return

        _uiState.update { it.copy(purchaseState = PurchaseState.LOADING, errorMessage = null) }
        val result = billingClientWrapper.launchBillingFlow(activity, product, offerToken)
        if (result.responseCode != com.android.billingclient.api.BillingClient.BillingResponseCode.OK) {
            _uiState.update { it.copy(purchaseState = PurchaseState.ERROR, errorMessage = result.debugMessage) }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            _uiState.update { it.copy(purchaseState = PurchaseState.LOADING, errorMessage = null) }
            try {
                restorePurchasesUseCase()
                _uiState.update { it.copy(purchaseState = PurchaseState.IDLE) }
            } catch (e: Exception) {
                _uiState.update { it.copy(purchaseState = PurchaseState.ERROR, errorMessage = "Restore failed") }
            }
        }
    }
}
