package com.example.compralista.util

/*
 * SmartCategorizer.kt: "clasificación automática" de productos por palabras clave.
 * Cuando el usuario escribe el nombre de un producto, se intenta adivinar a qué
 * categoría pertenece (p. ej. "Llet" -> "Làctics") sin usar ninguna IA, solo listas de palabras.
 */

/**
 * Sugiere una categoría a partir del nombre de un producto.
 * Se usa desde el diálogo de crear producto (CreateEditProductDialog) para
 * preseleccionar la categoría y mostrar el aviso "Classificació automàtica".
 */
object SmartCategorizer {

    // Reglas: para cada nombre de categoría, una lista de palabras clave en catalán,
    // castellano e inglés. Si el nombre del producto coincide con alguna, se sugiere esa categoría.
    // Importante: el nombre de la categoría debe coincidir con el de las categorías de la lista.
    private val categoryRules = mapOf(
        "Làctics" to listOf(
            "llet", "iogurt", "iogurt", "formatge", "mantega", "crema", "nata", "mató",
            "leche", "yogur", "queso", "mantequilla", "milk", "cheese", "yogurt", "butter", "cuajada"
        ),
        "Fruita i Verdura" to listOf(
            "poma", "plàtan", "platano", "taronges", "mandarines", "llimona", "patates", "patata",
            "ceba", "tomàquets", "tomaquet", "enciam", "alvocat", "maduixes", "pina", "pinta",
            "manzana", "naranja", "cebolla", "tomate", "lechuga", "aguacate", "fresas",
            "apple", "banana", "orange", "potato", "onion", "tomato", "lettuce", "avocado", "strawberry"
        ),
        "Forn i Pa" to listOf(
            "pa", "baguette", "croissant", "magdalenes", "galetes", "pa de pagès", "torrades",
            "pan", "galletas", "magdalenas", "bread", "cookies", "biscuit", "toast"
        ),
        "Begudes" to listOf(
            "aigua", "suc", "cafè", "te", "cervesa", "cerveza", "vi", "refresc", "coca-cola",
            "fanta", "agua", "zumo", "cafe", "vino", "water", "juice", "coffee", "beer", "wine", "soda"
        ),
        "Carn i Peix" to listOf(
            "pollastre", "dindi", "porc", "truita", "salmó", "tonyina", "hamburguesa", "salsitxes",
            "lluç", "bacallà", "gambes", "pollo", "pavo", "cerdo", "salmon", "atun", "salchichas",
            "merluza", "bacalao", "chicken", "meat", "fish", "tuna", "pork", "beef", "salmon"
        ),
        "Neteja i Llar" to listOf(
            "detergent", "sabó", "saboneta", "paper higiènic", "suavitzant", "lleixiu", "xampú",
            "gel", "papel", "lejía", "champu", "soap", "shampoo", "cleaner", "toilet paper", "detergent"
        ),
        "Llegums i Cistella" to listOf(
            "arròs", "pasta", "macarrons", "espaguetis", "llenties", "cigrons", "oli", "vinagre",
            "sal", "sucre", "farina", "arroz", "lentejas", "garbanzos", "aceite", "azucar", "harina",
            "rice", "oil", "sugar", "salt", "flour"
        )
    )

    /**
     * Devuelve el nombre de la categoría sugerida para [productName], o null si no hay coincidencia.
     *
     * Cómo funciona: pasa el texto a minúsculas y recorre las categorías en orden; devuelve la
     * PRIMERA cuya lista contenga una palabra clave que aparezca dentro del nombre (o al revés,
     * que el nombre escrito sea parte de la palabra clave, útil mientras se va tecleando).
     */
    fun suggestCategoryName(productName: String): String? {
        // Sin texto no se puede sugerir nada.
        if (productName.isBlank()) return null
        // Normaliza el texto: sin espacios sobrantes y en minúsculas para comparar sin errores.
        val cleanInput = productName.trim().lowercase()

        // Busca la primera palabra clave que coincida (en cualquier dirección) y devuelve su categoría.
        for ((categoryName, keywords) in categoryRules) {
            for (keyword in keywords) {
                if (cleanInput.contains(keyword) || keyword.contains(cleanInput)) {
                    return categoryName
                }
            }
        }
        // Ninguna palabra clave coincide: el usuario elegirá la categoría a mano.
        return null
    }
}
