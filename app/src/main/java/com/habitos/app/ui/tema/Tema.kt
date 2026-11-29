package com.habitos.app.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Branco, preto e rosa: o rosa é o único acento, o resto é neutro.
private val Rosa = Color(0xFFE6187A)
private val RosaClaro = Color(0xFFFFD6E7)
private val RosaSuave = Color(0xFFFF8FBC)
private val Preto = Color(0xFF0B0B0C)
private val Branco = Color(0xFFFFFFFF)

private val esquemaClaro = lightColorScheme(
    primary = Rosa,
    onPrimary = Branco,
    primaryContainer = RosaClaro,
    onPrimaryContainer = Color(0xFF3D0020),
    secondary = Preto,
    onSecondary = Branco,
    background = Branco,
    onBackground = Preto,
    surface = Branco,
    onSurface = Preto,
    surfaceVariant = Color(0xFFF1F1F3),
    onSurfaceVariant = Color(0xFF6A6A70),
    outline = Color(0xFFD9D9DE),
    outlineVariant = Color(0xFFE8E8EC),
    error = Color(0xFFB3123F),
    onError = Branco,
    errorContainer = Color(0xFFFFE1EB),
    onErrorContainer = Color(0xFF4A0019),
)

private val esquemaEscuro = darkColorScheme(
    primary = RosaSuave,
    onPrimary = Color(0xFF3D0020),
    primaryContainer = Color(0xFF8C0E49),
    onPrimaryContainer = RosaClaro,
    secondary = Branco,
    onSecondary = Preto,
    background = Color(0xFF000000),
    onBackground = Color(0xFFF4F4F6),
    surface = Color(0xFF131316),
    onSurface = Color(0xFFF4F4F6),
    surfaceVariant = Color(0xFF26262B),
    onSurfaceVariant = Color(0xFFA2A2AA),
    outline = Color(0xFF3A3A41),
    outlineVariant = Color(0xFF2A2A30),
    error = Color(0xFFFF8FAE),
    onError = Color(0xFF4A0019),
    errorContainer = Color(0xFF6B0C33),
    onErrorContainer = Color(0xFFFFD6E2),
)

/**
 * Cores que o usuário escolhe por hábito: tons de rosa e neutros, para nenhum
 * hábito destoar da identidade do app.
 */
val CoresHabito = listOf(
    0xFFE6187A.toInt(), // rosa
    0xFFFF5CA0.toInt(), // rosa claro
    0xFFB3123F.toInt(), // rosa escuro
    0xFFC2185B.toInt(), // framboesa
    0xFF8E24AA.toInt(), // magenta
    0xFF0B0B0C.toInt(), // preto
    0xFF4A4A52.toInt(), // grafite
    0xFF9A9AA3.toInt(), // cinza
)

@Composable
fun TemaHabitos(
    escuro: Boolean = isSystemInDarkTheme(),
    conteudo: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (escuro) esquemaEscuro else esquemaClaro,
        content = conteudo,
    )
}
