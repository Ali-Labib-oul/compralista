package com.example.compralista.data.remote

import android.util.Log
import androidx.room.withTransaction
import com.example.compralista.data.AppDatabase
import com.example.compralista.data.entity.CategoryEntity
import com.example.compralista.data.entity.ProductEntity
import com.example.compralista.data.entity.ShoppingListEntity
import com.example.compralista.data.entity.UserEntity
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine

/**
 * Mantiene sincronizadas la base de datos local (Room) y la de la nube (Cloud Firestore).
 * Es lo que permite compartir una lista entre varios móviles.
 *
 * - La pantalla siempre lee de Room.
 * - Cada cambio local también se escribe en Firestore (si no hay internet, Firestore lo guarda
 *   en cola y lo sube cuando vuelve la conexión).
 * - Los cambios hechos desde otros móviles llegan en tiempo real y se copian a Room.
 *
 * En Firestore hay 4 colecciones (users, lists, categories, products), una por cada tabla.
 * Si la app se compila sin google-services.json, todo esto se desactiva y la app funciona solo en local.
 */
class FirebaseSync(private val db: AppDatabase) {

    // Es null si la app se compiló sin google-services.json: entonces no se sincroniza nada.
    private val firestore: FirebaseFirestore? = runCatching { FirebaseFirestore.getInstance() }
        .onFailure { Log.w(TAG, "Firebase no configurat, només dades locals", it) }
        .getOrNull()
    private val users get() = firestore!!.collection("users")
    private val lists get() = firestore!!.collection("lists")
    private val categories get() = firestore!!.collection("categories")
    private val products get() = firestore!!.collection("products")

    // region Local -> Firestore (subir cambios)

    // Cada save* crea o sobrescribe documentos en Firestore usando el mismo id que en Room.

    fun saveUsers(items: List<UserEntity>) = batch {
        items.forEach { set(users.document(it.id), it.toMap()) }
    }

    fun saveLists(items: List<ShoppingListEntity>) = batch {
        items.forEach { set(lists.document(it.id), it.toMap()) }
    }

    fun saveCategories(items: List<CategoryEntity>) = batch {
        items.forEach { set(categories.document(it.id), it.toMap()) }
    }

    fun saveProducts(items: List<ProductEntity>) = batch {
        items.forEach { set(products.document(it.id), it.toMap()) }
    }

    /** Borra de Firestore las listas, categorías y productos indicados. */
    fun delete(
        listIds: List<String> = emptyList(),
        categoryIds: List<String> = emptyList(),
        productIds: List<String> = emptyList()
    ) = batch {
        listIds.forEach { delete(lists.document(it)) }
        categoryIds.forEach { delete(categories.document(it)) }
        productIds.forEach { delete(products.document(it)) }
    }

    /** Agrupa varias escrituras en un solo envío a Firestore (se aplican todas o ninguna). */
    private fun batch(block: WriteBatch.() -> Unit) {
        val firestore = firestore ?: return
        firestore.batch().apply(block).commit()
            .addOnFailureListener { Log.e(TAG, "Error escrivint a Firestore", it) }
    }

    // endregion

    // region Firestore -> Local (recibir cambios)

    /**
     * Escucha las 4 colecciones de Firestore y copia cada cambio a Room.
     * No termina nunca: se para cuando se cierra la pantalla que la llamó.
     */
    suspend fun listen() {
        if (firestore == null) return
        combine(
            users.snapshots(),
            lists.snapshots(),
            categories.snapshots(),
            products.snapshots()
        ) { u, l, c, p -> RemoteState(u, l, c, p) }
            .collect { applyRemote(it) }
    }

    /** Aplica en Room el estado que ha llegado de Firestore. */
    private suspend fun applyRemote(state: RemoteState) {
        // true si los datos vienen realmente del servidor y no de la caché sin conexión
        val fromServer = !state.users.metadata.isFromCache && !state.lists.metadata.isFromCache &&
            !state.categories.metadata.isFromCache && !state.products.metadata.isFromCache

        // Primera vez con un proyecto de Firebase vacío: subimos los datos locales
        // en lugar de borrarlos.
        if (fromServer && state.users.isEmpty && db.userDao().getAllIds().isNotEmpty()) {
            uploadAllLocalData()
            return
        }

        // Convertimos los documentos a entidades. Descartamos categorías/productos
        // cuya lista o categoría ya no existe, para no romper las claves foráneas.
        val remoteUsers = state.users.documents.mapNotNull { it.toUser() }
        val remoteLists = state.lists.documents.mapNotNull { it.toShoppingList() }
        val listIds = remoteLists.map { it.id }.toSet()
        val remoteCategories = state.categories.documents.mapNotNull { it.toCategory() }
            .filter { it.listId in listIds }
        val categoryIds = remoteCategories.map { it.id }.toSet()
        val remoteProducts = state.products.documents.mapNotNull { it.toProduct() }
            .filter { it.listId in listIds && it.categoryId in categoryIds }

        // Todo en una transacción: o se aplica entero o nada.
        db.withTransaction {
            // Primero los "padres" y luego los "hijos", para que las claves foráneas sean válidas.
            db.userDao().upsertUsers(remoteUsers)
            db.listDao().upsertLists(remoteLists)
            db.categoryDao().upsertCategories(remoteCategories)
            db.productDao().upsertProducts(remoteProducts)

            // Lo que está en local pero ya no en el servidor es que otro móvil lo borró: lo borramos aquí.
            // Solo se hace con datos reales del servidor, no con la caché sin conexión.
            if (fromServer) {
                db.productDao().deleteByIds(db.productDao().getAllIds() - remoteProducts.map { it.id }.toSet())
                db.categoryDao().deleteByIds(db.categoryDao().getAllIds() - categoryIds)
                db.listDao().deleteByIds(db.listDao().getAllIds() - listIds)
                db.userDao().deleteByIds(db.userDao().getAllIds() - remoteUsers.map { it.id }.toSet())
            }
        }
    }

    /** Sube a Firestore todo lo que hay en Room. */
    private suspend fun uploadAllLocalData() {
        saveUsers(db.userDao().getAllUsersDirect())
        saveLists(db.listDao().getAllListsDirect())
        saveCategories(db.categoryDao().getAllCategoriesDirect())
        saveProducts(db.productDao().getAllProductsDirect())
    }

    /** La última foto recibida de las 4 colecciones de Firestore. */
    private data class RemoteState(
        val users: QuerySnapshot,
        val lists: QuerySnapshot,
        val categories: QuerySnapshot,
        val products: QuerySnapshot
    )

    /** Convierte el listener de Firestore en un Flow: emite el contenido de la colección cada vez que cambia. */
    private fun CollectionReference.snapshots(): Flow<QuerySnapshot> = callbackFlow {
        val registration = addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Error escoltant ${this@snapshots.path}", error)
                return@addSnapshotListener
            }
            if (snapshot != null) trySend(snapshot)
        }
        awaitClose { registration.remove() }
    }

    // endregion

    // region Conversión entre entidades de Room y documentos de Firestore
    // toMap(): entidad -> documento.  toXxx(): documento -> entidad (null si le falta algo obligatorio).

    private fun UserEntity.toMap() = mapOf(
        "name" to name,
        "email" to email,
        "avatarColorHex" to avatarColorHex
    )

    private fun ShoppingListEntity.toMap() = mapOf(
        "name" to name,
        "ownerId" to ownerId,
        "ownerName" to ownerName,
        "shareCode" to shareCode,
        "sharedWithUserIds" to sharedWithUserIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        "colorHex" to colorHex,
        "createdAt" to createdAt
    )

    private fun CategoryEntity.toMap() = mapOf(
        "listId" to listId,
        "name" to name,
        "iconName" to iconName,
        "colorHex" to colorHex,
        "sortOrder" to sortOrder
    )

    private fun ProductEntity.toMap() = mapOf(
        "listId" to listId,
        "categoryId" to categoryId,
        "name" to name,
        "isCompleted" to isCompleted,
        "quantity" to quantity,
        "note" to note,
        "tags" to tagList,
        "addedByUserName" to addedByUserName,
        "createdAt" to createdAt
    )

    private fun DocumentSnapshot.toUser(): UserEntity? = runCatching {
        UserEntity(
            id = id,
            name = getString("name") ?: return null,
            email = getString("email").orEmpty(),
            avatarColorHex = getString("avatarColorHex") ?: "#3F51B5"
        )
    }.getOrNull()

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toShoppingList(): ShoppingListEntity? = runCatching {
        ShoppingListEntity(
            id = id,
            name = getString("name") ?: return null,
            ownerId = getString("ownerId").orEmpty(),
            ownerName = getString("ownerName").orEmpty(),
            shareCode = getString("shareCode").orEmpty(),
            sharedWithUserIdsCsv = (get("sharedWithUserIds") as? List<String>).orEmpty().joinToString(","),
            colorHex = getString("colorHex") ?: "#3F51B5",
            createdAt = getLong("createdAt") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toCategory(): CategoryEntity? = runCatching {
        CategoryEntity(
            id = id,
            listId = getString("listId") ?: return null,
            name = getString("name") ?: return null,
            iconName = getString("iconName") ?: "other",
            colorHex = getString("colorHex") ?: "#FF9800",
            sortOrder = getLong("sortOrder")?.toInt() ?: 0
        )
    }.getOrNull()

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toProduct(): ProductEntity? = runCatching {
        ProductEntity(
            id = id,
            listId = getString("listId") ?: return null,
            categoryId = getString("categoryId") ?: return null,
            name = getString("name") ?: return null,
            isCompleted = getBoolean("isCompleted") ?: false,
            quantity = getString("quantity") ?: "1",
            note = getString("note").orEmpty(),
            tagsCsv = (get("tags") as? List<String>).orEmpty().joinToString(","),
            addedByUserName = getString("addedByUserName").orEmpty(),
            createdAt = getLong("createdAt") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    // endregion

    private companion object {
        const val TAG = "FirebaseSync"
    }
}
