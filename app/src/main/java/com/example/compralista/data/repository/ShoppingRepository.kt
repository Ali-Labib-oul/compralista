package com.example.compralista.data.repository

import com.example.compralista.data.AppDatabase
import com.example.compralista.data.entity.CategoryEntity
import com.example.compralista.data.entity.ProductEntity
import com.example.compralista.data.entity.ShoppingListEntity
import com.example.compralista.data.entity.UserEntity
import com.example.compralista.data.remote.FirebaseSync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Repositorio: el único punto por el que la pantalla lee y modifica datos.
 *
 * Cada operación hace dos cosas:
 *  1. La guarda en la base de datos local (Room), que es de donde lee la interfaz.
 *  2. La envía a Firebase (si está configurado) para que los demás dispositivos la reciban.
 *
 * Todas las funciones "suspend" se ejecutan en Dispatchers.IO (un hilo en segundo plano)
 * para no bloquear la pantalla mientras se accede a la base de datos.
 */
class ShoppingRepository(
    private val db: AppDatabase,
    private val firebase: FirebaseSync = FirebaseSync(db)
) {

    // --- Datos que la pantalla observa en tiempo real ---

    /** Todos los usuarios (para el selector de perfil). */
    val users: Flow<List<UserEntity>> = db.userDao().getAllUsers()

    /** Todas las listas. La pantalla se queda solo con las que el usuario actual puede ver. */
    val allLists: Flow<List<ShoppingListEntity>> = db.listDao().getAllLists()

    /** Categorías de la lista seleccionada. */
    fun getCategoriesForList(listId: String): Flow<List<CategoryEntity>> {
        return db.categoryDao().getCategoriesForList(listId)
    }

    /** Productos de la lista seleccionada. */
    fun getProductsForList(listId: String): Flow<List<ProductEntity>> {
        return db.productDao().getProductsForList(listId)
    }

    /**
     * Rellena la base de datos con datos de ejemplo la primera vez que se abre la app:
     * 3 usuarios, 2 listas compartidas entre ellos, categorías y algunos productos.
     * Si ya hay usuarios, no hace nada.
     */
    suspend fun initializeDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val existingUsers = db.userDao().getAllUsers().first()
        if (existingUsers.isNotEmpty()) return@withContext

        // Usuarios de ejemplo
        val marc = UserEntity("user_marc", "Marc Soler", "marc@example.com", "#3F51B5")
        val anna = UserEntity("user_anna", "Anna Serra", "anna@example.com", "#E91E63")
        val joan = UserEntity("user_joan", "Joan Martí", "joan@example.com", "#4CAF50")
        db.userDao().insertUsers(listOf(marc, anna, joan))

        // Listas de ejemplo: una de Marc compartida con Anna, y otra de Anna compartida con Marc y Joan
        val list1Id = "list_compra_semanal"
        val list1 = ShoppingListEntity(
            id = list1Id,
            name = "Compra Setmanal",
            ownerId = marc.id,
            ownerName = marc.name,
            shareCode = "CL-8A92B",
            sharedWithUserIdsCsv = anna.id,
            colorHex = "#3F51B5"
        )

        val list2Id = "list_sopar_amics"
        val list2 = ShoppingListEntity(
            id = list2Id,
            name = "Sopar d'Amics",
            ownerId = anna.id,
            ownerName = anna.name,
            shareCode = "CL-3B77X",
            sharedWithUserIdsCsv = "${marc.id},${joan.id}",
            colorHex = "#E91E63"
        )
        db.listDao().insertList(list1)
        db.listDao().insertList(list2)

        // Categorías de la lista 1
        val catDairy = CategoryEntity("cat_1_dairy", list1Id, "Làctics", "dairy", "#2196F3", 1)
        val catFruit = CategoryEntity("cat_1_fruit", list1Id, "Fruita i Verdura", "fruit", "#4CAF50", 2)
        val catBakery = CategoryEntity("cat_1_bakery", list1Id, "Forn i Pa", "bakery", "#FF9800", 3)
        val catBeverage = CategoryEntity("cat_1_beverage", list1Id, "Begudes", "beverage", "#00BCD4", 4)
        val catCleaning = CategoryEntity("cat_1_cleaning", list1Id, "Neteja i Llar", "cleaning", "#9C27B0", 5)
        val catOther = CategoryEntity("cat_1_other", list1Id, "Altres", "other", "#607D8B", 6)

        db.categoryDao().insertCategories(
            listOf(catDairy, catFruit, catBakery, catBeverage, catCleaning, catOther)
        )

        // Productos de la lista 1 (uno ya marcado como completado)
        val p1 = ProductEntity(
            id = "p_1",
            listId = list1Id,
            categoryId = catDairy.id,
            name = "Llet sencera",
            quantity = "2 L",
            tagsCsv = "Bonpreu",
            addedByUserName = "Marc",
            isCompleted = false
        )
        val p2 = ProductEntity(
            id = "p_2",
            listId = list1Id,
            categoryId = catDairy.id,
            name = "Iogurts naturals",
            quantity = "1 pack",
            tagsCsv = "Bonpreu",
            addedByUserName = "Marc",
            isCompleted = true
        )
        val p3 = ProductEntity(
            id = "p_3",
            listId = list1Id,
            categoryId = catFruit.id,
            name = "Pomes golden",
            quantity = "1 kg",
            tagsCsv = "Bio",
            addedByUserName = "Anna",
            isCompleted = false
        )
        val p4 = ProductEntity(
            id = "p_4",
            listId = list1Id,
            categoryId = catBakery.id,
            name = "Pa de pagès",
            quantity = "1 unitat",
            tagsCsv = "Forn local",
            addedByUserName = "Marc",
            isCompleted = false
        )
        val p5 = ProductEntity(
            id = "p_5",
            listId = list1Id,
            categoryId = catBeverage.id,
            name = "Aigua mineral",
            quantity = "1 pack (6L)",
            tagsCsv = "Mercadona",
            addedByUserName = "Anna",
            isCompleted = false
        )
        val p6 = ProductEntity(
            id = "p_6",
            listId = list1Id,
            categoryId = catCleaning.id,
            name = "Detergent roba",
            quantity = "1 ampolla",
            tagsCsv = "Mercadona,Urgent",
            addedByUserName = "Marc",
            isCompleted = false
        )
        db.productDao().insertProducts(listOf(p1, p2, p3, p4, p5, p6))

        // Categorías y productos de la lista 2 (Sopar d'Amics)
        val cat2Food = CategoryEntity("cat_2_food", list2Id, "Menjar i Picoteig", "fruit", "#E91E63", 1)
        val cat2Drinks = CategoryEntity("cat_2_drinks", list2Id, "Begudes i Refrescos", "beverage", "#9C27B0", 2)
        db.categoryDao().insertCategories(listOf(cat2Food, cat2Drinks))

        val p2_1 = ProductEntity(
            id = "p_2_1",
            listId = list2Id,
            categoryId = cat2Food.id,
            name = "Avellanes i Nous",
            quantity = "200 g",
            tagsCsv = "Bonpreu-Esclat",
            addedByUserName = "Anna",
            isCompleted = false
        )
        val p2_2 = ProductEntity(
            id = "p_2_2",
            listId = list2Id,
            categoryId = cat2Drinks.id,
            name = "Cerveses artesanes",
            quantity = "6 unitats",
            tagsCsv = "Urgent",
            addedByUserName = "Joan",
            isCompleted = false
        )
        db.productDao().insertProducts(listOf(p2_1, p2_2))
    }

    /** Copia en Room los cambios que llegan de Firebase, mientras la pantalla esté abierta. */
    suspend fun syncWithFirebase() = firebase.listen()

    // ==================== LISTAS ====================

    /**
     * Crea una lista nueva cuyo dueño es el usuario actual, con un código para compartir
     * aleatorio y las categorías por defecto. Devuelve el id de la lista creada.
     */
    suspend fun createList(
        name: String,
        ownerId: String,
        ownerName: String,
        colorHex: String = "#3F51B5"
    ): String = withContext(Dispatchers.IO) {
        val listId = "list_${UUID.randomUUID().toString().take(8)}"
        val code = "CL-${UUID.randomUUID().toString().take(5).uppercase()}"
        val list = ShoppingListEntity(
            id = listId,
            name = name.trim(),
            ownerId = ownerId,
            ownerName = ownerName,
            shareCode = code,
            colorHex = colorHex
        )
        db.listDao().insertList(list)
        firebase.saveLists(listOf(list))
        createDefaultCategoriesForList(listId)
        listId
    }

    /**
     * Da acceso a una lista ajena usando su código (p. ej. "CL-8A92B").
     * Añade el usuario a la lista de personas con acceso.
     * Devuelve false si no existe ninguna lista con ese código.
     */
    suspend fun joinListByShareCode(shareCode: String, userId: String): Boolean = withContext(Dispatchers.IO) {
        val list = db.listDao().getListByShareCode(shareCode.trim()) ?: return@withContext false
        // Si es el dueño, ya tiene acceso
        if (list.ownerId == userId) return@withContext true

        // Pasamos el texto "id1,id2" a un conjunto, añadimos el usuario y lo volvemos a guardar como texto
        val currentAccess = list.sharedWithUserIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
        if (!currentAccess.contains(userId)) {
            currentAccess.add(userId)
            val updatedList = list.copy(sharedWithUserIdsCsv = currentAccess.joinToString(","))
            db.listDao().updateList(updatedList)
            firebase.saveLists(listOf(updatedList))
        }
        true
    }

    /** Borra una lista con todas sus categorías y productos. */
    suspend fun deleteList(list: ShoppingListEntity) = withContext(Dispatchers.IO) {
        // En Room el CASCADE borra los hijos solo, pero Firestore no, así que los borramos a mano allí.
        val categoryIds = db.categoryDao().getIdsForList(list.id)
        val productIds = db.productDao().getIdsForList(list.id)
        db.listDao().deleteList(list)
        firebase.delete(listIds = listOf(list.id), categoryIds = categoryIds, productIds = productIds)
    }

    // ==================== CATEGORÍAS ====================

    /** Crea una categoría en la lista. El nombre es obligatorio (lanza error si está vacío). */
    suspend fun createCategory(
        listId: String,
        name: String,
        iconName: String = "other",
        colorHex: String = "#FF9800"
    ) = withContext(Dispatchers.IO) {
        require(name.isNotBlank()) { "El nom de la categoria no pot estar buit." }
        val category = CategoryEntity(
            id = "cat_${UUID.randomUUID().toString().take(8)}",
            listId = listId,
            name = name.trim(),
            iconName = iconName,
            colorHex = colorHex
        )
        db.categoryDao().insertCategory(category)
        firebase.saveCategories(listOf(category))
    }

    /** Guarda los cambios de una categoría (nombre, icono, color). */
    suspend fun updateCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        require(category.name.isNotBlank()) { "El nom de la categoria no pot estar buit." }
        db.categoryDao().updateCategory(category)
        firebase.saveCategories(listOf(category))
    }

    /** Borra una categoría y todos sus productos. */
    suspend fun deleteCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        val productIds = db.productDao().getIdsForCategory(category.id)
        db.categoryDao().deleteCategory(category)
        firebase.delete(categoryIds = listOf(category.id), productIds = productIds)
    }

    // ==================== PRODUCTOS ====================

    /**
     * Añade un producto a una categoría de la lista. El nombre es obligatorio;
     * si la cantidad está vacía se pone "1".
     */
    suspend fun createProduct(
        listId: String,
        categoryId: String,
        name: String,
        quantity: String = "1",
        note: String = "",
        tagsCsv: String = "",
        addedByUserName: String = ""
    ) = withContext(Dispatchers.IO) {
        require(name.isNotBlank()) { "El nom del producte no pot estar buit." }
        val product = ProductEntity(
            id = "p_${UUID.randomUUID().toString().take(8)}",
            listId = listId,
            categoryId = categoryId,
            name = name.trim(),
            quantity = if (quantity.isBlank()) "1" else quantity.trim(),
            note = note.trim(),
            tagsCsv = tagsCsv.trim(),
            addedByUserName = addedByUserName
        )
        db.productDao().insertProduct(product)
        firebase.saveProducts(listOf(product))
    }

    /** Guarda los cambios de un producto editado. */
    suspend fun updateProduct(product: ProductEntity) = withContext(Dispatchers.IO) {
        require(product.name.isNotBlank()) { "El nom del producte no pot estar buit." }
        db.productDao().updateProduct(product)
        firebase.saveProducts(listOf(product))
    }

    /** Marca o desmarca un producto como comprado. No lo borra de la lista. */
    suspend fun toggleProductCompletion(product: ProductEntity) = withContext(Dispatchers.IO) {
        val updated = product.copy(isCompleted = !product.isCompleted)
        db.productDao().updateProduct(updated)
        firebase.saveProducts(listOf(updated))
    }

    /** Elimina un producto de la lista. */
    suspend fun deleteProduct(product: ProductEntity) = withContext(Dispatchers.IO) {
        db.productDao().deleteProduct(product)
        firebase.delete(productIds = listOf(product.id))
    }

    /** Crea las 6 categorías básicas (Làctics, Fruita, Forn, Begudes, Neteja, Altres) en una lista. */
    suspend fun createDefaultCategoriesForList(listId: String) = withContext(Dispatchers.IO) {
        val defaultCategories = listOf(
            CategoryEntity("cat_${listId}_1", listId, "Làctics", "dairy", "#2196F3", 1),
            CategoryEntity("cat_${listId}_2", listId, "Fruita i Verdura", "fruit", "#4CAF50", 2),
            CategoryEntity("cat_${listId}_3", listId, "Forn i Pa", "bakery", "#FF9800", 3),
            CategoryEntity("cat_${listId}_4", listId, "Begudes", "beverage", "#00BCD4", 4),
            CategoryEntity("cat_${listId}_5", listId, "Neteja i Llar", "cleaning", "#9C27B0", 5),
            CategoryEntity("cat_${listId}_6", listId, "Altres", "other", "#607D8B", 6)
        )
        db.categoryDao().insertCategories(defaultCategories)
        firebase.saveCategories(defaultCategories)
    }
}
