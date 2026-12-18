package com.example.medusablox

import android.app.Application
import android.content.Context
import com.example.medusablox.data.RoomStoreRepository
import com.example.medusablox.data.StoreRepository
import com.example.medusablox.data.local.AppDatabase

/** Manual dependency container (no DI framework for the PoC). */
class AppContainer(context: Context) {
    private val database: AppDatabase by lazy { AppDatabase.build(context) }

    val repository: StoreRepository by lazy { RoomStoreRepository(context, database) }

    /** The promo dialog is shown once per app session, like sessionStorage on the website. */
    var promoDialogShown: Boolean = false
}

class MedusaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
