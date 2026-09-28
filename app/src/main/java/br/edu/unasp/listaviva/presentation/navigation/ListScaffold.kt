package br.edu.unasp.listaviva.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material3.ExperimentalMaterial3Api

/** Barra "Lista | Categorias" (S07/S09 do Figma). Envolve só as duas telas de dentro de uma lista aberta. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScaffold(
    navController: NavController,
    listId: Long,
    typeId: String,
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute.isRoute<Route.ListItems>(),
                    onClick = { navController.navigateWithinList(Route.ListItems(listId, typeId)) },
                    icon = { Icon(Icons.Filled.CheckBox, contentDescription = null) },
                    label = { Text("Lista") }
                )
                NavigationBarItem(
                    selected = currentRoute.isRoute<Route.ListCategories>(),
                    onClick = { navController.navigateWithinList(Route.ListCategories(listId, typeId)) },
                    icon = { Icon(Icons.Filled.GridView, contentDescription = null) },
                    label = { Text("Categorias") }
                )
            }
        }
    ) { padding -> content(padding) }
}

private fun NavController.navigateWithinList(route: Route) {
    navigate(route) {
        val current = currentDestination?.id ?: return@navigate
        popUpTo(current) { inclusive = true }
        launchSingleTop = true
    }
}
