package cl.vitairos.industrial.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Agenda la sincronizacion: ejecuta el worker incluso sin red para correr los 3 reintentos (5s, 15s, 30s). */
class SyncScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun schedule(initialDelaySeconds: Long = 0L) {
        val builder = OneTimeWorkRequestBuilder<SyncWorker>()
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RetryPolicy.BACKOFF_SECONDS.first(), TimeUnit.SECONDS)

        if (initialDelaySeconds > 0L) {
            builder.setInitialDelay(initialDelaySeconds, TimeUnit.SECONDS)
        }

        val request = builder.build()
        workManager.enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        const val UNIQUE_NAME = "vitairos-sync"
    }
}
