package com.knownassurajit.app.game.impstr.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Caches a validated catalog JSON in app cache, with size and age limits.
 */
@Singleton
class CatalogCache
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val catalogDir: File
            get() = File(context.cacheDir, "catalog").apply { mkdirs() }

        private val catalogFile: File
            get() = File(catalogDir, "words.json")

        fun readIfFresh(maxAgeMs: Long = WEEKLY_SYNC_INTERVAL_MS): String? = readCached(maxAgeMs)

        fun readCached(maxAgeMs: Long = MAX_STALE_CACHE_MS): String? {
            if (!catalogFile.isFile) return null
            val age = System.currentTimeMillis() - catalogFile.lastModified()
            if (age > maxAgeMs) return null
            if (catalogFile.length() > CatalogValidator.MaxBytes) {
                catalogFile.delete()
                return null
            }
            return catalogFile.readText(Charsets.UTF_8)
        }

        fun writeAtomic(json: String) {
            require(json.toByteArray(Charsets.UTF_8).size <= CatalogValidator.MaxBytes)
            val temp = File(catalogDir, "words.json.tmp")
            temp.writeText(json, Charsets.UTF_8)
            if (!temp.renameTo(catalogFile)) {
                catalogFile.delete()
                temp.copyTo(catalogFile, overwrite = true)
                temp.delete()
            }
        }

        fun fingerprint(): String? {
            if (!catalogFile.isFile) return null
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(catalogFile.readBytes())
            return hash.joinToString("") { "%02x".format(it) }
        }

        fun prune(maxTotalBytes: Long = 512_000L) {
            val dir = catalogDir
            if (!dir.exists()) return
            val files = dir.listFiles() ?: return
            val now = System.currentTimeMillis()
            files.forEach { file ->
                if (now - file.lastModified() > MAX_STALE_CACHE_MS || file.length() > CatalogValidator.MaxBytes) {
                    file.delete()
                }
            }
            val remaining = dir.listFiles() ?: return
            val total = remaining.sumOf { it.length() }
            if (total > maxTotalBytes) {
                remaining.sortedBy { it.lastModified() }.forEach { it.delete() }
            }
        }

        companion object {
            const val WEEKLY_SYNC_INTERVAL_MS = 7L * 24 * 60 * 60 * 1000
            const val MAX_STALE_CACHE_MS = 30L * 24 * 60 * 60 * 1000
            const val CACHE_TTL_MS = WEEKLY_SYNC_INTERVAL_MS
        }
    }
