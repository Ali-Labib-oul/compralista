package com.example.compralista.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.compralista.data.entity.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de listas de la compra: las consultas SQL sobre la tabla "shopping_lists".
 * Las funciones con [Flow] se actualizan solas cuando cambian los datos.
 */
@Dao
interface ListDao {
    /** Todas las listas, de la más nueva a la más antigua. La pantalla filtra después las del usuario. */
    @Query("SELECT * FROM shopping_lists ORDER BY createdAt DESC")
    fun getAllLists(): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    fun getListById(id: String): Flow<ShoppingListEntity?>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    suspend fun getListByIdDirect(id: String): ShoppingListEntity?

    /** Busca una lista por su código para compartir, sin distinguir mayúsculas/minúsculas. */
    @Query("SELECT * FROM shopping_lists WHERE UPPER(shareCode) = UPPER(:shareCode) LIMIT 1")
    suspend fun getListByShareCode(shareCode: String): ShoppingListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ShoppingListEntity)

    @Update
    suspend fun updateList(list: ShoppingListEntity)

    /** Borra la lista. Por el CASCADE, también se borran sus categorías y productos. */
    @Delete
    suspend fun deleteList(list: ShoppingListEntity)

    /** Inserta o actualiza. Lo usa la sincronización con Firebase. */
    @Upsert
    suspend fun upsertLists(lists: List<ShoppingListEntity>)

    // --- Consultas de una sola vez, usadas por FirebaseSync ---

    @Query("SELECT * FROM shopping_lists")
    suspend fun getAllListsDirect(): List<ShoppingListEntity>

    @Query("SELECT id FROM shopping_lists")
    suspend fun getAllIds(): List<String>

    @Query("DELETE FROM shopping_lists WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
