package com.example.compralista.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.compralista.data.entity.CategoryEntity
import com.example.compralista.data.entity.ProductEntity
import com.example.compralista.data.entity.ShoppingListEntity
import com.example.compralista.data.entity.UserEntity

/*
 * Dialogs.kt: todos los diálogos (ventanas emergentes) de la app:
 * crear/editar lista, unirse a una lista compartida, compartir lista,
 * crear/editar categoría, crear/editar producto y cambiar de usuario.
 * Los diálogos no guardan nada por sí mismos: devuelven los datos con callbacks (onConfirm...).
 */

// Colores que el usuario puede elegir para listas y categorías (formato "#RRGGBB").
val availableColors = listOf("#3F51B5", "#E91E63", "#4CAF50", "#FF9800", "#9C27B0", "#00BCD4", "#F44336")

/**
 * Diálogo para crear una lista de la compra nueva o editar el nombre/color de una existente.
 *
 * @param initialName nombre inicial (vacío al crear, el actual al editar).
 * @param initialColorHex color inicial seleccionado.
 * @param isEdit true si se está editando: cambia el título y el texto del botón.
 * @param onDismiss se llama al cancelar o tocar fuera del diálogo.
 * @param onConfirm se llama con (nombre, color) cuando el formulario es válido.
 */
@Composable
fun CreateEditListDialog(
    initialName: String = "",
    initialColorHex: String = "#3F51B5",
    isEdit: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    // Estado del formulario: remember mantiene los valores mientras el diálogo está abierto.
    var name by remember { mutableStateOf(initialName) }
    var selectedColor by remember { mutableStateOf(initialColorHex) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEdit) "Editar Llista" else "Nova Llista de la Compra")
        },
        text = {
            Column {
                // Campo del nombre (obligatorio). Al escribir algo se borra el mensaje de error.
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) errorMessage = null
                    },
                    label = { Text("Nom de la llista *") },
                    isError = errorMessage != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Color de la llista:", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))

                // Selector de color: fila de círculos; el elegido lleva borde y una marca de verificación.

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableColors) { hex ->
                        val color = parseColor(hex, Color.Blue)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(color, CircleShape)
                                .border(
                                    width = if (selectedColor == hex) 3.dp else 0.dp,
                                    color = if (selectedColor == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == hex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Validación: el nombre no puede estar vacío; si es correcto, se devuelven los datos.
                    if (name.isBlank()) {
                        errorMessage = "El nom de la llista no pot estar buit."
                    } else {
                        onConfirm(name, selectedColor)
                    }
                }
            ) {
                Text(if (isEdit) "Guardar" else "Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel·lar")
            }
        }
    )
}

/**
 * Diálogo para unirse a una lista que ha compartido otra persona, escribiendo su código
 * (p. ej. "CL-8A92B").
 *
 * @param onDismiss se llama al cancelar.
 * @param onConfirm se llama con el código (en mayúsculas y sin espacios en los extremos).
 */
@Composable
fun JoinListDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    // Estado del formulario: código escrito y posible mensaje de error.
    var shareCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Unir-se a una Llista Compartida")
            }
        },
        text = {
            Column {
                Text(
                    text = "Introdueix el codi de compartició que t'hagi passat un amic o familiar (ex. CL-8A92B):",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Campo del código: se pasa a mayúsculas automáticamente para evitar errores al teclear.
                OutlinedTextField(
                    value = shareCode,
                    onValueChange = {
                        shareCode = it.uppercase()
                        if (it.isNotBlank()) errorMessage = null
                    },
                    label = { Text("Codi de compartició (ex. CL-8A92B) *") },
                    isError = errorMessage != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Validación: el código no puede estar vacío.
                    if (shareCode.isBlank()) {
                        errorMessage = "Ingressa un codi de compartició vàlid."
                    } else {
                        onConfirm(shareCode.trim())
                    }
                }
            ) {
                Text("Unir-se")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel·lar")
            }
        }
    )
}

/**
 * Diálogo que muestra el código para compartir una lista, con un botón para copiarlo
 * al portapapeles. Solo informa: no modifica datos.
 *
 * @param list la lista que se quiere compartir (de ella salen el nombre, el código y el creador).
 * @param onDismiss se llama al cerrar el diálogo.
 */
@Composable
fun ShareListDialog(
    list: ShoppingListEntity,
    onDismiss: () -> Unit
) {
    // Acceso al portapapeles del sistema y al contexto (necesario para mostrar el Toast).
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compartir Llista: ${list.name}") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Altres usuaris poden afegir aquesta llista a la seva app i editar-la utilitzant el següent codi d'accés:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Recuadro destacado con el código en grande y el botón de copiar.
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = list.shareCode,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        IconButton(
                            // Copia el código al portapapeles y avisa al usuario con un mensaje breve.
                            onClick = {
                                clipboardManager.setText(AnnotatedString(list.shareCode))
                                Toast.makeText(context, "Codi copiat al portapapers!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar Codi",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                // Pie informativo con el nombre del creador de la lista.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Creat per: ${list.ownerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("D'acord")
            }
        }
    )
}

/**
 * Opción de icono que se ofrece al crear una categoría.
 * [key] es lo que se guarda (lo entiende CategoryIcon) y [label] el texto visible.
 */
data class CategoryIconOption(val key: String, val label: String)

/**
 * Diálogo para crear o editar una categoría (nombre, icono y color).
 *
 * @param initialName / initialIconName / initialColorHex valores iniciales del formulario.
 * @param isEdit true si se edita una categoría existente (cambia título y botón).
 * @param onDismiss se llama al cancelar.
 * @param onConfirm se llama con (nombre, clave de icono, color) si el nombre no está vacío.
 */
@Composable
fun CreateEditCategoryDialog(
    initialName: String = "",
    initialIconName: String = "other",
    initialColorHex: String = "#FF9800",
    isEdit: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    // Estado del formulario (nombre, icono, color y error de validación).
    var name by remember { mutableStateOf(initialName) }
    var selectedIcon by remember { mutableStateOf(initialIconName) }
    var selectedColor by remember { mutableStateOf(initialColorHex) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Iconos disponibles para elegir (clave interna + etiqueta en catalán).
    val iconOptions = listOf(
        CategoryIconOption("dairy", "Làctics"),
        CategoryIconOption("fruit", "Fruita/Verdura"),
        CategoryIconOption("bakery", "Forn/Pa"),
        CategoryIconOption("beverage", "Begudes"),
        CategoryIconOption("meat", "Carn/Peix"),
        CategoryIconOption("cleaning", "Neteja"),
        CategoryIconOption("other", "Altres")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEdit) "Editar Categoria" else "Nova Categoria")
        },
        text = {
            Column {
                // Campo del nombre (obligatorio). Al escribir algo se borra el mensaje de error.
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) errorMessage = null
                    },
                    label = { Text("Nom de la categoria *") },
                    isError = errorMessage != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Icona de categoria:", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))

                // Selector de icono: fila deslizable de "chips"; el seleccionado se resalta con otro color.

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(iconOptions) { option ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedIcon == option.key) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { selectedIcon = option.key }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryIcon(
                                    iconName = option.key,
                                    contentDescription = option.label,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (selectedIcon == option.key) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedIcon == option.key) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Color de la categoria:", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))

                // Selector de color: igual que en el diálogo de listas (círculos con marca en el elegido).

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableColors) { hex ->
                        val color = parseColor(hex, Color.Yellow)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(color, CircleShape)
                                .border(
                                    width = if (selectedColor == hex) 3.dp else 0.dp,
                                    color = if (selectedColor == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == hex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Validación: la categoría necesita un nombre; si lo tiene, se devuelven los datos.
                    if (name.isBlank()) {
                        errorMessage = "Com a mínim una categoria ha de tenir un nom."
                    } else {
                        onConfirm(name, selectedIcon, selectedColor)
                    }
                }
            ) {
                Text(if (isEdit) "Guardar" else "Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel·lar")
            }
        }
    )
}

/**
 * Diálogo para añadir un producto nuevo o editar uno existente.
 * Al crear, intenta adivinar la categoría a partir del nombre (clasificación automática).
 *
 * @param categories categorías de la lista, para el desplegable.
 * @param preselectedCategoryId categoría elegida de entrada (p. ej. al pulsar "+" en una cabecera).
 * @param initialProduct producto a editar; null si se está creando uno nuevo.
 * @param onAutoSuggestCategory recibe el nombre escrito y devuelve la categoría sugerida o null.
 * @param onDismiss se llama al cancelar.
 * @param onConfirm se llama con todos los datos del formulario si el nombre no está vacío.
 *   tagsCsv son las etiquetas separadas por comas (p. ej. "Bonpreu, Urgent").
 */
@Composable
fun CreateEditProductDialog(
    categories: List<CategoryEntity>,
    preselectedCategoryId: String? = null,
    initialProduct: ProductEntity? = null,
    onAutoSuggestCategory: (String) -> CategoryEntity?,
    onDismiss: () -> Unit,
    onConfirm: (categoryId: String, name: String, quantity: String, note: String, tagsCsv: String) -> Unit
) {
    // Estado del formulario: si se edita, se rellena con los datos del producto; si no, valores por defecto.
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var quantity by remember { mutableStateOf(initialProduct?.quantity ?: "1") }
    var note by remember { mutableStateOf(initialProduct?.note ?: "") }
    var tagsCsv by remember { mutableStateOf(initialProduct?.tagsCsv ?: "") }
    // Categoría inicial: la del producto editado, si no la preseleccionada, si no la primera de la lista.
    var selectedCategoryId by remember {
        mutableStateOf(initialProduct?.categoryId ?: preselectedCategoryId ?: categories.firstOrNull()?.id ?: "")
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // Controla si el menú desplegable de categorías está abierto.
    var isDropdownExpanded by remember { mutableStateOf(false) }

    // Categoría sugerida según el nombre (solo al crear). Se recalcula cada vez que cambia el nombre
    // y sirve para mostrar el aviso "Classificació automàtica".
    val autoSuggestedCat = remember(name) {
        if (initialProduct == null && name.isNotBlank()) {
            onAutoSuggestCategory(name)
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialProduct != null) "Editar Producte" else "Nou Producte")
        },
        text = {
            Column {
                // Campo del nombre: además de guardar el texto, cambia la categoría seleccionada
                // automáticamente si se reconoce el producto (p. ej. "llet" -> Làctics).
                OutlinedTextField(
                    value = name,
                    onValueChange = { newName ->
                        name = newName
                        if (newName.isNotBlank()) errorMessage = null
                        val autoCat = onAutoSuggestCategory(newName)
                        if (autoCat != null) {
                            selectedCategoryId = autoCat.id
                        }
                    },
                    label = { Text("Nom del producte *") },
                    isError = errorMessage != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Aviso de clasificación automática: indica qué categoría se ha detectado.
                if (autoSuggestedCat != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Classificació automàtica: ${autoSuggestedCat.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Selector de categoría: campo de solo lectura que, al pulsarlo, abre un menú desplegable.
                Box(modifier = Modifier.fillMaxWidth()) {
                    val currentCat = categories.find { it.id == selectedCategoryId }
                    OutlinedTextField(
                        value = currentCat?.name ?: "Selecciona categoria",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoria") },
                        trailingIcon = {
                            IconButton(onClick = { isDropdownExpanded = !isDropdownExpanded }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isDropdownExpanded = true }
                    )

                    // Menú con todas las categorías; al elegir una se guarda y se cierra el menú.
                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Campos opcionales: cantidad (texto libre), etiquetas separadas por comas y nota.
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantitat (ex. 2 kg, 1 pack)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tagsCsv,
                    onValueChange = { tagsCsv = it },
                    label = { Text("Etiquetes / Supermercat (ex. Bonpreu, Urgent)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota opcional") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Validación: el producto necesita un nombre; si lo tiene, se devuelven todos los campos.
                    if (name.isBlank()) {
                        errorMessage = "Com a mínim un producte ha de tenir un nom."
                    } else {
                        onConfirm(selectedCategoryId, name, quantity, note, tagsCsv)
                    }
                }
            ) {
                Text(if (initialProduct != null) "Guardar" else "Afegir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel·lar")
            }
        }
    )
}

/**
 * Diálogo para cambiar de usuario (perfil). Cada usuario ve sus listas y las que le han compartido.
 *
 * @param users todos los usuarios disponibles.
 * @param currentUser el usuario activo ahora (se resalta con la etiqueta "Actiu").
 * @param onSelectUser se llama con el usuario tocado.
 * @param onDismiss se llama al cerrar el diálogo.
 */
@Composable
fun UserProfileSwitcherDialog(
    users: List<UserEntity>,
    currentUser: UserEntity?,
    onSelectUser: (UserEntity) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Seleccionar / Canviar Usuari")
            }
        },
        text = {
            Column {
                Text(
                    text = "Canvia de perfil per veure les teves llistes i les que t'han compartit:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Una tarjeta por usuario; la del usuario activo tiene otro color de fondo.
                users.forEach { user ->
                    val isCurrent = user.id == currentUser?.id
                    val color = parseColor(user.avatarColorHex, MaterialTheme.colorScheme.primary)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectUser(user) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar: círculo con el color del usuario y la inicial de su nombre.
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.name.take(1),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }

                            // Etiqueta "Actiu" solo en el usuario que está usando la app ahora.
                            if (isCurrent) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "Actiu",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tancar")
            }
        }
    )
}
