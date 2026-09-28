package br.edu.unasp.listaviva.ui.theme

import androidx.compose.ui.graphics.Color

// Tokens medidos/definidos na Fase 4 — único lugar do app com hex "cru".
// NOTA: valores aproximados a partir de uma imagem de referência (sem
// Figma real disponível); ajustar aqui se os valores exatos do design
// chegarem depois (Fase 20, Diário de IA, Entrada 1).
val Background = Color(0xFFFAF6EE)
val Surface = Color(0xFFFFFFFF)
val Outline = Color(0xFFE3DFD3)
val Primary = Color(0xFF2E5232)
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFDAE6D6)
val OnPrimaryContainer = Color(0xFF1B3A20)
val Secondary = Color(0xFF6B8F71)
val SecondaryContainer = Color(0xFFF3ECDD)
val OnBackground = Color(0xFF243122)
val OnSurfaceVariant = Color(0xFF6E6E63)
val ErrorColor = Color(0xFFB3261E)
val ErrorContainer = Color(0xFFF9DEDC)

/** As 8 cores de categoria (Fase 4), indexadas por CategoryEntity.colorIndex. */
val categoryColors = listOf(
    Color(0xFF4F735A), Color(0xFFBB8A42), Color(0xFF746294), Color(0xFF5A7A8C),
    Color(0xFF7A8450), Color(0xFFA9634B), Color(0xFF96677A), Color(0xFF3F6B6B)
)

/** index % 8: se o usuário criar mais de 8 categorias na mesma lista, as cores se repetem em ciclo. */
fun categoryColorFor(colorIndex: Int): Color = categoryColors[colorIndex % categoryColors.size]
