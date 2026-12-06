package com.example.proyecto

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

private const val DURACION_SPLASH_MS = 4500L

@Composable
fun SplashScreen(navController: NavController) {

    LaunchedEffect(Unit) {
        delay(DURACION_SPLASH_MS)
        val destino = if (FirebaseAuth.getInstance().currentUser != null) {
            Rutas.INICIO
        } else {
            Rutas.BIENVENIDA
        }
        navController.navigate(destino) {
            popUpTo(Rutas.SPLASH) { inclusive = true }
        }
    }

    Image(
        painter = painterResource(id = R.drawable.splash_ecorescate),
        contentDescription = "EcoRescate",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}