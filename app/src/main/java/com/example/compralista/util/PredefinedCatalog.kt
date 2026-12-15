package com.example.compralista.util

/*
 * PredefinedCatalog.kt: catálogo fijo de productos habituales (leche, pan, fruta...).
 * Se muestra en QuickAddCatalogSheet para que el usuario añada productos con un solo toque,
 * sin tener que escribir el nombre, la categoría ni la cantidad.
 */

/**
 * Un producto del catálogo, con valores por defecto que se copian al añadirlo a la lista.
 *
 * @param name nombre del producto que se mostrará y se guardará.
 * @param defaultCategoryName nombre de la categoría donde se colocará (se busca por nombre en la lista).
 * @param iconName clave del icono a mostrar (ver CategoryIcon), p. ej. "dairy" o "fruit".
 * @param defaultUnit cantidad sugerida, p. ej. "1 L" o "500 g".
 * @param suggestedTag etiqueta opcional (supermercado, "Urgent"...); vacía si no hay.
 */
data class CatalogItem(
    val name: String,
    val defaultCategoryName: String,
    val iconName: String,
    val defaultUnit: String,
    val suggestedTag: String = ""
)

/**
 * Catálogo estático (un `object` = una única instancia global, sin base de datos).
 * Es simplemente una lista en memoria; el buscador de QuickAddCatalogSheet la filtra
 * por nombre o por categoría. Para añadir productos nuevos basta con añadir otra línea.
 */
object PredefinedCatalog {
    // Orden de los campos: nombre, categoría, icono, cantidad por defecto, etiqueta sugerida.
    val items = listOf(
        CatalogItem("Llet Sencera", "Làctics", "dairy", "1 L", "Bonpreu"),
        CatalogItem("Formatge Maó", "Làctics", "dairy", "200 g", "Bonpreu"),
        CatalogItem("Iogurts Naturals", "Làctics", "dairy", "1 pack (4u)", "Mercadona"),
        CatalogItem("Mantega de l'Alt Urgell", "Làctics", "dairy", "250 g", "Esclat"),
        CatalogItem("Pomes Golden", "Fruita i Verdura", "fruit", "1 kg", "Bio"),
        CatalogItem("Plàtans de Canàries", "Fruita i Verdura", "fruit", "1 kg", "Bonpreu"),
        CatalogItem("Tomàquets de Penjar", "Fruita i Verdura", "fruit", "500 g", "Forn local"),
        CatalogItem("Enciam Trotadero", "Fruita i Verdura", "fruit", "1 unitat", "Urgent"),
        CatalogItem("Pa de Pagès Tallat", "Forn i Pa", "bakery", "1 unitat", "Forn local"),
        CatalogItem("Magdalenes Artesanes", "Forn i Pa", "bakery", "1 pack", "Bonpreu"),
        CatalogItem("Aigua Mineral (Pack 6)", "Begudes", "beverage", "6 L", "Mercadona"),
        CatalogItem("Cafè en Gra / Mòlt", "Begudes", "beverage", "250 g", "Mercadona"),
        CatalogItem("Suc de Taronges Naturals", "Begudes", "beverage", "1 L", "Bonpreu"),
        CatalogItem("Cerveses Artesanes", "Begudes", "beverage", "6 unitats", "Esclat"),
        CatalogItem("Pit de Pollastre", "Carn i Peix", "meat", "500 g", "Bonpreu"),
        CatalogItem("Hamburgueses de Vedella", "Carn i Peix", "meat", "4 unitats", "Mercadona"),
        CatalogItem("Filet de Salmó Fresc", "Carn i Peix", "meat", "300 g", "Urgent"),
        CatalogItem("Detergent Líquid Roba", "Neteja i Llar", "cleaning", "1 ampolla", "Mercadona"),
        CatalogItem("Paper Higiènic (Pack 12)", "Neteja i Llar", "cleaning", "1 pack", "Lidl"),
        CatalogItem("Oli d'Oliva Verge Extra", "Llegums i Cistella", "other", "1 L", "Bonpreu"),
        CatalogItem("Arròs de l'Ebre", "Llegums i Cistella", "other", "1 kg", "Bio"),
        CatalogItem("Pasta Macarrons", "Llegums i Cistella", "other", "500 g", "Mercadona")
    )
}
