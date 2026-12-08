package br.com.sonhodeinfancia.totem

import android.app.Application
import br.com.sonhodeinfancia.totem.di.plugPagModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TotemApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@TotemApplication)
            modules(plugPagModule)
        }
    }
}
