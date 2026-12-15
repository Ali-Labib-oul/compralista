package com.example.compralista.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/*
 * Theme.kt: define el tema visual de la app (colores + tipografía).
 * CompraListaTheme envuelve toda la interfaz para que cualquier componente pueda
 * usar MaterialTheme.colorScheme y MaterialTheme.typography.
 */

// Esquema de colores para el modo oscuro (usa los tonos claros de Color.kt).
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

// Esquema de colores para el modo claro (usa los tonos oscuros de Color.kt).
private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Otros colores por defecto que se podrían sobrescribir (código de ejemplo desactivado)
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

/**
 * Tema principal de la app. Se aplica una sola vez en MainActivity alrededor de toda la UI.
 *
 * @param darkTheme si es true usa colores oscuros; por defecto sigue el ajuste del sistema.
 * @param dynamicColor si es true (y el móvil es Android 12+) toma los colores del fondo de pantalla.
 * @param content la interfaz que se dibujará con este tema.
 */
@Composable
fun CompraListaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // El color dinámico solo está disponible en Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    // Elige el esquema de colores: dinámico (Android 12+), oscuro o claro, en ese orden.
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Aplica colores y tipografía a todo el contenido que hay dentro.
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}