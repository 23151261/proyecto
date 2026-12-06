package com.example.proyecto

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
    const val NUEVO_REPORTE = "nuevo_reporte"
    const val EVIDENCIA_REPORTE = "evidencia_reporte"
    const val UBICACION_REPORTE = "ubicacion_reporte"
    const val MAPA_LOCAL = "mapa_local"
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
        composable(Rutas.INICIO) { InicioScreen(navController) }
        composable(Rutas.NUEVO_REPORTE) { NuevoReporteScreen(navController) }
        composable(Rutas.EVIDENCIA_REPORTE) { EvidenciaReporteScreen(navController) }
        composable(Rutas.UBICACION_REPORTE) { UbicacionReporteScreen(navController) }
        composable(Rutas.MAPA_LOCAL) { MapaScreen(navController) }
    }
}