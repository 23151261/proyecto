package com.example.proyecto

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Rutas {
    const val SPLASH = "splash"
    const val BIENVENIDA = "bienvenida"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val TERMINOS = "terminos"
    const val INICIO = "inicio"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Rutas.SPLASH) {
        composable(Rutas.SPLASH) { SplashScreen(navController) }
        composable(Rutas.BIENVENIDA) { BienvenidaScreen(navController) }
        composable(Rutas.LOGIN) { LoginScreen(navController) }
        composable(Rutas.REGISTRO) { RegistroScreen(navController) }
        composable(Rutas.RECUPERAR) { RecuperarScreen(navController) }
        composable(Rutas.TERMINOS) { TerminosScreen(navController) }

        // Temporal: lo reemplaza otro compañero
        composable(Rutas.INICIO) { Text("Inicio (lo hace otro compañero)") }
    }
}