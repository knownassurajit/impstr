package com.knownassurajit.app.game.impstr.data

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class WeeklyCatalogSyncTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun weeklySyncInterval_enforcesSevenDays() {
        val now = 1_750_000_000_000L
        val sixDaysAgo = now - (6L * 24 * 60 * 60 * 1000)
        val sevenDaysAgo = now - CatalogCoordinator.WEEKLY_SYNC_INTERVAL_MS

        assertTrue(CatalogCoordinator.isWeeklySyncDue(0L, now))
        assertFalse(CatalogCoordinator.isWeeklySyncDue(sixDaysAgo, now))
        assertTrue(CatalogCoordinator.isWeeklySyncDue(sevenDaysAgo, now))
        val expectedNext = now + CatalogCoordinator.WEEKLY_SYNC_INTERVAL_MS
        assertEquals(expectedNext, CatalogCoordinator.nextSyncAt(now))
        assertEquals(0L, CatalogCoordinator.nextSyncAt(0L))
    }

    @Test
    fun bundledAndRemoteJsonCatalogsMatchAndValidate() {
        val repoCatalog = File("catalog/words.json")
        val assetCatalog = File("src/main/assets/word_catalog.json")
        assertTrue("catalog/words.json must exist", repoCatalog.isFile)
        assertTrue("src/main/assets/word_catalog.json must exist", assetCatalog.isFile)

        val repoText = repoCatalog.readText(Charsets.UTF_8)
        val assetText = assetCatalog.readText(Charsets.UTF_8)
        assertEquals(repoText, assetText)

        val root = JSONObject(repoText)
        val regions = root.getJSONObject("regions")
        assertTrue(regions.length() >= 28)
        regions.keys().forEach { code ->
            val overlay = CatalogValidator.parse(repoText, code)
            assertEquals(code, overlay.regionCode)
            assertTrue("Region $code should provide bonus words", overlay.bonusEasyWords.isNotEmpty())
        }
    }

    @Test
    fun catalogCache_retainsOfflineCacheBeyondSevenDays() {
        val cache = CatalogCache(context)
        val payload = """{"version":1,"globalEasyWords":["Biryani"]}"""
        cache.writeAtomic(payload)

        val catalogFile = File(File(context.cacheDir, "catalog"), "words.json")
        assertTrue(catalogFile.isFile)

        // Age the file by 10 days: beyond the 7-day sync window, inside the 30-day offline cache limit
        val tenDaysAgo = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000)
        catalogFile.setLastModified(tenDaysAgo)

        assertNull(cache.readIfFresh())
        assertEquals(payload, cache.readCached())
    }

    @Test
    fun catalogSyncScheduler_enqueuesWeeklyConnectedWork() {
        val config =
            Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.DEBUG)
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        val scheduler = CatalogSyncScheduler(context)
        scheduler.scheduleWeeklySync()

        val workInfos =
            WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(CatalogSyncScheduler.WORK_NAME)
                .get()

        assertEquals(1, workInfos.size)
        val info = workInfos.first()
        assertEquals(WorkInfo.State.ENQUEUED, info.state)
        assertEquals(NetworkType.CONNECTED, info.constraints.requiredNetworkType)
    }

    @Test
    fun catalogSyncWorker_returnsSuccessWhenUpdatedOrOffline_andRetryOnFailure() =
        runTest {
            val coordinator = mock<CatalogCoordinator>()
            val factory =
                object : WorkerFactory() {
                    override fun createWorker(
                        appContext: Context,
                        workerClassName: String,
                        workerParameters: WorkerParameters,
                    ): ListenableWorker = CatalogSyncWorker(appContext, workerParameters, coordinator)
                }

            whenever(coordinator.syncIfDue()).thenReturn(CatalogStatus.Updated)
            val successWorker =
                TestListenableWorkerBuilder<CatalogSyncWorker>(context)
                    .setWorkerFactory(factory)
                    .build()
            assertEquals(ListenableWorker.Result.success(), successWorker.doWork())

            whenever(coordinator.syncIfDue()).thenReturn(CatalogStatus.Failed)
            val retryWorker =
                TestListenableWorkerBuilder<CatalogSyncWorker>(context)
                    .setWorkerFactory(factory)
                    .build()
            assertEquals(ListenableWorker.Result.retry(), retryWorker.doWork())
        }

    @Test
    fun securePreferences_storesAndReadsValuesSafely() {
        val prefs = SecurePreferences.open(context)
        prefs.edit {
            putString("player_names", "Alice,Bob,Charlie")
            putInt("imposter_count", 2)
            putBoolean("stealth_mode", true)
        }

        val reopened = SecurePreferences.open(context)
        assertEquals("Alice,Bob,Charlie", reopened.getString("player_names", null))
        assertEquals(2, reopened.getInt("imposter_count", 1))
        assertTrue(reopened.getBoolean("stealth_mode", false))
        assertNotNull(reopened.getString("player_names", null))
    }

    @Test
    fun locationPrompt_dismissesImmediatelyOnPermissionGrantOrDeny() =
        runTest {
            val testContext = isolatedContext("grant")
            val store = PersonalizationStore(testContext)
            val location = mock<LocationPersonalization>()
            val network = mock<CatalogNetworkClient>()
            val cache = CatalogCache(testContext)

            whenever(location.hasCoarsePermission()).thenReturn(false)
            whenever(location.resolveCountry(false)).thenReturn("US")
            whenever(location.resolveCountry(true)).thenAnswer {
                Thread.sleep(150)
                "IN"
            }
            whenever(network.isOnline()).thenReturn(false)

            val coordinator = CatalogCoordinator(testContext, store, location, network, cache)
            coordinator.syncIfDue()
            assertTrue("Onboarding prompt should show initially", coordinator.state.value.showLocationPrompt)

            whenever(location.hasCoarsePermission()).thenReturn(true)
            coordinator.onLocationPermissionResult(granted = true)
            assertFalse("Prompt must dismiss immediately on grant", coordinator.state.value.showLocationPrompt)
            assertTrue(coordinator.state.value.locationConsent)

            // Wait on real time for background Dispatchers.IO refreshInternal to complete
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                kotlinx.coroutines.delay(kotlin.time.Duration.parse("350ms"))
            }
            assertFalse("Prompt must stay dismissed after background refresh", coordinator.state.value.showLocationPrompt)
            assertTrue(store.snapshot().promptDismissed)
        }

    @Test
    fun locationPrompt_staysDismissedWhenPermissionDenied() =
        runTest {
            val testContext = isolatedContext("deny")
            val store = PersonalizationStore(testContext)
            val location = mock<LocationPersonalization>()
            val network = mock<CatalogNetworkClient>()
            val cache = CatalogCache(testContext)

            whenever(location.hasCoarsePermission()).thenReturn(false)
            whenever(location.resolveCountry(false)).thenReturn("US")
            whenever(network.isOnline()).thenReturn(false)

            val coordinator = CatalogCoordinator(testContext, store, location, network, cache)
            coordinator.syncIfDue()
            assertTrue(coordinator.state.value.showLocationPrompt)

            coordinator.onLocationPermissionResult(granted = false)
            assertFalse("Prompt must dismiss immediately when denied", coordinator.state.value.showLocationPrompt)

            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                kotlinx.coroutines.delay(kotlin.time.Duration.parse("250ms"))
            }
            assertFalse(coordinator.state.value.showLocationPrompt)
            assertTrue(store.snapshot().promptDismissed)
            assertFalse(store.snapshot().locationConsent)
        }

    private fun isolatedContext(name: String): Context {
        val dir = File(context.filesDir, "datastore-$name-${System.nanoTime()}").apply { mkdirs() }
        return object : android.content.ContextWrapper(context) {
            override fun getFilesDir(): File = dir
        }
    }
}
