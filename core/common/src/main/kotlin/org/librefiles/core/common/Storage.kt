package org.librefiles.core.common

enum class VolumeKind { INTERNAL, REMOVABLE }

data class StorageVolumeInfo(
    val id: String,
    val label: String,
    val kind: VolumeKind,
    val totalBytes: Long,
    val availableBytes: Long,
) {
    /** Never negative, even if a provider reports more free space than capacity. */
    val usedBytes: Long
        get() = (totalBytes - availableBytes).coerceIn(0L, totalBytes.coerceAtLeast(0L))

    /** Capacity minus [usedBytes]; never negative. */
    val freeBytes: Long
        get() = totalBytes.coerceAtLeast(0L) - usedBytes

    /** Between 0 and 1. A volume that reports no capacity counts as empty. */
    val usedFraction: Float
        get() = if (totalBytes <= 0L) 0f else (usedBytes.toDouble() / totalBytes).toFloat()
}

/** Blocking; call from a background thread. */
fun interface StorageRepository {
    fun volumes(): List<StorageVolumeInfo>
}
