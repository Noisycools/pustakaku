package com.example.pustakaku

import android.app.Application
import com.example.pustakaku.data.database.PustakaDatabase
import com.example.pustakaku.data.repository.PustakaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class PustakaApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())
    val database by lazy { PustakaDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { PustakaRepository(database.pustakaDao()) }
}
