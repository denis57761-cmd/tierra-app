package app.tierra.phrases.billing

import android.app.Activity
import android.content.Context
import app.tierra.phrases.BuildConfig
import app.tierra.phrases.data.Tier
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object BillingManager {
    const val PRODUCT_PLUS_MONTHLY = "plus_monthly"
    const val PRODUCT_PLUS_YEARLY = "plus_yearly"
    const val PRODUCT_DEEP_YEARLY = "deep_yearly"
    const val PRODUCT_DEEP_LIFETIME = "deep_lifetime"

    private const val ENTITLEMENT_PLUS = "plus"
    private const val ENTITLEMENT_DEEP = "deep_pass"

    private val _currentTier = MutableStateFlow(Tier.FREE)
    val currentTier: StateFlow<Tier> = _currentTier

    private var configured = false

    fun initialize(context: Context) {
    val key = BuildConfig.REVENUECAT_API_KEY.trim()
    if (key.isBlank() || key.startsWith("goog_REPLACE") || !key.startsWith("goog_")) return
        Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
        Purchases.configure(PurchasesConfiguration.Builder(context, key).build())
        configured = true
        refreshEntitlements()
    }

    fun refreshEntitlements() {
        if (!configured) return
        Purchases.sharedInstance.getCustomerInfo(object : com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) = syncFromCustomerInfo(customerInfo)
            override fun onError(error: com.revenuecat.purchases.PurchasesError) {}
        })
    }

    fun purchaseProduct(activity: Activity, productId: String, onDone: (Boolean, String) -> Unit) {
        if (!configured) {
            // Sandbox / demo fallback before RevenueCat key is inserted
            _currentTier.value = if (productId.startsWith("deep")) Tier.DEEP_PASS else Tier.PLUS
            onDone(true, "Demo tier unlocked: ${_currentTier.value.label}")
            return
        }
        Purchases.sharedInstance.getOfferingsWith(
            onError = { onDone(false, it.message) },
            onSuccess = { offerings ->
                val pkg = offerings.current?.availablePackages
                    ?.firstOrNull { it.product.id == productId }
                if (pkg == null) {
                    onDone(false, "Product $productId not found in Play Console offering")
                    return@getOfferingsWith
                }
                Purchases.sharedInstance.purchaseWith(
                    PurchaseParams.Builder(activity, pkg).build(),
                    onError = { err, _ -> onDone(false, err.message) },
                    onSuccess = { _, info ->
                        syncFromCustomerInfo(info)
                        onDone(true, "Unlocked ${_currentTier.value.label}")
                    }
                )
            }
        )
    }

    fun restore(onDone: (Boolean, String) -> Unit) {
        if (!configured) {
            onDone(false, "Connect RevenueCat API key to restore Play purchases")
            return
        }
        Purchases.sharedInstance.restorePurchasesWith(
            onError = { onDone(false, it.message) },
            onSuccess = { info ->
                syncFromCustomerInfo(info)
                onDone(true, "Active tier: ${_currentTier.value.label}")
            }
        )
    }

    fun setDemoTier(tier: Tier) {
        _currentTier.value = tier
    }

    private fun syncFromCustomerInfo(info: CustomerInfo) {
        _currentTier.value = when {
            info.entitlements[ENTITLEMENT_DEEP]?.isActive == true -> Tier.DEEP_PASS
            info.entitlements[ENTITLEMENT_PLUS]?.isActive == true -> Tier.PLUS
            else -> Tier.FREE
        }
    }
}
