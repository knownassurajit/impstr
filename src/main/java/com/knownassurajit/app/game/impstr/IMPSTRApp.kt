package com.knownassurajit.app.game.impstr

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.knownassurajit.app.game.impstr.data.CatalogCoordinator
import com.knownassurajit.app.game.impstr.data.CatalogSyncScheduler
import com.knownassurajit.app.game.impstr.data.StorageHygiene
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class IMPSTRApp :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var catalogCoordinator: CatalogCoordinator

    @Inject
    lateinit var catalogSyncScheduler: CatalogSyncScheduler

    @Inject
    lateinit var storageHygiene: StorageHygiene

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() =
            Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .build()

    override fun onCreate() {
        super.onCreate()
        storageHygiene.prune()
        catalogCoordinator.warmUp()
        catalogSyncScheduler.scheduleWeeklySync()
    }
}
