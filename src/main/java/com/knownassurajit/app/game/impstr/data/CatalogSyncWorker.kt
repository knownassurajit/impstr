package com.knownassurajit.app.game.impstr.data

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Periodically checks for an updated remote word catalog once every week
 * when the device has an active internet connection.
 */
@HiltWorker
class CatalogSyncWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val catalogCoordinator: CatalogCoordinator,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result =
            when (catalogCoordinator.syncIfDue()) {
                CatalogStatus.Failed -> Result.retry()
                else -> Result.success()
            }
    }
