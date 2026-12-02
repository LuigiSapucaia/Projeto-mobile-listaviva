package br.edu.unasp.listaviva.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.edu.unasp.listaviva.presentation.auth.AuthEvent
import br.edu.unasp.listaviva.presentation.auth.AuthViewModel
import br.edu.unasp.listaviva.presentation.auth.LoginScreen
import br.edu.unasp.listaviva.presentation.auth.RegisterScreen
import br.edu.unasp.listaviva.presentation.categories.CategoriesScreen
import br.edu.unasp.listaviva.presentation.categories.CategoriesViewModel
import br.edu.unasp.listaviva.presentation.items.ItemsScreen
import br.edu.unasp.listaviva.presentation.items.ItemsViewModel
import br.edu.unasp.listaviva.presentation.lists.ListFormScreen
import br.edu.unasp.listaviva.presentation.lists.ListFormViewModel
import br.edu.unasp.listaviva.presentation.lists.ListsScreen
import br.edu.unasp.listaviva.presentation.lists.ListsViewModel
import br.edu.unasp.listaviva.presentation.onboarding.OnboardingEvent
import br.edu.unasp.listaviva.presentation.onboarding.OnboardingScreen
import br.edu.unasp.listaviva.presentation.onboarding.OnboardingViewModel
import br.edu.unasp.listaviva.presentation.profile.ProfileEditScreen
import br.edu.unasp.listaviva.presentation.profile.ProfileScreen
import br.edu.unasp.listaviva.presentation.profile.ProfileViewModel
import br.edu.unasp.listaviva.presentation.profile.SettingsScreen
import br.edu.unasp.listaviva.presentation.splash.SPLASH_LOADING_MILLIS
import br.edu.unasp.listaviva.presentation.splash.SPLASH_REVEAL_MILLIS
import br.edu.unasp.listaviva.presentation.splash.SplashDestination
import br.edu.unasp.listaviva.presentation.splash.SplashScreen
import br.edu.unasp.listaviva.presentation.splash.SplashViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay

private const val MIN_SPLASH_MILLIS = (SPLASH_LOADING_MILLIS + SPLASH_REVEAL_MILLIS).toLong()
@Composable
fun ListaVivaNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Route.Splash) {

        composable<Route.Splash> {
            val viewModel: SplashViewModel = koinViewModel()
            val destination by viewModel.destination.collectAsState()
            val splashStartedAt = remember { System.currentTimeMillis() }

            LaunchedEffect(destination) {
                val route = when (destination) {
                    SplashDestination.Loading -> return@LaunchedEffect
                    SplashDestination.Login -> Route.Login
                    SplashDestination.Onboarding -> Route.Onboarding
                    SplashDestination.Lists -> Route.Lists
                }
                val elapsed = System.currentTimeMillis() - splashStartedAt
                if (elapsed < MIN_SPLASH_MILLIS) delay(MIN_SPLASH_MILLIS - elapsed)
                navController.navigate(route) {
                    popUpTo(Route.Splash) { inclusive = true }
                }
            }
            SplashScreen()
        }

        composable<Route.Login> {
            val viewModel: AuthViewModel = koinViewModel()
            LaunchedEffect(Unit) {
                viewModel.events.collect { event ->
                    if (event is AuthEvent.AuthenticatedSuccessfully) {
                        navController.navigate(Route.Splash) { popUpTo(0) { inclusive = true } }
                    }
                }
            }
            LoginScreen(viewModel, onNavigateToRegister = { navController.navigate(Route.Register) })
        }

        composable<Route.Register> {
            val viewModel: AuthViewModel = koinViewModel()
            LaunchedEffect(Unit) {
                viewModel.events.collect { event ->
                    if (event is AuthEvent.AuthenticatedSuccessfully) {
                        navController.navigate(Route.Splash) { popUpTo(0) { inclusive = true } }
                    }
                }
            }
            RegisterScreen(viewModel, onNavigateBack = { navController.popBackStack() })
        }

        composable<Route.Onboarding> {
            val viewModel: OnboardingViewModel = koinViewModel()
            LaunchedEffect(Unit) {
                viewModel.events.collect { event ->
                    if (event is OnboardingEvent.Finished) {
                        navController.navigate(Route.Lists) { popUpTo(0) { inclusive = true } }
                    }
                }
            }
            OnboardingScreen(viewModel)
        }

        composable<Route.Lists> {
            MainScaffold(navController) { padding ->
                val viewModel: ListsViewModel = koinViewModel()
                ListsScreen(
                    viewModel = viewModel, padding = padding,
                    onCreateList = { navController.navigate(Route.ListForm()) },
                    onEditList = { list -> navController.navigate(Route.ListForm(list.id)) },
                    onOpenList = { list -> navController.navigate(Route.ListItems(list.id, list.typeId)) },
                    onOpenSettings = { navController.navigate(Route.Settings) }
                )
            }
        }

        composable<Route.ListForm> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ListForm>()
            val viewModel: ListFormViewModel = koinViewModel()
            LaunchedEffect(Unit) {
                viewModel.events.collect { navController.popBackStack() }
            }
            ListFormScreen(viewModel)
        }

        composable<Route.ListItems> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ListItems>()
            ListScaffold(
                navController = navController, listId = route.listId, typeId = route.typeId,
                onBack = { navController.popBackStack(Route.Lists, inclusive = false) }
            ) { padding ->
                val viewModel: ItemsViewModel = koinViewModel(
                    parameters = { parametersOf(route.listId, route.typeId) }
                )
                ItemsScreen(
                    viewModel = viewModel, padding = padding,
                    onListNotFound = { navController.popBackStack(Route.Lists, inclusive = false) }
                )
            }
        }

        composable<Route.ListCategories> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ListCategories>()
            ListScaffold(
                navController = navController, listId = route.listId, typeId = route.typeId,
                onBack = { navController.popBackStack(Route.Lists, inclusive = false) }
            ) { padding ->
                val viewModel: CategoriesViewModel = koinViewModel(
                    parameters = { parametersOf(route.listId) }
                )
                CategoriesScreen(
                    viewModel = viewModel, padding = padding,
                    onListNotFound = { navController.popBackStack(Route.Lists, inclusive = false) }
                )
            }
        }

        composable<Route.Profile> {
            MainScaffold(navController) { padding ->
                val viewModel: ProfileViewModel = koinViewModel()
                ProfileScreen(
                    viewModel = viewModel, padding = padding,
                    onEditProfile = { navController.navigate(Route.ProfileEdit) },
                    onOpenSettings = { navController.navigate(Route.Settings) }
                )
            }
        }

        composable<Route.ProfileEdit> {
            val viewModel: ProfileViewModel = koinViewModel()
            ProfileEditScreen(viewModel, onSaved = { navController.popBackStack() })
        }

        composable<Route.Settings> {
            val viewModel: ProfileViewModel = koinViewModel()
            SettingsScreen(
                viewModel = viewModel,
                onSignedOut = { navController.navigate(Route.Login) { popUpTo(0) { inclusive = true } } }
            )
        }
    }
}
