package com.gitinclo.vibepitch.performance

import android.app.ActivityManager
import android.content.Context
import androidx.compose.runtime.Immutable
import java.io.File
import java.util.Locale

/**
 * Google Play Feb 2027 Android Vitals memory and local storage policy tiers.
 */
enum class DeviceRamTier(
    val label: String,
    val fgBudgetMb: Int,
    val bgBudgetMb: Int,
    val maxLocalRomMb: Double
) {
    TIER_4GB(
        label = "4 GB RAM Baseline",
        fgBudgetMb = 180,
        bgBudgetMb = 90,
        maxLocalRomMb = 25.0
    ),
    TIER_6GB(
        label = "6 GB RAM Mid-Tier",
        fgBudgetMb = 250,
        bgBudgetMb = 120,
        maxLocalRomMb = 35.0
    ),
    TIER_8GB_PLUS(
        label = "8 GB+ RAM High-Tier",
        fgBudgetMb = 350,
        bgBudgetMb = 150,
        maxLocalRomMb = 50.0
    )
}

enum class VitalsComplianceStatus(val label: String) {
    COMPLIANT("Compliant"),
    WATCH("Watch"),
    ACTION_REQUIRED("Action Required")
}

@Immutable
data class PlayVitalsSnapshot(
    val ramTier: DeviceRamTier = DeviceRamTier.TIER_4GB,
    val totalDeviceRamMb: Int = 4096,
    val foregroundRamMb: Int = 0,
    val foregroundBudgetMb: Int = DeviceRamTier.TIER_4GB.fgBudgetMb,
    val backgroundBudgetMb: Int = DeviceRamTier.TIER_4GB.bgBudgetMb,
    val retainedBgBitmapMb: Int = 0,
    val localStorageKb: Long = 0L,
    val cacheDirKb: Long = 0L,
    val maxLocalRomMb: Double = DeviceRamTier.TIER_4GB.maxLocalRomMb,
    val status: VitalsComplianceStatus = VitalsComplianceStatus.COMPLIANT,
    val advisories: List<String> = listOf("All Play Feb 2027 RAM, Bitmap & ROM budgets are nominal.")
)

/**
 * Pure Kotlin evaluator and safe Android collector for Google Play Feb 2027
 * Excessive Memory, Zero Retained Background Bitmaps, and Local Storage Vitals compliance.
 */
object PlayMemoryVitalsEvaluator {

    private const val BYTES_PER_KB = 1024L
    private const val BYTES_PER_MB = 1024L * 1024L
    private const val WATCH_THRESHOLD_RATIO = 0.80

    fun classifyRamTier(totalDeviceRamMb: Int): DeviceRamTier = when {
        totalDeviceRamMb <= 4608 -> DeviceRamTier.TIER_4GB
        totalDeviceRamMb <= 6656 -> DeviceRamTier.TIER_6GB
        else -> DeviceRamTier.TIER_8GB_PLUS
    }

    fun evaluate(
        totalDeviceRamMb: Int,
        foregroundRamMb: Int,
        retainedBgBitmapMb: Int = 0,
        localStorageBytes: Long = 0L,
        cacheDirBytes: Long = 0L
    ): PlayVitalsSnapshot {
        val safeTotalRamMb = totalDeviceRamMb.coerceAtLeast(1024)
        val safeFgRamMb = foregroundRamMb.coerceAtLeast(0)
        val safeBgBitmapMb = retainedBgBitmapMb.coerceAtLeast(0)
        val safeStorageBytes = localStorageBytes.coerceAtLeast(0L)
        val safeCacheBytes = cacheDirBytes.coerceAtLeast(0L)

        val tier = classifyRamTier(safeTotalRamMb)
        val fgRatio = safeFgRamMb.toDouble() / tier.fgBudgetMb.toDouble()
        val localRomMb = safeStorageBytes.toDouble() / BYTES_PER_MB.toDouble()
        val romRatio = localRomMb / tier.maxLocalRomMb

        val advisories = mutableListOf<String>()
        if (safeFgRamMb > tier.fgBudgetMb) {
            advisories += "Foreground RAM (${safeFgRamMb} MB) exceeds ${tier.label} budget (${tier.fgBudgetMb} MB)."
        } else if (fgRatio >= WATCH_THRESHOLD_RATIO) {
            advisories += "Foreground RAM (${safeFgRamMb} MB) is above 80% of ${tier.fgBudgetMb} MB budget."
        }

        if (safeBgBitmapMb > 0) {
            advisories += "Retained background bitmaps (${safeBgBitmapMb} MB) violate 0 MB background policy."
        }

        if (localRomMb > tier.maxLocalRomMb) {
            advisories += String.format(
                Locale.US,
                "Local storage (%.1f MB) exceeds %.0f MB ROM budget; trim cache.",
                localRomMb,
                tier.maxLocalRomMb
            )
        } else if (romRatio >= WATCH_THRESHOLD_RATIO) {
            advisories += String.format(
                Locale.US,
                "Local storage (%.1f MB) is approaching %.0f MB ROM budget.",
                localRomMb,
                tier.maxLocalRomMb
            )
        }

        val status = when {
            safeFgRamMb > tier.fgBudgetMb || safeBgBitmapMb > 0 || localRomMb > tier.maxLocalRomMb ->
                VitalsComplianceStatus.ACTION_REQUIRED
            fgRatio >= WATCH_THRESHOLD_RATIO || romRatio >= WATCH_THRESHOLD_RATIO ->
                VitalsComplianceStatus.WATCH
            else -> VitalsComplianceStatus.COMPLIANT
        }

        if (advisories.isEmpty()) {
            advisories += "All Play Feb 2027 RAM, Bitmap & ROM budgets are nominal."
        }

        return PlayVitalsSnapshot(
            ramTier = tier,
            totalDeviceRamMb = safeTotalRamMb,
            foregroundRamMb = safeFgRamMb,
            foregroundBudgetMb = tier.fgBudgetMb,
            backgroundBudgetMb = tier.bgBudgetMb,
            retainedBgBitmapMb = safeBgBitmapMb,
            localStorageKb = safeStorageBytes / BYTES_PER_KB,
            cacheDirKb = safeCacheBytes / BYTES_PER_KB,
            maxLocalRomMb = tier.maxLocalRomMb,
            status = status,
            advisories = advisories.toList()
        )
    }

    fun collectDeviceSnapshot(
        context: Context,
        foregroundRamMb: Int,
        retainedBgBitmapMb: Int = 0
    ): PlayVitalsSnapshot {
        val totalDeviceRamMb = readTotalDeviceRamMb(context)
        val cacheBytes = measureDirectoryBytes(context.cacheDir)
        val filesBytes = measureDirectoryBytes(context.filesDir)
        val prefsDir = File(context.applicationInfo.dataDir ?: "", "shared_prefs")
        val prefsBytes = if (prefsDir.exists()) measureDirectoryBytes(prefsDir) else 0L

        return evaluate(
            totalDeviceRamMb = totalDeviceRamMb,
            foregroundRamMb = foregroundRamMb,
            retainedBgBitmapMb = retainedBgBitmapMb,
            localStorageBytes = cacheBytes + filesBytes + prefsBytes,
            cacheDirBytes = cacheBytes
        )
    }

    /**
     * Deletes ephemeral cache files safely without touching encrypted SharedPreferences or user data.
     *
     * @return reclaimed bytes.
     */
    fun clearAppCacheSafely(context: Context): Long {
        var reclaimed = 0L
        reclaimed += deleteChildrenRecursively(context.cacheDir)
        try {
            reclaimed += deleteChildrenRecursively(context.codeCacheDir)
        } catch (_: Throwable) {
            // Safe no-op in headless/JVM test environments
        }
        return reclaimed
    }

    private fun readTotalDeviceRamMb(context: Context): Int {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            if (am != null) {
                am.getMemoryInfo(memInfo)
                val mb = (memInfo.totalMem / BYTES_PER_MB).toInt()
                if (mb > 0) mb else 4096
            } else {
                4096
            }
        } catch (_: Throwable) {
            4096
        }
    }

    internal fun measureDirectoryBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length().coerceAtLeast(0L)
        var total = 0L
        val children = dir.listFiles() ?: return 0L
        for (child in children) {
            total += if (child.isDirectory) {
                measureDirectoryBytes(child)
            } else {
                child.length().coerceAtLeast(0L)
            }
        }
        return total
    }

    private fun deleteChildrenRecursively(dir: File?): Long {
        if (dir == null || !dir.exists() || !dir.isDirectory) return 0L
        var reclaimed = 0L
        val children = dir.listFiles() ?: return 0L
        for (child in children) {
            reclaimed += deleteNodeRecursively(child)
        }
        return reclaimed
    }

    private fun deleteNodeRecursively(node: File): Long {
        if (!node.exists()) return 0L
        var reclaimed = 0L
        if (node.isDirectory) {
            val children = node.listFiles() ?: emptyArray()
            for (child in children) {
                reclaimed += deleteNodeRecursively(child)
            }
            node.delete()
        } else {
            val size = node.length().coerceAtLeast(0L)
            if (node.delete()) {
                reclaimed += size
            }
        }
        return reclaimed
    }
}
