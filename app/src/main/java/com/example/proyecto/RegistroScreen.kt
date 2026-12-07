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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.Alignment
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
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

private val VerdeOscuro = Color(0xFF0B3D2E)

@Composable
fun RegistroScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var esCiudadano by rememberSaveable { mutableStateOf(true) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var verContrasena by rememberSaveable { mutableStateOf(false) }
    var barrio by rememberSaveable { mutableStateOf("") }
    var aceptaTerminos by rememberSaveable { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        TextButton(onClick = { navController.popBackStack() }) {
            Text("← Regresar", color = VerdeOscuro)
        }

        Text("Crea tu cuenta", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono (opcional)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña (mínimo 8 caracteres)") },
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

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = barrio,
            onValueChange = { barrio = it },
            label = { Text("Barrio de residencia") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = aceptaTerminos,
                onCheckedChange = { aceptaTerminos = it },
                colors = CheckboxDefaults.colors(checkedColor = VerdeOscuro)
            )
            Text(
                "Acepto los Términos y Condiciones y la Política de Privacidad",
                fontSize = 13.sp
            )
        }

        TextButton(onClick = { navController.navigate(Rutas.TERMINOS) }) {
            Text("Leer Términos y Condiciones", color = VerdeOscuro, fontSize = 13.sp)
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error!!, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                when {
                    nombre.isBlank() || correo.isBlank() || contrasena.isBlank() ->
                        error = "Llena nombre, correo y contraseña"
                    contrasena.length < 8 ->
                        error = "La contraseña debe tener mínimo 8 caracteres"
                    !aceptaTerminos ->
                        error = "Debes aceptar los términos y condiciones"
                    else -> {
                        cargando = true
                        error = null
                        auth.createUserWithEmailAndPassword(correo.trim(), contrasena)
                            .addOnCompleteListener { tarea ->
                                if (tarea.isSuccessful) {
                                    val user = auth.currentUser
                                    val uid = user?.uid ?: ""
                                    val profileUpdate = UserProfileChangeRequest.Builder()
                                        .setDisplayName(nombre.trim())
                                        .build()
                                    user?.updateProfile(profileUpdate)

                                    val datos = hashMapOf(
                                        "nombre" to nombre.trim(),
                                        "correo" to correo.trim(),
                                        "telefono" to telefono.trim(),
                                        "barrio" to barrio.trim(),
                                        "rol" to if (esCiudadano) "ciudadano" else "autoridad",
                                        "ecoPuntos" to 0L,
                                        "nivel" to "Nivel 1: Voluntario",
                                        "fechaRegistro" to System.currentTimeMillis()
                                    )
                                    db.collection("users").document(uid).set(datos)
                                        .addOnCompleteListener {
                                            cargando = false
                                            navController.navigate(Rutas.INICIO) {
                                                popUpTo(0)
                                            }
                                        }
                                } else {
                                    cargando = false
                                    error = if (tarea.exception is FirebaseAuthUserCollisionException) {
                                        "Ese correo ya está registrado"
                                    } else {
                                        "No se pudo crear la cuenta. Revisa tus datos e intenta de nuevo"
                                    }
                                }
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
                Text("COMPLETAR REGISTRO")
            }
        }

        TextButton(
            onClick = { navController.navigate(Rutas.LOGIN) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿Ya tienes una cuenta? Inicia sesión", color = VerdeOscuro)
        }
    }
}