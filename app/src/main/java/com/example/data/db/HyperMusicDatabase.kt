package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class,
        PlayEventEntity::class,
        FavoriteTrackEntity::class,
        ImportedTrackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HyperMusicDatabase : RoomDatabase() {
    abstract fun dao(): HyperMusicDao

    companion object {
        @Volatile
        private var INSTANCE: HyperMusicDatabase? = null

        fun getInstance(context: Context): HyperMusicDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HyperMusicDatabase::class.java,
                    "hyper_music.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
