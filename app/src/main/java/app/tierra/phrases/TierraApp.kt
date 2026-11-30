package app.tierra.phrases

import android.app.Application
import app.tierra.phrases.billing.BillingManager
import app.tierra.phrases.notifications.DailyPhraseScheduler

class TierraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        BillingManager.initialize(this)
        DailyPhraseScheduler.ensureChannel(this)
        DailyPhraseScheduler.scheduleForTier(this, BillingManager.currentTier.value)
    }
}
