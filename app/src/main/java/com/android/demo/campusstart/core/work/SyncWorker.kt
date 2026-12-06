package com.android.demo.campusstart.core.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val preferencesManager: UserPreferencesManager
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        multiUniversityRepository.ensureDemoDataSeeded()
        val prefs = preferencesManager.preferences.first()
        return when (multiUniversityRepository.syncUniversityCatalogFromFirestore(prefs.activeUniversityId)) {
            is AppResult.Success -> Result.success()
            is AppResult.Error -> if (runAttemptCount < 3) Result.retry() else Result.failure()
            AppResult.Loading -> Result.success()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "campusstart_periodic_sync"
        private const val IMMEDIATE_WORK_NAME = "campusstart_immediate_sync"

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
