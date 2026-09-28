package br.edu.unasp.listaviva.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

/** Barra "Listas | Perfil" (Fase 3 §12). Envolve Route.Lists e Route.Profile. */
@Composable
fun MainScaffold(
    navController: NavController,
    content: @Composable (PaddingValues) -> Unit
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute.isRoute<Route.Lists>(),
                    onClick = { navController.navigateAsMainTab(Route.Lists) },
                    icon = { Icon(Icons.Filled.List, contentDescription = null) },
                    label = { Text("Listas") }
                )
                NavigationBarItem(
                    selected = currentRoute.isRoute<Route.Profile>(),
                    onClick = { navController.navigateAsMainTab(Route.Profile) },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { padding -> content(padding) }
}

/** Troca entre abas de nível principal preservando o estado de cada uma. */
private fun NavController.navigateAsMainTab(route: Route) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
