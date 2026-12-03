package com.example.segundoparcialprogramaciontres.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.segundoparcialprogramaciontres.domain.model.Moneda
import com.example.segundoparcialprogramaciontres.ui.screens.CatalogoScreen
import com.example.segundoparcialprogramaciontres.ui.screens.DetalleProductoScreen
import com.example.segundoparcialprogramaciontres.ui.screens.FavoritosScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "catalogo") {
        composable("catalogo") {
            CatalogoScreen(
                onProductoClick = { id -> navController.navigate("detalle/$id") },
                onFavoritosClick = { moneda -> navController.navigate("favoritos/${moneda.name}") }
            )
        }
        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            DetalleProductoScreen(
                id = entrada.arguments?.getInt("id") ?: 0,
                onVolver = { navController.navigateUp() }
            )
        }
        composable(
            route = "favoritos/{moneda}",
            arguments = listOf(navArgument("moneda") { type = NavType.StringType })
        ) { entrada ->
            val moneda = entrada.arguments?.getString("moneda")
                ?.let { nombre -> Moneda.entries.firstOrNull { it.name == nombre } }
                ?: Moneda.USD
            FavoritosScreen(
                monedaInicial = moneda,
                onProductoClick = { id -> navController.navigate("detalle/$id") },
                onVolver = { navController.navigateUp() }
            )
        }
    }
}
