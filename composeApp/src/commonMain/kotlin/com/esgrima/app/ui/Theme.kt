package com.esgrima.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta de colores para esgrima - elegante, oscura con dorado
val EsgrimaPrimary = Color(0xFF1A237E)       // Azul marino profundo
val EsgrimaSecondary = Color(0xFFD4AF37)     // Dorado
val EsgrimaBackground = Color(0xFFF5F5F5)
val EsgrimaSurface = Color(0xFFFFFFFF)
val EsgrimaOnPrimary = Color(0xFFFFFFFF)
val EsgrimaError = Color(0xFFB71C1C)
val EsgrimaEspada = Color(0xFF37474F)        // Gris acero
val EsgrimaFlorete = Color(0xFF1565C0)       // Azul
val EsgrimaSable = Color(0xFFBF360C)         // Rojo/naranja

private val LightColors = lightColorScheme(
    primary = EsgrimaPrimary,
    secondary = EsgrimaSecondary,
    background = EsgrimaBackground,
    surface = EsgrimaSurface,
    onPrimary = EsgrimaOnPrimary,
    error = EsgrimaError
)

@Composable
fun EsgrimaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}

fun modalidadColor(modalidad: String): Color = when (modalidad.lowercase()) {
    "espada" -> EsgrimaEspada
    "florete" -> EsgrimaFlorete
    "sable" -> EsgrimaSable
    else -> EsgrimaPrimary
}
