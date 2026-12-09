package org.librefiles.core.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import java.io.File
import org.librefiles.core.common.StorageRepository
import org.librefiles.core.common.StorageVolumeInfo
import org.librefiles.core.common.VolumeKind

/**
 * Reports capacity of every mounted shared-storage volume without needing any storage permission.
 *
 * It asks Android for this app's own directory on each volume ([Context.getExternalFilesDirs]) and
 * reads the filesystem statistics of that directory. Those figures describe the whole volume, so they
 * match what the system Settings app shows. Volumes Android does not list there (some USB drives)
 * do not appear; browsing those arrives with the Storage Access Framework in Phase 3.
 */
class AndroidStorageRepository(context: Context) : StorageRepository {
    private val appContext = context.applicationContext

    /** Blocking: call from a background thread. */
    override fun volumes(): List<StorageVolumeInfo> {
        val storageManager = appContext.getSystemService(StorageManager::class.java)
        return appContext.getExternalFilesDirs(null)
            .mapIndexedNotNull { index, directory -> readVolume(storageManager, index, directory) }
    }

    private fun readVolume(storageManager: StorageManager?, index: Int, directory: File?): StorageVolumeInfo? {
        if (directory == null) return null
        if (Environment.getExternalStorageState(directory) != Environment.MEDIA_MOUNTED) return null

        val stats = try {
            StatFs(directory.path)
        } catch (e: IllegalArgumentException) {
            return null // The volume disappeared between the two calls.
        }
        val total = stats.totalBytes
        if (total <= 0L) return null

        val removable = try {
            Environment.isExternalStorageRemovable(directory)
        } catch (e: IllegalArgumentException) {
            index != 0
        }
        val kind = if (index == 0 && !removable) VolumeKind.INTERNAL else VolumeKind.REMOVABLE

        val systemVolume = storageManager?.getStorageVolume(directory)
        val label = when (kind) {
            VolumeKind.INTERNAL -> appContext.getString(R.string.storage_internal)
            VolumeKind.REMOVABLE -> systemVolume?.getDescription(appContext)?.takeIf { it.isNotBlank() }
                ?: appContext.getString(R.string.storage_removable)
        }

        return StorageVolumeInfo(
            id = "$index:${systemVolume?.uuid ?: "primary"}",
            label = label,
            kind = kind,
            totalBytes = total,
            availableBytes = stats.availableBytes,
        )
    }
}
