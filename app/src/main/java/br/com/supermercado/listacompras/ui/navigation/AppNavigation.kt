package br.com.supermercado.listacompras.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.supermercado.listacompras.ui.ListDetailsScreen
import br.com.supermercado.listacompras.ui.ShoppingListsScreen

// Objeto para guardar as rotas como constantes, evitando erros de digitação.
object AppRoutes {
    const val SHOPPING_LISTS_SCREEN = "shopping_lists_screen"
    const val LIST_DETAILS_SCREEN = "list_details_screen/{listId}"

    fun buildListDetailsRoute(listId: Int) = "list_details_screen/$listId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SHOPPING_LISTS_SCREEN
    ) {
        // Rota para a tela principal que exibe todas as listas de compras
        composable(route = AppRoutes.SHOPPING_LISTS_SCREEN) {
            ShoppingListsScreen(
                onNavigateToDetails = { listId ->
                    navController.navigate(AppRoutes.buildListDetailsRoute(listId))
                }
            )
        }

        // Rota para a tela de detalhes de uma lista específica
        composable(
            route = AppRoutes.LIST_DETAILS_SCREEN,
            arguments = listOf(navArgument("listId") {
                type = NavType.IntType
            })
        ) { backStackEntry ->
            // Extrai o listId dos argumentos da navegação.
            val listId = backStackEntry.arguments?.getInt("listId") ?: -1

            ListDetailsScreen(
                listId = listId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                canNavigateBack = navController.previousBackStackEntry != null,
            )
        }
    }
}