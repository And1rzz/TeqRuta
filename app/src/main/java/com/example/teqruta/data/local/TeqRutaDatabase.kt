package com.example.teqruta.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrasladoEntity::class,
        DestinoEntity::class,
        VehiculoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TeqRutaDatabase : RoomDatabase() {
    abstract fun trasladoDao(): TrasladoDao
    abstract fun destinoDao(): DestinoDao
    abstract fun vehiculoDao(): VehiculoDao

    companion object {
        @Volatile
        private var INSTANCE: TeqRutaDatabase? = null

        fun getInstance(context: Context): TeqRutaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeqRutaDatabase::class.java,
                    "teqruta_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
