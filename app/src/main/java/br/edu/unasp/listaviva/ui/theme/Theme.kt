package br.edu.unasp.listaviva.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ListaVivaColorScheme = lightColorScheme(
    background = Background, surface = Surface, outline = Outline,
    primary = Primary, onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer, onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary, secondaryContainer = SecondaryContainer,
    onBackground = OnBackground, onSurface = OnBackground, onSurfaceVariant = OnSurfaceVariant,
    error = ErrorColor, errorContainer = ErrorContainer
)

/**
 * Sem parâmetro de dynamicColor: o app SEMPRE usa a paleta acima, mesmo
 * em Android 12+ com Material You ativado (Fase 3, decisão 7) — preserva
 * a identidade visual do design de referência.
 */
@Composable
fun ListaVivaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ListaVivaColorScheme,
        typography = ListaVivaTypography,
        shapes = ListaVivaShapes,
        content = content
    )
}
