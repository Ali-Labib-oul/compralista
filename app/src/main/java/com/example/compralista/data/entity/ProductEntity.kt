package com.example.compralista.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla "products": un producto a comprar, dentro de una categoría de una lista.
 *
 * Las dos claves foráneas con CASCADE hacen que, al borrar la lista o la categoría,
 * se borren también sus productos.
 *
 * @property id Identificador único.
 * @property listId Lista a la que pertenece.
 * @property categoryId Categoría en la que está.
 * @property name Nombre del producto (obligatorio).
 * @property isCompleted true si ya se ha comprado. No se borra, solo se marca.
 * @property quantity Cantidad en texto libre ("2 L", "1 pack"...).
 * @property note Nota opcional.
 * @property tagsCsv Etiquetas separadas por comas (p. ej. "Bonpreu,Urgent").
 * @property addedByUserName Nombre de quien lo añadió.
 * @property createdAt Fecha de creación en milisegundos.
 */
@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("listId"), Index("categoryId")]
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val categoryId: String,
    val name: String,
    val isCompleted: Boolean = false,
    val quantity: String = "1",
    val note: String = "",
    val tagsCsv: String = "",
    val addedByUserName: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Las etiquetas ya separadas en una lista: "Bonpreu, Urgent" -> ["Bonpreu", "Urgent"]. */
    val tagList: List<String>
        get() = if (tagsCsv.isBlank()) emptyList() else tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
