package com.example

import android.app.Application
import com.example.data.MusicRepository
import com.example.data.PreferencesRepository
import com.example.data.db.HyperMusicDatabase

class HyperMusicApp : Application() {
    val database: HyperMusicDatabase by lazy { HyperMusicDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val musicRepository: MusicRepository by lazy { MusicRepository(this, database.dao()) }
}
