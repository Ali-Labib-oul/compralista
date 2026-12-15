package com.example.compralista.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "users": una persona que usa la app.
 *
 * No hay login real: la app crea usuarios de ejemplo (Marc, Anna, Joan) y desde el
 * círculo de perfil se elige con cuál se está usando. Cada usuario ve solo sus listas
 * y las que le han compartido.
 *
 * @property id Identificador único (p. ej. "user_marc").
 * @property name Nombre que se muestra en pantalla.
 * @property email Correo (solo informativo).
 * @property avatarColorHex Color del círculo del avatar, en formato "#RRGGBB".
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val avatarColorHex: String
)
