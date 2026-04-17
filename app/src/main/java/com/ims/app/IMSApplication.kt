package com.ims.app

import android.app.Application
import com.ims.app.data.AppDatabase

class IMSApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
