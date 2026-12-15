package com.example.compralista.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/*
 * CategoryIcon.kt: traduce el nombre de icono guardado en una categoría (texto)
 * al icono de Material correspondiente. Así en la base de datos solo se guarda un String.
 */

/**
 * Dibuja el icono de una categoría a partir de su clave de texto.
 * Se usa en la cabecera de categoría, en el diálogo de categorías y en el catálogo rápido.
 *
 * @param iconName clave del icono (p. ej. "dairy", "fruit"); también acepta nombres en catalán.
 * @param contentDescription texto para accesibilidad (lectores de pantalla); null si es decorativo.
 * @param modifier tamaño, márgenes, etc.
 * @param tint color del icono; por defecto no se tiñe.
 */
@Composable
fun CategoryIcon(
    iconName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    // Elige el icono según la clave (sin distinguir mayúsculas). Si no se reconoce, usa uno genérico.
    val imageVector: ImageVector = when (iconName.lowercase()) {
        "dairy", "làctics", "lactics" -> Icons.Default.LocalGroceryStore
        "fruit", "fruita", "verdura" -> Icons.Default.Eco
        "bakery", "forn", "pa" -> Icons.Default.BakeryDining
        "beverage", "begudes" -> Icons.Default.LocalDrink
        "meat", "carn", "peix" -> Icons.Default.Fastfood
        "cleaning", "neteja" -> Icons.Default.CleaningServices
        "shopping", "cistella" -> Icons.Default.ShoppingBag
        else -> Icons.Default.Category
    }

    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
