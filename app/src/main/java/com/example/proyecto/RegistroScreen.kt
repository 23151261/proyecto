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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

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
            Text(stringResource(R.string.action_go_back), color = VerdeOscuro)
        }

        Text(stringResource(R.string.reg_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(stringResource(R.string.reg_full_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text(stringResource(R.string.login_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text(stringResource(R.string.reg_phone_optional)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text(stringResource(R.string.reg_password_min)) },
            singleLine = true,
            visualTransformation = if (verContrasena) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { verContrasena = !verContrasena }) {
                    Text(
                        if (verContrasena) stringResource(R.string.login_hide) else stringResource(R.string.login_show),
                        color = VerdeOscuro
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = barrio,
            onValueChange = { barrio = it },
            label = { Text(stringResource(R.string.reg_neighborhood)) },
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
                stringResource(R.string.reg_accept_terms),
                fontSize = 13.sp
            )
        }

        TextButton(onClick = { navController.navigate(Rutas.TERMINOS) }) {
            Text(stringResource(R.string.reg_read_terms), color = VerdeOscuro, fontSize = 13.sp)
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
                        error = context.getString(R.string.reg_err_required)
                    contrasena.length < 8 ->
                        error = context.getString(R.string.reg_err_pwd_len)
                    !aceptaTerminos ->
                        error = context.getString(R.string.reg_err_terms)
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
                                        "rol" to "ciudadano",
                                        "ecoPuntos" to 0L,
                                        "nivel" to "Nivel 1: Voluntario",
                                        "fechaRegistro" to System.currentTimeMillis()
                                    )
                                    db.collection("users").document(uid).set(datos)
                                        .addOnSuccessListener {
                                            cargando = false
                                            navController.navigate(Rutas.INICIO) {
                                                popUpTo(0)
                                            }
                                        }
                                        .addOnFailureListener {
                                            auth.signOut()
                                            cargando = false
                                            error = context.getString(R.string.reg_err_profile_save)
                                        }
                                } else {
                                    cargando = false
                                    error = if (tarea.exception is FirebaseAuthUserCollisionException) {
                                        context.getString(R.string.reg_err_email_exists)
                                    } else {
                                        context.getString(R.string.reg_err_generic)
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
                Text(stringResource(R.string.reg_submit))
            }
        }

        TextButton(
            onClick = { navController.navigate(Rutas.LOGIN) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.reg_has_account), color = VerdeOscuro)
        }
    }
}