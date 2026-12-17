package org.eyesearch.eyebrowse.home.menu.externals

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Fetches the lists again, once a week, without anybody pressing anything.
 *
 * Only the lists already downloaded are refreshed: a list nobody asked for is not fetched behind
 * their back.
 */
class ExternalsRefreshWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = ExternalsRepository(applicationContext)
        val downloaded = repository.all().filter { repository.downloadedAt(it.id) > 0L }
        if (downloaded.isEmpty()) {
            return Result.success()
        }
        val kept = downloaded.sumOf { repository.download(it) }
        return if (kept > 0) Result.success() else Result.retry()
    }

    companion object {
        private const val NAME = "externals-refresh"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ExternalsRefreshWorker>(7, TimeUnit.DAYS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build(),
                )
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request,
                )
            }
        }
    }
}
