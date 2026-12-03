package com.example.segundoparcialprogramaciontres.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.segundoparcialprogramaciontres.data.local.dao.CategoriaDao
import com.example.segundoparcialprogramaciontres.data.local.dao.FavoritoDao
import com.example.segundoparcialprogramaciontres.data.local.dao.ProductoDao
import com.example.segundoparcialprogramaciontres.data.local.dao.PublicacionDao
import com.example.segundoparcialprogramaciontres.data.local.dao.TasaCambioDao
import com.example.segundoparcialprogramaciontres.data.local.entity.CategoriaEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.FavoritoEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.ProductoEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.PublicacionEntity
import com.example.segundoparcialprogramaciontres.data.local.entity.TasaCambioEntity

@Database(
    entities = [
        CategoriaEntity::class,
        ProductoEntity::class,
        FavoritoEntity::class,
        TasaCambioEntity::class,
        PublicacionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoriaDao(): CategoriaDao
    abstract fun productoDao(): ProductoDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun tasaCambioDao(): TasaCambioDao
    abstract fun publicacionDao(): PublicacionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "explorador.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
