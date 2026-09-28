package br.edu.unasp.listaviva.presentation.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import kotlinx.serialization.Serializable

/**
 * As 11 rotas da Fase 3, como tipos em vez de strings. O Navigation
 * Compose serializa cada objeto automaticamente na pilha de navegação —
 * um argumento errado (tipo trocado, campo faltando) é um erro de
 * COMPILAÇÃO, não um crash em produção.
 */
sealed interface Route {
    @Serializable data object Splash : Route
    @Serializable data object Login : Route
    @Serializable data object Register : Route
    @Serializable data object Onboarding : Route

    @Serializable data object Lists : Route
    /** listId nulo = criação (S06); preenchido = edição (RN03: tipo travado). */
    @Serializable data class ListForm(val listId: Long? = null) : Route

    /** typeId viaja junto para não precisar reconsultar a lista só para montar o ViewModel. */
    @Serializable data class ListItems(val listId: Long, val typeId: String) : Route
    @Serializable data class ListCategories(val listId: Long, val typeId: String) : Route

    @Serializable data object Profile : Route
    @Serializable data object ProfileEdit : Route
    @Serializable data object Settings : Route
}

inline fun <reified T : Route> NavDestination?.isRoute(): Boolean =
    this?.hasRoute<T>() == true
