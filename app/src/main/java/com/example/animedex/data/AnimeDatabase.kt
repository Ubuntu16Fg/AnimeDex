package com.example.animedex.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AnimeEntity::class,
        GenreEntity::class,
        AnimeGenreCrossRef::class,
        CompanyEntity::class,
        CharacterEntity::class,
        PersonEntity::class,
        AnimeCompany::class,
        AnimeCharacter::class,
        AnimeStaff::class,
        CharacterVoiceActor::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AnimeDatabase : RoomDatabase() {
    abstract fun animeDao(): AnimeDao

    companion object {
        @Volatile
        private var instance: AnimeDatabase? = null

        fun get(context: Context): AnimeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnimeDatabase::class.java,
                    "anime.db"
                )
                    .createFromAsset("databases/anime.db")
                    .build()
                    .also { instance = it }
            }
    }
}