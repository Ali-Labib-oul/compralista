package com.example.compralista.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.compralista.data.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de categorías: las consultas SQL sobre la tabla "categories".
 * Las funciones con [Flow] se actualizan solas cuando cambian los datos.
 */
@Dao
interface CategoryDao {
    /** Categorías de una lista, ordenadas por posición y luego por nombre. */
    @Query("SELECT * FROM categories WHERE listId = :listId ORDER BY sortOrder ASC, name ASC")
    fun getCategoriesForList(listId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    /** Borra la categoría. Por el CASCADE, también se borran sus productos. */
    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    /** Inserta o actualiza. Lo usa la sincronización con Firebase. */
    @Upsert
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    // --- Consultas de una sola vez, usadas por el repositorio y FirebaseSync ---

    @Query("SELECT * FROM categories")
    suspend fun getAllCategoriesDirect(): List<CategoryEntity>

    @Query("SELECT id FROM categories")
    suspend fun getAllIds(): List<String>

    /** Ids de las categorías de una lista (para borrarlas también de Firebase). */
    @Query("SELECT id FROM categories WHERE listId = :listId")
    suspend fun getIdsForList(listId: String): List<String>

    @Query("DELETE FROM categories WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
