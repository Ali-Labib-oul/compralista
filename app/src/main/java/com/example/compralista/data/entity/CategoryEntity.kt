package com.example.compralista.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla "categories": una categoría dentro de una lista (p. ej. "Làctics", "Begudes").
 *
 * La clave foránea con CASCADE hace que, si se borra la lista, se borren también
 * todas sus categorías automáticamente.
 *
 * @property id Identificador único.
 * @property listId Lista a la que pertenece.
 * @property name Nombre de la categoría (obligatorio).
 * @property iconName Clave del icono ("dairy", "fruit", "bakery"...), ver CategoryIcon.kt.
 * @property colorHex Color de la cabecera de la categoría.
 * @property sortOrder Posición en la que se muestra (menor = más arriba).
 */
@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Índice para que buscar las categorías de una lista sea rápido
    indices = [Index("listId")]
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val name: String,
    val iconName: String = "other",
    val colorHex: String = "#FF9800",
    val sortOrder: Int = 0
)
