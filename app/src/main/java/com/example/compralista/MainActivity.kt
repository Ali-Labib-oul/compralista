package com.example.compralista

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.compralista.data.AppDatabase
import com.example.compralista.data.repository.ShoppingRepository
import com.example.compralista.ui.MainScreen
import com.example.compralista.ui.theme.CompraListaTheme

/**
 * Punto de entrada de la app: la única pantalla (Activity) que se abre al tocar el icono.
 *
 * Crea la base de datos y el repositorio, y muestra [MainScreen] con el tema de la app.
 * Toda la interfaz está hecha con Jetpack Compose.
 */
class MainActivity : ComponentActivity() {

    private lateinit var repository: ShoppingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app dibuja también detrás de la barra de estado y de navegación
        enableEdgeToEdge()

        // Base de datos local + repositorio (el repositorio también sincroniza con Firebase)
        val database = AppDatabase.getInstance(applicationContext)
        repository = ShoppingRepository(database)

        setContent {
            CompraListaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(repository = repository)
                }
            }
        }
    }
}
