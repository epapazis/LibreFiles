package org.librefiles.app

import android.app.Application

class LibreFilesApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
