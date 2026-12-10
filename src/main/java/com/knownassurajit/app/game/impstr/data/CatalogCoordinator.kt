package com.knownassurajit.app.game.impstr.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

data class PersonalizationState(
    val countryCode: String? = null,
    val regionLabel: String? = null,
    val locationConsent: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val showLocationPrompt: Boolean = false,
    val suggestedCategories: List<String> = emptyList(),
    val allCategories: List<String> = WordRepository.categoryNames(),
    val catalogStatus: CatalogStatus = CatalogStatus.Idle,
    val usingLocalWords: Boolean = false,
    val lastSyncAt: Long = 0L,
    val nextSyncAt: Long = 0L,
)

@Singleton
class CatalogCoordinator
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val store: PersonalizationStore,
        private val location: LocationPersonalization,
        private val network: CatalogNetworkClient,
        private val cache: CatalogCache,
    ) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val mutex = Mutex()
        private val networkCallbackRegistered = AtomicBoolean(false)
        private val promptDismissedInSession = AtomicBoolean(false)

        private val _state = MutableStateFlow(PersonalizationState())
        val state: StateFlow<PersonalizationState> = _state.asStateFlow()

        fun warmUp() {
            cache.prune()
            registerNetworkListener()
            scope.launch { refreshInternal(forceNetwork = false) }
        }

        fun refresh(forceNetwork: Boolean = false) {
            scope.launch { refreshInternal(forceNetwork) }
        }

        suspend fun syncIfDue(): CatalogStatus {
            refreshInternal(forceNetwork = false)
            return _state.value.catalogStatus
        }

        fun onLocationPermissionResult(granted: Boolean) {
            promptDismissedInSession.set(true)
            _state.update {
                it.copy(
                    showLocationPrompt = false,
                    locationConsent = granted,
                    hasLocationPermission = granted || location.hasCoarsePermission(),
                )
            }
            scope.launch {
                store.setLocationConsent(granted)
                refreshInternal(forceNetwork = true)
            }
        }

        fun dismissLocationPrompt() {
            promptDismissedInSession.set(true)
            _state.update { it.copy(showLocationPrompt = false) }
            scope.launch {
                store.setPromptDismissed()
            }
        }

        private fun registerNetworkListener() {
            if (!networkCallbackRegistered.compareAndSet(false, true)) return
            runCatching {
                val manager = context.getSystemService(ConnectivityManager::class.java) ?: return
                val request =
                    NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build()
                manager.registerNetworkCallback(
                    request,
                    object : ConnectivityManager.NetworkCallback() {
                        override fun onAvailable(network: Network) {
                            scope.launch {
                                val prefs = store.snapshot()
                                if (isWeeklySyncDue(prefs.lastSyncAt)) {
                                    refreshInternal(forceNetwork = false)
                                }
                            }
                        }
                    },
                )
            }
        }

        private suspend fun refreshInternal(forceNetwork: Boolean) {
            mutex.withLock {
                val prefs = store.snapshot()
                val hasPermission = location.hasCoarsePermission()
                val consent = prefs.locationConsent && hasPermission
                val showPrompt = !prefs.promptDismissed && !consent && !promptDismissedInSession.get()
                _state.update {
                    it.copy(
                        catalogStatus = CatalogStatus.Updating,
                        locationConsent = consent,
                        hasLocationPermission = hasPermission,
                        showLocationPrompt = showPrompt,
                    )
                }

                val country = resolveCountry(prefs, consent)
                if (country != prefs.countryCode) {
                    store.setCountryCode(country)
                }

                var overlay = RegionalWordPacks.overlayFor(country)

                val bundled = loadBundledCatalog(country)
                if (bundled != null) overlay = overlay.merge(bundled)

                val cachedJson = cache.readCached()
                if (cachedJson != null) {
                    runCatching { CatalogValidator.parse(cachedJson, country) }
                        .getOrNull()
                        ?.let { overlay = overlay.merge(it) }
                }

                val now = System.currentTimeMillis()
                var effectiveLastSyncAt = prefs.lastSyncAt
                val shouldFetch =
                    forceNetwork ||
                        cachedJson == null ||
                        isWeeklySyncDue(prefs.lastSyncAt, now)

                var status = if (network.isOnline()) CatalogStatus.Updated else CatalogStatus.Offline
                if (shouldFetch && network.isOnline()) {
                    val remote = network.fetchCatalog()
                    if (remote != null) {
                        val parsed = runCatching { CatalogValidator.parse(remote, country) }.getOrNull()
                        if (parsed != null) {
                            cache.writeAtomic(remote)
                            effectiveLastSyncAt = System.currentTimeMillis()
                            store.setLastSyncAt(effectiveLastSyncAt)
                            overlay = overlay.merge(parsed)
                            status = CatalogStatus.Updated
                        } else {
                            status = CatalogStatus.Failed
                        }
                    } else {
                        status = if (cachedJson == null && bundled == null) CatalogStatus.Failed else CatalogStatus.Offline
                    }
                }

                WordRepository.applyOverlay(overlay)
                val snapshot = WordRepository.snapshot.value
                val latestPrefs = store.snapshot()
                val shouldShowPrompt =
                    !latestPrefs.promptDismissed &&
                        !consent &&
                        !promptDismissedInSession.get()
                _state.value =
                    PersonalizationState(
                        countryCode = country,
                        regionLabel = overlay.regionLabel ?: RegionalWordPacks.labelFor(country),
                        locationConsent = consent,
                        hasLocationPermission = hasPermission,
                        showLocationPrompt = shouldShowPrompt,
                        suggestedCategories = snapshot.overlay.suggestedCategories,
                        allCategories = snapshot.categoryNames(),
                        catalogStatus = status,
                        usingLocalWords = overlay.extraCategories.isNotEmpty() || overlay.bonusEasyWords.isNotEmpty(),
                        lastSyncAt = effectiveLastSyncAt,
                        nextSyncAt = nextSyncAt(effectiveLastSyncAt),
                    )
            }
        }

        private suspend fun resolveCountry(
            prefs: PersonalizationPrefs,
            consent: Boolean,
        ): String? {
            val cachedFresh =
                !prefs.countryCode.isNullOrBlank() &&
                    System.currentTimeMillis() - prefs.countryCachedAt < COUNTRY_TTL_MS
            if (cachedFresh && (!consent || prefs.locationConsent)) {
                return prefs.countryCode
            }
            return location.resolveCountry(allowLocation = consent)
        }

        private fun loadBundledCatalog(country: String?): WordOverlay? =
            runCatching {
                context.assets.open(BUNDLED_CATALOG).bufferedReader().use { it.readText() }
            }.mapCatching { CatalogValidator.parse(it, country) }.getOrNull()

        companion object {
            private const val BUNDLED_CATALOG = "word_catalog.json"
            private const val COUNTRY_TTL_MS = 7L * 24 * 60 * 60 * 1000
            const val WEEKLY_SYNC_INTERVAL_MS = CatalogCache.WEEKLY_SYNC_INTERVAL_MS

            fun isWeeklySyncDue(
                lastSyncAt: Long,
                nowMs: Long = System.currentTimeMillis(),
            ): Boolean = lastSyncAt <= 0L || nowMs - lastSyncAt >= WEEKLY_SYNC_INTERVAL_MS

            fun nextSyncAt(lastSyncAt: Long): Long =
                if (lastSyncAt > 0L) lastSyncAt + WEEKLY_SYNC_INTERVAL_MS else 0L
        }
    }
