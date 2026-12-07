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

private const val DURACION_SPLASH_LOGUEADO_MS = 900L
private const val DURACION_SPLASH_LOGIN_MS = 1800L

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            delay(DURACION_SPLASH_LOGUEADO_MS)
            navController.navigate(Rutas.INICIO) {
                popUpTo(Rutas.SPLASH) { inclusive = true }
            }
        } else {
            delay(DURACION_SPLASH_LOGIN_MS)
            navController.navigate(Rutas.LOGIN) {
                popUpTo(Rutas.SPLASH) { inclusive = true }
            }
        }
    }

    Image(
        painter = painterResource(id = R.drawable.splash_ecorescate),
        contentDescription = "EcoRescate",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}
