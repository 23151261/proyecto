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
    const val INICIO = "inicio"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Rutas.SPLASH) {
        composable(Rutas.SPLASH) { SplashScreen(navController) }

        // Temporales: los vamos reemplazando por las pantallas reales
        composable(Rutas.BIENVENIDA) { Text("Bienvenida") }
        composable(Rutas.LOGIN) { Text("Login") }
        composable(Rutas.REGISTRO) { Text("Registro") }
        composable(Rutas.RECUPERAR) { Text("Recuperar contraseña") }
        composable(Rutas.INICIO) { Text("Inicio (lo hace otro compañero)") }
    }
}