package br.edu.unasp.listaviva.presentation.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Testa a NAVEGAÇÃO em si (para onde vai cada botão), não a UI visual das telas. */
@RunWith(AndroidJUnit4::class)
class RouteNavigationTest {

    @get:Rule val composeRule = createComposeRule()

    @Test
    fun abrir_uma_lista_navega_para_ListItems_com_o_id_e_o_tipo_corretos() {
        lateinit var navController: TestNavHostController

        composeRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            NavHost(navController, startDestination = Route.Lists) {
                composable<Route.Lists> { }
                composable<Route.ListItems> { }
            }
        }

        composeRule.runOnIdle {
            navController.navigate(Route.ListItems(listId = 42L, typeId = "mercado"))
        }

        composeRule.runOnIdle {
            val current = navController.currentBackStackEntry!!.toRoute<Route.ListItems>()
            assertEquals(42L, current.listId)
            assertEquals("mercado", current.typeId)
        }
    }

    @Test
    fun trocar_de_aba_dentro_da_lista_nao_empilha_historico() {
        lateinit var navController: TestNavHostController

        composeRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            NavHost(navController, startDestination = Route.ListItems(1, "mercado")) {
                composable<Route.ListItems> { }
                composable<Route.ListCategories> { }
            }
        }

        composeRule.runOnIdle {
            navController.navigate(Route.ListCategories(1, "mercado")) {
                popUpTo(navController.currentDestination!!.id) { inclusive = true }
                launchSingleTop = true
            }
        }

        composeRule.runOnIdle {
            assertEquals(1, navController.currentBackStack.value.count { it.destination.route != null })
        }
    }
}
