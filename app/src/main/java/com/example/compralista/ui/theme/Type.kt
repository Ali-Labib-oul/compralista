package com.example.compralista.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Type.kt: estilos de texto (tipografía) de la app.
 * Se pasan a MaterialTheme en Theme.kt y se usan con MaterialTheme.typography.xxx
 * (por ejemplo titleMedium, bodySmall...) en todas las pantallas.
 */

// Conjunto inicial de estilos de tipografía Material. Solo se personaliza bodyLarge;
// el resto de estilos usan los valores por defecto de Material 3.
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Otros estilos de texto por defecto que se podrían sobrescribir (código de ejemplo desactivado)
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)