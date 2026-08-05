package com.example.sondra.presentation.screens.paywall

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.sondra.domain.model.SubscriptionProducts
import com.example.sondra.domain.model.SubscriptionTier
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText

private val AccentAmber = Color(0xFFF59E0B)

@Composable
fun PaywallScreen(
    reason: PaywallReason = PaywallReason.UPGRADE,
    onNavigateBack: () -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val activity = context as? Activity

    val bgColor = colorScheme.background
    val dotColor = colorScheme.onBackground.copy(alpha = 0.07f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = bgColor)
                val spacing = 20.dp.toPx()
                val radius = 1.dp.toPx()
                var x = spacing
                while (x < size.width) {
                    var y = spacing
                    while (y < size.height) {
                        drawCircle(dotColor, radius, Offset(x, y))
                        y += spacing
                    }
                    x += spacing
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawLine(
                            color = colorScheme.onBackground,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "←",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 18.sp,
                        color = colorScheme.onBackground,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { onNavigateBack() }
                    )
                    Text(
                        text = "SONDRA / PRO",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground,
                        letterSpacing = 2.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(AccentAmber)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "UPGRADE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = Color.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Spacer(Modifier.height(20.dp))

                // Quota reached banner
                if (reason == PaywallReason.QUOTA_REACHED) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, AccentAmber)
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "// QUOTA REACHED",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                letterSpacing = 1.5.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "You've used all 5 free AI analyses this month. Upgrade to Pro for unlimited access.",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Current status badge
                val status = uiState.subscriptionStatus
                if (status.tier == SubscriptionTier.FREE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CURRENT PLAN: FREE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = MutedText,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "${status.remainingUses ?: 0}/5 AI USES LEFT",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = if ((status.remainingUses ?: 0) == 0) Color(0xFFDC2626) else MutedText,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Plan comparison table
                Text(
                    text = "WHAT YOU GET",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colorScheme.onBackground.copy(alpha = 0.2f))
                ) {
                    Column {
                        PlanTableHeader(colorScheme.onBackground)
                        PlanFeatureRow("Unlimited recordings", free = true, pro = true, colorScheme.onBackground)
                        PlanFeatureRow("AI transcription", free = true, pro = true, colorScheme.onBackground)
                        PlanFeatureRow("AI analyses / month", free = false, pro = false,
                            colorScheme.onBackground, freeLabel = "5", proLabel = "∞")
                        PlanFeatureRow("Export to PDF", free = true, pro = true, colorScheme.onBackground)
                        PlanFeatureRow("Priority processing", free = false, pro = true, colorScheme.onBackground)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Plan selector
                Text(
                    text = "CHOOSE A PLAN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))

                // Annual plan
                val annualSelected = uiState.selectedProductId == SubscriptionProducts.PRO_ANNUAL
                PlanCard(
                    title = "PRO ANNUAL",
                    price = uiState.annualProduct?.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.lastOrNull()
                        ?.formattedPrice ?: "$71.88",
                    period = "/year",
                    badge = "BEST VALUE — ~$5.99/mo",
                    isSelected = annualSelected,
                    onClick = { viewModel.selectProduct(SubscriptionProducts.PRO_ANNUAL) },
                    colorScheme.onBackground
                )

                Spacer(Modifier.height(8.dp))

                // Monthly plan
                val monthlySelected = uiState.selectedProductId == SubscriptionProducts.PRO_MONTHLY
                PlanCard(
                    title = "PRO MONTHLY",
                    price = uiState.monthlyProduct?.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.lastOrNull()
                        ?.formattedPrice ?: "$7.99",
                    period = "/month",
                    badge = null,
                    isSelected = monthlySelected,
                    onClick = { viewModel.selectProduct(SubscriptionProducts.PRO_MONTHLY) },
                    colorScheme.onBackground
                )

                Spacer(Modifier.height(24.dp))

                HorizontalDivider(color = colorScheme.onBackground.copy(alpha = 0.1f), thickness = 1.dp)
                Spacer(Modifier.height(16.dp))

                // Error message
                uiState.errorMessage?.let { error ->
                    Text(
                        text = "ERROR: $error",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = Color(0xFFDC2626),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Success state
                if (uiState.purchaseState == PurchaseState.SUCCESS || status.tier == SubscriptionTier.PRO) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colorScheme.onBackground)
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "PRO ACTIVE — THANK YOU",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.background,
                            letterSpacing = 2.sp
                        )
                    }
                } else {
                    // Subscribe button
                    val isLoading = uiState.purchaseState == PurchaseState.LOADING
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isLoading) colorScheme.onBackground.copy(alpha = 0.5f) else colorScheme.onBackground)
                            .clickable(enabled = !isLoading && activity != null) {
                                activity?.let { viewModel.subscribe(it) }
                            }
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isLoading) "PROCESSING..." else "SUBSCRIBE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.background,
                            letterSpacing = 2.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Restore purchases
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.restorePurchases() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "RESTORE PURCHASES",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MutedText,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Subscription auto-renews. Cancel anytime in Google Play.",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun PlanTableHeader(borderColor: Color) {
    val mutedBorder = borderColor.copy(alpha = 0.15f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(mutedBorder, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = "FEATURE",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp,
            color = MutedText,
            letterSpacing = 1.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "FREE",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp,
            color = MutedText,
            letterSpacing = 1.sp,
            modifier = Modifier.width(48.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "PRO",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp,
            color = MutedText,
            letterSpacing = 1.sp,
            modifier = Modifier.width(48.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PlanFeatureRow(
    feature: String,
    free: Boolean,
    pro: Boolean,
    borderColor: Color,
    freeLabel: String? = null,
    proLabel: String? = null
) {
    val mutedBorder = borderColor.copy(alpha = 0.1f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(mutedBorder, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = feature,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
            Text(
                text = freeLabel ?: if (free) "✓" else "—",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (free || freeLabel != null) MaterialTheme.colorScheme.onBackground else MutedText
            )
        }
        Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
            Text(
                text = proLabel ?: if (pro) "✓" else "—",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (pro || proLabel != null) AccentAmber else MutedText,
                fontWeight = if (pro || proLabel != null) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    period: String,
    badge: String?,
    isSelected: Boolean,
    onClick: () -> Unit,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accentColor else accentColor.copy(alpha = 0.3f)
            )
            .clickable { onClick() }
            .background(if (isSelected) accentColor.copy(alpha = 0.05f) else Color.Transparent)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .border(1.5.dp, if (isSelected) accentColor else accentColor.copy(alpha = 0.4f))
                            .padding(3.dp)
                    ) {
                        if (isSelected) {
                            Box(modifier = Modifier.fillMaxSize().background(accentColor))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = 1.sp
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = price,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = period,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MutedText,
                        modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                    )
                }
            }
            badge?.let {
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .background(AccentAmber)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = it,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        color = Color.Black,
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
