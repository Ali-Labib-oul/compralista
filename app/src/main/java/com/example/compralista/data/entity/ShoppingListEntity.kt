package com.example.compralista.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "shopping_lists": una lista de la compra.
 *
 * Cada lista tiene un dueño (quien la creó) y puede compartirse con otros usuarios.
 * Dentro de una lista hay categorías ([CategoryEntity]) y productos ([ProductEntity]).
 *
 * @property id Identificador único (p. ej. "list_ab12cd34").
 * @property name Nombre de la lista (p. ej. "Compra Setmanal").
 * @property ownerId Id del usuario que creó la lista.
 * @property ownerName Nombre del dueño, guardado aquí para mostrar "Compartida per ...".
 * @property shareCode Código que otra persona escribe para unirse (p. ej. "CL-8A92B").
 * @property sharedWithUserIdsCsv Ids de los usuarios con acceso, separados por comas
 *   (p. ej. "user_anna,user_joan"). Room no guarda listas, por eso se usa un texto.
 * @property colorHex Color de la lista en la interfaz.
 * @property createdAt Fecha de creación en milisegundos (sirve para ordenar).
 */
@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ownerId: String,
    val ownerName: String,
    val shareCode: String,
    val sharedWithUserIdsCsv: String = "",
    val colorHex: String = "#3F51B5",
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Devuelve true si el usuario puede ver y editar esta lista (es el dueño o se la han compartido). */
    fun hasUserAccess(userId: String): Boolean {
        if (ownerId == userId) return true
        if (sharedWithUserIdsCsv.isBlank()) return false
        val ids = sharedWithUserIdsCsv.split(",").map { it.trim() }
        return ids.contains(userId)
    }
}
