package com.example.compralista.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.compralista.data.entity.CategoryEntity

/*
 * CategoryHeaderCard.kt: cabecera que aparece encima de los productos de cada categoría
 * en la lista de la compra, y la función auxiliar parseColor para convertir colores "#RRGGBB".
 */

/**
 * Tarjeta de cabecera de una categoría: icono de color, nombre, número de productos
 * y botones para añadir producto, editar y eliminar la categoría.
 *
 * @param category la categoría que se muestra (nombre, icono y color).
 * @param itemCount cuántos productos tiene; se muestra en una pequeña "pastilla".
 * @param onAddProduct se llama al pulsar "+" para añadir un producto a esta categoría.
 * @param onEditCategory se llama al pulsar el lápiz para editarla.
 * @param onDeleteCategory se llama al pulsar la papelera para borrarla.
 */
@Composable
fun CategoryHeaderCard(
    category: CategoryEntity,
    itemCount: Int,
    onAddProduct: () -> Unit,
    onEditCategory: () -> Unit,
    onDeleteCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Color propio de la categoría; si el texto guardado no es válido, usa el color primario del tema.
    val categoryColor = parseColor(category.colorHex, MaterialTheme.colorScheme.primary)

    // Fondo de la tarjeta con el color de la categoría muy transparente (12%).

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = categoryColor.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Parte izquierda: icono, nombre y contador. weight(1f) hace que ocupe el espacio libre.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Círculo de color con el icono de la categoría en blanco.
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(categoryColor, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CategoryIcon(
                        iconName = category.iconName,
                        contentDescription = category.name,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(8.dp))

                // "Pastilla" con el número de productos de la categoría.
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = categoryColor.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = "$itemCount",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // Parte derecha: botones de acción (añadir producto, editar, eliminar categoría).
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onAddProduct,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Afegir Producte",
                        tint = categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onEditCategory,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar Categoria",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteCategory,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar Categoria",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Convierte un color en texto (p. ej. "#FF9800") a un Color de Compose.
 * Si el texto no es un color válido, en vez de cerrar la app devuelve [defaultColor].
 * Se usa en varios componentes porque los colores se guardan como String en la base de datos.
 */
fun parseColor(colorHex: String, defaultColor: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        defaultColor
    }
}
