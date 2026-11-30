package app.tierra.phrases.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.tierra.phrases.R
import app.tierra.phrases.data.PhraseRepository
import app.tierra.phrases.data.Tier
import java.util.concurrent.TimeUnit

class DailyPhraseWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = PhraseRepository(applicationContext)
        val lang = repo.getLanguage()
        val phrase = repo.phrases.randomOrNull() ?: return Result.success()

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notif = NotificationCompat.Builder(applicationContext, DailyPhraseScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Tierra")
            .setContentText(phrase.text(lang))
            .setStyle(NotificationCompat.BigTextStyle().bigText(phrase.text(lang)))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        nm.notify(phrase.id.hashCode(), notif)
        return Result.success()
    }
}

object DailyPhraseScheduler {
    const val CHANNEL_ID = "tierra_daily_phrases"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Grounding Phrases",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleForTier(context: Context, tier: Tier) {
        val intervalHours = when (tier) {
            Tier.FREE -> 24L
            Tier.PLUS -> 4L
            Tier.DEEP_PASS -> 3L
        }
        val req = PeriodicWorkRequestBuilder<DailyPhraseWorker>(intervalHours, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "tierra_daily_push",
            ExistingPeriodicWorkPolicy.UPDATE,
            req
        )
    }
}
