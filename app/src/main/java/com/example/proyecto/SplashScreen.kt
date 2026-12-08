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
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

private const val DURACION_SPLASH_LOGUEADO_MS = 900L
private const val DURACION_SPLASH_LOGIN_MS = 1800L

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser != null) {
            delay(DURACION_SPLASH_LOGUEADO_MS)
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUser.uid)
                .get()
                .addOnSuccessListener { documento ->
                    val destino = when (documento.getString("rol")) {
                        "autoridad" -> Rutas.AUTORIDAD
                        "ciudadano" -> Rutas.INICIO
                        else -> null
                    }
                    if (destino == null) {
                        auth.signOut()
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(Rutas.SPLASH) { inclusive = true }
                        }
                    } else {
                        navController.navigate(destino) {
                            popUpTo(Rutas.SPLASH) { inclusive = true }
                        }
                    }
                }
                .addOnFailureListener {
                    auth.signOut()
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.SPLASH) { inclusive = true }
                    }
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
