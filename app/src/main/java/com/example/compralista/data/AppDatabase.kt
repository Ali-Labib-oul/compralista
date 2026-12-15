package com.example.compralista.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.compralista.data.dao.CategoryDao
import com.example.compralista.data.dao.ListDao
import com.example.compralista.data.dao.ProductDao
import com.example.compralista.data.dao.UserDao
import com.example.compralista.data.entity.CategoryEntity
import com.example.compralista.data.entity.ProductEntity
import com.example.compralista.data.entity.ShoppingListEntity
import com.example.compralista.data.entity.UserEntity

/**
 * Base de datos local de la app (Room, que por debajo es SQLite).
 *
 * Aquí se declaran las 4 tablas (entities) y se da acceso a sus DAOs.
 * Los datos se guardan en el móvil, así que la app funciona también sin internet.
 */
@Database(
    entities = [
        UserEntity::class,
        ShoppingListEntity::class,
        CategoryEntity::class,
        ProductEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun listDao(): ListDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao

    companion object {
        // Única instancia de la base de datos (patrón Singleton): abrirla varias veces sería lento y peligroso.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Devuelve la base de datos, creándola la primera vez.
         * `fallbackToDestructiveMigration` borra los datos si cambia la versión del esquema,
         * para no tener que escribir migraciones (aceptable en un proyecto de clase).
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "compralista_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
