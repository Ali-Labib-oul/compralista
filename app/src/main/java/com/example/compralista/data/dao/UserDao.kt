package com.example.compralista.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.compralista.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) de usuarios: las consultas SQL sobre la tabla "users".
 * Room genera el código de estas funciones automáticamente a partir de las anotaciones.
 *
 * Las funciones que devuelven [Flow] se actualizan solas: cada vez que cambia la tabla,
 * la pantalla recibe los datos nuevos. Las "suspend" se ejecutan una sola vez.
 */
@Dao
interface UserDao {
    /** Todos los usuarios, en tiempo real. */
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: String): Flow<UserEntity?>

    /** Inserta un usuario; si ya existe uno con el mismo id, lo sustituye. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    /** Inserta o actualiza (sin borrar la fila). Lo usa la sincronización con Firebase. */
    @Upsert
    suspend fun upsertUsers(users: List<UserEntity>)

    // --- Consultas de una sola vez, usadas por FirebaseSync ---

    @Query("SELECT * FROM users")
    suspend fun getAllUsersDirect(): List<UserEntity>

    @Query("SELECT id FROM users")
    suspend fun getAllIds(): List<String>

    @Query("DELETE FROM users WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
