package org.librefiles.app

import android.content.Context
import org.librefiles.core.common.StorageRepository
import org.librefiles.core.storage.AndroidStorageRepository
import org.librefiles.feature.settings.AppearanceRepository
import org.librefiles.feature.settings.DataStoreAppearanceRepository

/**
 * Wires the app together by hand. A dependency-injection framework is not needed yet and would add a
 * code generator to the build; this class is the one place to change if that decision is revisited.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val appearanceRepository: AppearanceRepository by lazy { DataStoreAppearanceRepository.create(appContext) }
    val storageRepository: StorageRepository by lazy { AndroidStorageRepository(appContext) }
}
