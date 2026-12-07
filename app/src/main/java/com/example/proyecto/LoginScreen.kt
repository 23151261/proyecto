package com.example.proyecto


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

private val VerdeOscuro = Color(0xFF0B3D2E)

@Composable
fun LoginScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()

    var esCiudadano by rememberSaveable { mutableStateOf(true) }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var verContrasena by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Bienvenido de nuevo", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "Inicia sesión para continuar con tu impacto ambiental.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Selector Ciudadano / Autoridad
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { esCiudadano = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (esCiudadano) VerdeOscuro else Color.LightGray,
                    contentColor = if (esCiudadano) Color.White else Color.DarkGray
                )
            ) { Text("Ciudadano") }

            Button(
                onClick = { esCiudadano = false },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!esCiudadano) VerdeOscuro else Color.LightGray,
                    contentColor = if (!esCiudadano) Color.White else Color.DarkGray
                )
            ) { Text("Autoridad") }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = if (verContrasena) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { verContrasena = !verContrasena }) {
                    Text(if (verContrasena) "Ocultar" else "Mostrar", color = VerdeOscuro)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(onClick = { navController.navigate(Rutas.RECUPERAR) }) {
            Text("¿Olvidaste tu contraseña?", color = VerdeOscuro)
        }

        if (error != null) {
            Text(error!!, color = Color.Red, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (correo.isBlank() || contrasena.isBlank()) {
                    error = "Escribe tu correo y tu contraseña"
                } else {
                    cargando = true
                    error = null
                    auth.signInWithEmailAndPassword(correo.trim(), contrasena)
                        .addOnCompleteListener { tarea ->
                            cargando = false
                            if (tarea.isSuccessful) {
                                navController.navigate(Rutas.INICIO) {
                                    popUpTo(0)
                                }
                            } else {
                                error = "Correo o contraseña incorrectos"
                            }
                        }
                }
            },
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdeOscuro)
        ) {
            if (cargando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.height(24.dp))
            } else {
                Text("ENTRAR")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = { navController.navigate(Rutas.REGISTRO) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿No tienes una cuenta? Crea una", color = VerdeOscuro)
        }
    }
}