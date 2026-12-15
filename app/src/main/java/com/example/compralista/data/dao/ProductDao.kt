package com.example.compralista.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.compralista.data.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de productos: las consultas SQL sobre la tabla "products".
 * Las funciones con [Flow] se actualizan solas cuando cambian los datos.
 */
@Dao
interface ProductDao {
    /** Productos de una lista: primero los pendientes y después los completados; los más nuevos arriba. */
    @Query("SELECT * FROM products WHERE listId = :listId ORDER BY isCompleted ASC, createdAt DESC")
    fun getProductsForList(listId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    /** Guarda los cambios de un producto (nombre, cantidad, marcado como completado...). */
    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    /** Inserta o actualiza. Lo usa la sincronización con Firebase. */
    @Upsert
    suspend fun upsertProducts(products: List<ProductEntity>)

    // --- Consultas de una sola vez, usadas por el repositorio y FirebaseSync ---

    @Query("SELECT * FROM products")
    suspend fun getAllProductsDirect(): List<ProductEntity>

    @Query("SELECT id FROM products")
    suspend fun getAllIds(): List<String>

    /** Ids de los productos de una lista (para borrarlos también de Firebase). */
    @Query("SELECT id FROM products WHERE listId = :listId")
    suspend fun getIdsForList(listId: String): List<String>

    /** Ids de los productos de una categoría (para borrarlos también de Firebase). */
    @Query("SELECT id FROM products WHERE categoryId = :categoryId")
    suspend fun getIdsForCategory(categoryId: String): List<String>

    @Query("DELETE FROM products WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
