package com.example.compralista.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.compralista.data.entity.CategoryEntity
import com.example.compralista.data.entity.ProductEntity
import com.example.compralista.data.entity.ShoppingListEntity
import com.example.compralista.data.entity.UserEntity
import com.example.compralista.data.repository.ShoppingRepository
import com.example.compralista.ui.components.CategoryHeaderCard
import com.example.compralista.ui.components.CreateEditCategoryDialog
import com.example.compralista.ui.components.CreateEditListDialog
import com.example.compralista.ui.components.CreateEditProductDialog
import com.example.compralista.ui.components.JoinListDialog
import com.example.compralista.ui.components.ProductItemCard
import com.example.compralista.ui.components.QuickAddCatalogSheet
import com.example.compralista.ui.components.ShareListDialog
import com.example.compralista.ui.components.UserProfileSwitcherDialog
import com.example.compralista.ui.components.parseColor
import com.example.compralista.util.SmartCategorizer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Pantalla principal de la app: muestra la lista de la compra activa con sus categorías y productos.
 *
 * Desde aquí el usuario puede cambiar de usuario demo (Marc, Anna, Joan), cambiar de lista con las
 * pestañas, crear/unirse/compartir/eliminar listas, buscar y filtrar productos por etiqueta (#Bonpreu),
 * marcar productos como completados y abrir los diálogos para crear o editar categorías y productos.
 *
 * @param repository Fuente de datos de la app (base de datos local Room + sincronización opcional
 * con Firebase). Toda lectura y escritura de usuarios, listas, categorías y productos pasa por él.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(repository: ShoppingRepository) {
    // Contexto de Android (necesario para mostrar Toasts) y un scope de corrutinas
    // para lanzar operaciones de base de datos sin bloquear la interfaz.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Se ejecuta una sola vez al mostrar la pantalla: inserta los datos de ejemplo si la BD está vacía
    // y después mantiene Room sincronizado con Firebase mientras la pantalla esté visible.
    LaunchedEffect(Unit) {
        repository.initializeDatabaseIfEmpty()
        repository.syncWithFirebase()
    }

    // Datos observados de la BD: cada vez que cambian en Room, la pantalla se redibuja sola.
    val users by repository.users.collectAsState(initial = emptyList())
    val allLists by repository.allLists.collectAsState(initial = emptyList())

    // Usuario elegido en el diálogo de perfil (null = aún no se ha elegido, se usará el primero).
    var currentUser by remember { mutableStateOf<UserEntity?>(null) }
    // Id de la lista elegida en las pestañas (null = se mostrará la primera disponible).
    var selectedListId by remember { mutableStateOf<String?>(null) }
    // Etiqueta por la que se filtran los productos (null = "Tots", sin filtro).
    var selectedTagFilter by remember { mutableStateOf<String?>(null) }
    // Texto escrito en el buscador de productos.
    var searchQuery by remember { mutableStateOf("") }

    // Controles de visibilidad de los diálogos: cuando valen true, el diálogo correspondiente se muestra.
    var showUserProfileDialog by remember { mutableStateOf(false) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var showJoinListDialog by remember { mutableStateOf(false) }
    var showShareListDialog by remember { mutableStateOf(false) }
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var showCreateProductDialog by remember { mutableStateOf(false) }
    // Categoría que aparecerá ya seleccionada al abrir el diálogo de nuevo producto.
    var preselectedCategoryIdForProduct by remember { mutableStateOf<String?>(null) }
    // Categoría/producto que se está editando (null = el diálogo sirve para crear uno nuevo).
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    // Muestra la hoja inferior del catálogo para añadir productos rápidos.
    var showQuickAddSheet by remember { mutableStateOf(false) }

    // Indica si el menú de los tres puntos de la barra superior está desplegado.
    var showMenuOverflow by remember { mutableStateOf(false) }

    // Usuario activo: el elegido manualmente o, si no hay ninguno, el primero de la BD.
    val activeUser = currentUser ?: users.firstOrNull()

    // Listas visibles para el usuario activo: aquellas de las que es propietario
    // o en las que aparece en sharedWithUserIds. Se recalcula solo si cambian las listas o el usuario.
    val userLists = remember(allLists, activeUser) {
        if (activeUser != null) {
            allLists.filter { it.hasUserAccess(activeUser.id) }
        } else {
            allLists
        }
    }

    // Lista que se muestra en pantalla: la seleccionada o, si ya no existe/no es accesible, la primera.
    val activeList = remember(userLists, selectedListId) {
        userLists.find { it.id == selectedListId } ?: userLists.firstOrNull()
    }

    // Categorías de la lista activa. Al cambiar de lista se observa un nuevo Flow;
    // si no hay lista, se usa un Flow con una lista vacía.
    val categories by remember(activeList) {
        if (activeList != null) {
            repository.getCategoriesForList(activeList.id)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }.collectAsState(initial = emptyList())

    // Todos los productos de la lista activa (misma idea que con las categorías).
    val products by remember(activeList) {
        if (activeList != null) {
            repository.getProductsForList(activeList.id)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }.collectAsState(initial = emptyList())

    // Todas las etiquetas distintas usadas en la lista activa, ordenadas (para los chips de filtro).
    val allTags = remember(products) {
        products.flatMap { it.tagList }.distinct().sorted()
    }

    // Productos filtrados: deben coincidir con el texto buscado (en nombre o nota)
    // y, si hay una etiqueta seleccionada, contenerla.
    val filteredProducts = remember(products, searchQuery, selectedTagFilter) {
        products.filter { product ->
            val matchesSearch = searchQuery.isBlank() ||
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.note.contains(searchQuery, ignoreCase = true)
            val matchesTag = selectedTagFilter == null || product.tagList.contains(selectedTagFilter)
            matchesSearch && matchesTag
        }
    }

    // Separamos los productos filtrados en pendientes (van en su categoría) y completados (van al final).
    val pendingProducts = remember(filteredProducts) { filteredProducts.filter { !it.isCompleted } }
    val completedProducts = remember(filteredProducts) { filteredProducts.filter { it.isCompleted } }

    // Datos para la barra de progreso. Se usan todos los productos (sin filtro)
    // para que el progreso real de la lista no cambie al buscar o filtrar.
    val totalCount = products.size
    val completedCount = products.count { it.isCompleted }
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    // Color propio de la lista activa (guardado en hexadecimal); si no hay lista, el color principal del tema.
    val activeListColor = if (activeList != null) parseColor(activeList.colorHex, MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.primary

    // Scaffold: estructura base de la pantalla (barra superior, botones flotantes y contenido).
    Scaffold(
        // Barra superior con el color de la lista activa.
        topBar = {
            TopAppBar(
                // Título: nombre de la lista y, debajo, si es propia o quién la ha compartido.
                title = {
                    Column {
                        Text(
                            text = activeList?.name ?: "CompraLista",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        if (activeList != null) {
                            Text(
                                text = if (activeList.ownerId == activeUser?.id) "La meva llista" else "Compartida per ${activeList.ownerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = activeListColor
                ),
                actions = {
                    // Avatar con la inicial del usuario activo: al pulsarlo se abre el selector de usuario.
                    IconButton(onClick = { showUserProfileDialog = true }) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeUser?.name?.take(1) ?: "U",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Menú de los tres puntos con las acciones sobre listas.
                    Box {
                        IconButton(onClick = { showMenuOverflow = !showMenuOverflow }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Més opcions",
                                tint = Color.White
                            )
                        }

                        DropdownMenu(
                            expanded = showMenuOverflow,
                            onDismissRequest = { showMenuOverflow = false }
                        ) {
                            // Cada opción cierra el menú y abre su diálogo correspondiente.
                            DropdownMenuItem(
                                text = { Text("Nova Llista (+)") },
                                leadingIcon = { Icon(Icons.Default.Add, null) },
                                onClick = {
                                    showMenuOverflow = false
                                    showCreateListDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Unir-se amb Codi (🔑)") },
                                leadingIcon = { Icon(Icons.Default.Key, null) },
                                onClick = {
                                    showMenuOverflow = false
                                    showJoinListDialog = true
                                }
                            )
                            // Compartir y eliminar solo tienen sentido si hay una lista activa.
                            if (activeList != null) {
                                DropdownMenuItem(
                                    text = { Text("Compartir Llista (📋)") },
                                    leadingIcon = { Icon(Icons.Default.Share, null) },
                                    onClick = {
                                        showMenuOverflow = false
                                        showShareListDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Eliminar aquesta Llista") },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        showMenuOverflow = false
                                        // Borra la lista en segundo plano y vuelve a mostrar la primera disponible.
                                        scope.launch {
                                            repository.deleteList(activeList)
                                            selectedListId = null
                                            Toast.makeText(context, "Llista eliminada.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        // Botones flotantes (abajo a la derecha). Solo aparecen si hay lista y al menos una categoría,
        // porque todo producto debe pertenecer a una categoría.
        floatingActionButton = {
            if (activeList != null && categories.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Botón "Catàleg": abre la hoja de añadido rápido desde el catálogo.
                    FloatingActionButton(
                        onClick = { showQuickAddSheet = true },
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Catàleg", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Botón "Producte": abre el diálogo de nuevo producto con la primera categoría preseleccionada.
                    ExtendedFloatingActionButton(
                        text = { Text("Producte", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.Add, null) },
                        onClick = {
                            preselectedCategoryIdForProduct = categories.firstOrNull()?.id
                            editingProduct = null
                            showCreateProductDialog = true
                        },
                        containerColor = activeListColor,
                        contentColor = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        // Contenido principal. innerPadding evita que quede tapado por la barra superior.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Barra de pestañas para cambiar entre las listas del usuario (cada una con su punto de color).
            if (userLists.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = userLists.indexOf(activeList).coerceAtLeast(0),
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    userLists.forEach { list ->
                        val isSelected = list.id == activeList?.id
                        Tab(
                            selected = isSelected,
                            onClick = { selectedListId = list.id },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val dotColor = parseColor(list.colorHex, MaterialTheme.colorScheme.primary)
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(dotColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = list.name,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        )
                    }
                }
            }

            if (activeList == null) {
                // Estado vacío: el usuario no tiene ninguna lista. Ofrece crear una o unirse con un código.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Cap llista seleccionada",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Crea la teva primera llista de la compra o uneix-te a una llista compartida.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { showCreateListDialog = true }
                            ) {
                                Text(
                                    text = "+ Nova Llista",
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.clickable { showJoinListDialog = true }
                            ) {
                                Text(
                                    text = "🔑 Unir-se amb Codi",
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Cabecera de la lista activa: progreso, buscador y filtros por etiqueta.
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    // Texto de progreso ("X de Y completats") y porcentaje.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Progrés: $completedCount de $totalCount completats",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = activeListColor
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Barra de progreso visual con el color de la lista.
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = activeListColor,
                        trackColor = activeListColor.copy(alpha = 0.2f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Fila con el buscador de productos y el botón "+ Categoria" (abre el diálogo en modo crear).
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cercar productes...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.clickable {
                                editingCategory = null
                                showCreateCategoryDialog = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+ Categoria",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Chips de filtro por etiqueta: "Tots" quita el filtro; pulsar un chip ya activo también lo quita.
                    if (allTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedTagFilter == null,
                                    onClick = { selectedTagFilter = null },
                                    label = { Text("Tots") }
                                )
                            }
                            items(allTags) { tag ->
                                FilterChip(
                                    selected = selectedTagFilter == tag,
                                    onClick = {
                                        selectedTagFilter = if (selectedTagFilter == tag) null else tag
                                    },
                                    label = { Text("#$tag") }
                                )
                            }
                        }
                    }
                }

                // Lista de categorías y productos.
                // Si la lista aún no tiene categorías, se ofrece crear las categorías por defecto.
                if (categories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Aquesta llista encara no té categories.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = activeListColor,
                                modifier = Modifier.clickable {
                                    scope.launch {
                                        repository.createDefaultCategoriesForList(activeList.id)
                                    }
                                }
                            ) {
                                Text(
                                    text = "Crear categories per defecte",
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                } else {
                    // LazyColumn: lista con scroll que solo dibuja los elementos visibles (eficiente).
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Por cada categoría: su cabecera y debajo sus productos pendientes.
                        categories.forEach { category ->
                            val categoryProducts = pendingProducts.filter { it.categoryId == category.id }

                            // Cabecera de la categoría con botones para añadir producto, editarla o borrarla.
                            // Las "key" únicas ayudan a Compose a identificar cada elemento al actualizar la lista.
                            item(key = "cat_header_${category.id}") {
                                CategoryHeaderCard(
                                    category = category,
                                    itemCount = categoryProducts.size,
                                    onAddProduct = {
                                        preselectedCategoryIdForProduct = category.id
                                        editingProduct = null
                                        showCreateProductDialog = true
                                    },
                                    onEditCategory = {
                                        editingCategory = category
                                        showCreateCategoryDialog = true
                                    },
                                    onDeleteCategory = {
                                        scope.launch {
                                            repository.deleteCategory(category)
                                        }
                                    }
                                )
                            }

                            // Si la categoría no tiene pendientes, se muestra un aviso; si no, una tarjeta por producto
                            // (onToggleComplete lo marca/desmarca como completado).
                            if (categoryProducts.isEmpty()) {
                                item(key = "cat_empty_${category.id}") {
                                    Text(
                                        text = "Sense productes pendents",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                                    )
                                }
                            } else {
                                items(categoryProducts, key = { it.id }) { product ->
                                    ProductItemCard(
                                        product = product,
                                        onToggleComplete = {
                                            scope.launch {
                                                repository.toggleProductCompletion(product)
                                            }
                                        },
                                        onEditProduct = {
                                            editingProduct = product
                                            showCreateProductDialog = true
                                        },
                                        onDeleteProduct = {
                                            scope.launch {
                                                repository.deleteProduct(product)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Sección final con los productos completados (de todas las categorías juntas).
                        if (completedProducts.isNotEmpty()) {
                            item(key = "completed_header") {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Completats (${completedProducts.size})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            items(completedProducts, key = { "completed_${it.id}" }) { product ->
                                ProductItemCard(
                                    product = product,
                                    onToggleComplete = {
                                        scope.launch {
                                            repository.toggleProductCompletion(product)
                                        }
                                    },
                                    onEditProduct = {
                                        editingProduct = product
                                        showCreateProductDialog = true
                                    },
                                    onDeleteProduct = {
                                        scope.launch {
                                            repository.deleteProduct(product)
                                        }
                                    }
                                )
                            }
                        }

                        // Espacio extra al final para que los botones flotantes no tapen el último producto.
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }

    // Diálogos: se dibujan encima de la pantalla solo cuando su variable show... vale true.

    // Selector de usuario demo (Marc, Anna, Joan). Al elegir uno se cambia el usuario activo
    // y se resetea la lista seleccionada, ya que el nuevo usuario puede ver listas distintas.
    if (showUserProfileDialog) {
        UserProfileSwitcherDialog(
            users = users,
            currentUser = activeUser,
            onSelectUser = { selectedUser ->
                currentUser = selectedUser
                selectedListId = null
                showUserProfileDialog = false
            },
            onDismiss = { showUserProfileDialog = false }
        )
    }

    // Crear lista: al confirmar, la guarda con el usuario activo como propietario,
    // la selecciona automáticamente y muestra un mensaje de éxito.
    if (showCreateListDialog) {
        CreateEditListDialog(
            onDismiss = { showCreateListDialog = false },
            onConfirm = { name, colorHex ->
                if (activeUser != null) {
                    scope.launch {
                        val newId = repository.createList(
                            name = name,
                            ownerId = activeUser.id,
                            ownerName = activeUser.name,
                            colorHex = colorHex
                        )
                        selectedListId = newId
                        showCreateListDialog = false
                        Toast.makeText(context, "Llista '$name' creada amb èxit!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    // Unirse a una lista compartida: busca la lista por su código y añade al usuario
    // a sharedWithUserIds. Avisa con un Toast si ha funcionado o si el código no existe.
    if (showJoinListDialog) {
        JoinListDialog(
            onDismiss = { showJoinListDialog = false },
            onConfirm = { code ->
                if (activeUser != null) {
                    scope.launch {
                        val success = repository.joinListByShareCode(code, activeUser.id)
                        showJoinListDialog = false
                        if (success) {
                            Toast.makeText(context, "T'has unit a la llista compartida!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "No s'ha trobat cap llista amb el codi: $code", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        )
    }

    // Compartir lista: muestra el código de la lista activa para que otros usuarios se unan.
    if (showShareListDialog && activeList != null) {
        ShareListDialog(
            list = activeList,
            onDismiss = { showShareListDialog = false }
        )
    }

    // Crear/editar categoría. Si editingCategory tiene valor, el diálogo viene relleno y al confirmar
    // se actualiza esa categoría; si es null, se crea una nueva en la lista activa.
    if (showCreateCategoryDialog && activeList != null) {
        CreateEditCategoryDialog(
            initialName = editingCategory?.name ?: "",
            initialIconName = editingCategory?.iconName ?: "other",
            initialColorHex = editingCategory?.colorHex ?: "#FF9800",
            isEdit = editingCategory != null,
            onDismiss = {
                editingCategory = null
                showCreateCategoryDialog = false
            },
            onConfirm = { name, iconName, colorHex ->
                scope.launch {
                    val editCat = editingCategory
                    if (editCat != null) {
                        repository.updateCategory(editCat.copy(name = name, iconName = iconName, colorHex = colorHex))
                    } else {
                        repository.createCategory(activeList.id, name, iconName, colorHex)
                    }
                    editingCategory = null
                    showCreateCategoryDialog = false
                }
            }
        )
    }

    // Crear/editar producto. Igual que con las categorías: editingProduct decide si se edita o se crea.
    if (showCreateProductDialog && activeList != null) {
        CreateEditProductDialog(
            categories = categories,
            preselectedCategoryId = preselectedCategoryIdForProduct,
            initialProduct = editingProduct,
            // Sugerencia automática: SmartCategorizer propone un nombre de categoría según el producto
            // y se busca en la lista una categoría con ese nombre exacto o que lo contenga.
            onAutoSuggestCategory = { productName ->
                val suggestedCatName = SmartCategorizer.suggestCategoryName(productName) ?: return@CreateEditProductDialog null
                categories.find { it.name.equals(suggestedCatName, ignoreCase = true) }
                    ?: categories.find { it.name.contains(suggestedCatName, ignoreCase = true) }
            },
            onDismiss = {
                editingProduct = null
                showCreateProductDialog = false
            },
            onConfirm = { categoryId, name, quantity, note, tagsCsv ->
                scope.launch {
                    val editProd = editingProduct
                    if (editProd != null) {
                        repository.updateProduct(
                            editProd.copy(
                                categoryId = categoryId,
                                name = name,
                                quantity = quantity,
                                note = note,
                                tagsCsv = tagsCsv
                            )
                        )
                    } else {
                        repository.createProduct(
                            listId = activeList.id,
                            categoryId = categoryId,
                            name = name,
                            quantity = quantity,
                            note = note,
                            tagsCsv = tagsCsv,
                            addedByUserName = activeUser?.name ?: ""
                        )
                    }
                    editingProduct = null
                    showCreateProductDialog = false
                }
            }
        )
    }

    // Hoja del catálogo: añade con un toque productos predefinidos. La hoja sigue abierta
    // para poder añadir varios seguidos.
    if (showQuickAddSheet && activeList != null) {
        QuickAddCatalogSheet(
            onDismiss = { showQuickAddSheet = false },
            onAddCatalogItem = { catalogItem ->
                scope.launch {
                    // Busca la categoría por defecto del producto; si la lista no la tiene, la crea
                    // y vuelve a leer las categorías de la BD para obtener su id.
                    var targetCategory = categories.find {
                        it.name.equals(catalogItem.defaultCategoryName, ignoreCase = true)
                    }
                    if (targetCategory == null) {
                        repository.createCategory(
                            listId = activeList.id,
                            name = catalogItem.defaultCategoryName,
                            iconName = catalogItem.iconName
                        )
                        targetCategory = repository.getCategoriesForList(activeList.id).first().find {
                            it.name.equals(catalogItem.defaultCategoryName, ignoreCase = true)
                        }
                    }

                    // Si aun así no se encuentra, se usa la primera categoría como plan B.
                    val targetCatId = targetCategory?.id ?: categories.firstOrNull()?.id
                    if (targetCatId != null) {
                        repository.createProduct(
                            listId = activeList.id,
                            categoryId = targetCatId,
                            name = catalogItem.name,
                            quantity = catalogItem.defaultUnit,
                            tagsCsv = catalogItem.suggestedTag,
                            addedByUserName = activeUser?.name ?: ""
                        )
                        Toast.makeText(context, "'${catalogItem.name}' afegit!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}
