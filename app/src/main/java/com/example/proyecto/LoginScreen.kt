package com.example.proyecto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val VerdeOscuro = Color(0xFF0B3D2E)

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var esCiudadano by rememberSaveable { mutableStateOf(true) }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var verContrasena by remember { mutableStateOf(false) }
    var mantenerSesion by rememberSaveable { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val iniciarSesion: () -> Unit = {
        if (correo.isBlank() || contrasena.isBlank()) {
            error = context.getString(R.string.login_err_empty)
        } else {
            cargando = true
            error = null
            auth.signInWithEmailAndPassword(correo.trim(), contrasena)
                .addOnCompleteListener { tarea ->
                    if (tarea.isSuccessful) {
                        val uid = auth.currentUser?.uid
                        if (uid == null) {
                            auth.signOut()
                            cargando = false
                            error = context.getString(R.string.login_err_validate)
                        } else {
                            db.collection("users").document(uid).get()
                                .addOnSuccessListener { documento ->
                                    val rolReal = documento.getString("rol")
                                    val rolSolicitado = if (esCiudadano) "ciudadano" else "autoridad"
                                    cargando = false

                                    if (!documento.exists() || rolReal.isNullOrBlank()) {
                                        auth.signOut()
                                        error = context.getString(R.string.login_err_invalid_profile)
                                    } else if (rolReal != rolSolicitado) {
                                        auth.signOut()
                                        error = if (esCiudadano) {
                                            context.getString(R.string.login_err_not_citizen)
                                        } else {
                                            context.getString(R.string.login_err_not_authority)
                                        }
                                    } else {
                                        val destino = if (rolReal == "autoridad") Rutas.AUTORIDAD else Rutas.INICIO
                                        navController.navigate(destino) {
                                            popUpTo(0)
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    auth.signOut()
                                    cargando = false
                                    error = context.getString(R.string.login_err_verify_account)
                                }
                        }
                    } else {
                        cargando = false
                        error = context.getString(R.string.login_err_wrong_credentials)
                    }
                }
        }
    }

    if (!esCiudadano) {
        PortalAutoridadesLogin(
            correo = correo,
            onCorreoChange = { correo = it; error = null },
            contrasena = contrasena,
            onContrasenaChange = { contrasena = it; error = null },
            verContrasena = verContrasena,
            onToggleVerContrasena = { verContrasena = !verContrasena },
            mantenerSesion = mantenerSesion,
            onToggleMantenerSesion = { mantenerSesion = it },
            cargando = cargando,
            error = error,
            onVolverCiudadano = {
                error = null
                esCiudadano = true
            },
            onRecuperar = { navController.navigate(Rutas.RECUPERAR) },
            onIngresar = iniciarSesion
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.login_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            stringResource(R.string.login_subtitle),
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
                onClick = {
                    error = null
                    esCiudadano = true
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (esCiudadano) VerdeOscuro else Color.LightGray,
                    contentColor = if (esCiudadano) Color.White else Color.DarkGray
                )
            ) { Text(stringResource(R.string.role_citizen)) }

            Button(
                onClick = {
                    error = null
                    esCiudadano = false
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!esCiudadano) VerdeOscuro else Color.LightGray,
                    contentColor = if (!esCiudadano) Color.White else Color.DarkGray
                )
            ) { Text(stringResource(R.string.role_authority)) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text(stringResource(R.string.login_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text(stringResource(R.string.login_password)) },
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

        TextButton(onClick = { navController.navigate(Rutas.RECUPERAR) }) {
            Text(stringResource(R.string.login_forgot), color = VerdeOscuro)
        }

        if (error != null) {
            Text(error!!, color = Color.Red, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = iniciarSesion,
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdeOscuro)
        ) {
            if (cargando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.height(24.dp))
            } else {
                Text(stringResource(R.string.login_enter))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = { navController.navigate(Rutas.REGISTRO) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.login_no_account), color = VerdeOscuro)
        }
    }
}

@Composable
private fun PortalAutoridadesLogin(
    correo: String,
    onCorreoChange: (String) -> Unit,
    contrasena: String,
    onContrasenaChange: (String) -> Unit,
    verContrasena: Boolean,
    onToggleVerContrasena: () -> Unit,
    mantenerSesion: Boolean,
    onToggleMantenerSesion: (Boolean) -> Unit,
    cargando: Boolean,
    error: String?,
    onVolverCiudadano: () -> Unit,
    onRecuperar: () -> Unit,
    onIngresar: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9F8))
    ) {
        // Fondo arquitectónico con degradado suave hacia abajo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.login_eco_building),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x40FFFFFF),
                                Color(0x99F3F7F5),
                                Color(0xFFF7F9F8)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior: botón atrás + insignia de hoja
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onVolverCiudadano,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.auth_login_back_cd),
                            tint = Color(0xFF1F2937),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = VerdeOscuro,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Eco,
                            contentDescription = "EcoRescate Autoridades",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Insignia ACCESO RESTRINGIDO
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCCF2F7F4),
                border = BorderStroke(1.dp, Color(0xFFB7D6C8))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = VerdeOscuro,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.auth_login_badge),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = VerdeOscuro
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.auth_login_title),
                fontFamily = FontFamily.Serif,
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.auth_login_subtitle),
                fontSize = 14.sp,
                color = Color(0xFF374151),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 10.dp)
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Tarjeta blanca de credenciales
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.auth_login_email_label),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF4B5563)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = correo,
                        onValueChange = onCorreoChange,
                        placeholder = {
                            Text(
                                stringResource(R.string.auth_login_email_placeholder),
                                color = Color(0xFF6B7280),
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF3F4F6),
                            unfocusedContainerColor = Color(0xFFF3F4F6),
                            focusedBorderColor = VerdeOscuro,
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedTextColor = Color(0xFF111827),
                            unfocusedTextColor = Color(0xFF111827)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.auth_login_password_label),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF4B5563)
                        )
                        Text(
                            text = stringResource(R.string.auth_login_forgot),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0D5C46),
                            modifier = Modifier.clickable(onClick = onRecuperar)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = onContrasenaChange,
                        placeholder = {
                            Text("••••••••", color = Color(0xFF6B7280), fontSize = 16.sp)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = onToggleVerContrasena) {
                                Icon(
                                    imageVector = if (verContrasena) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (verContrasena) stringResource(R.string.auth_login_hide_pwd_cd) else stringResource(R.string.auth_login_show_pwd_cd),
                                    tint = Color(0xFF6B7280),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (verContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF3F4F6),
                            unfocusedContainerColor = Color(0xFFF3F4F6),
                            focusedBorderColor = VerdeOscuro,
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedTextColor = Color(0xFF111827),
                            unfocusedTextColor = Color(0xFF111827)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleMantenerSesion(!mantenerSesion) }
                    ) {
                        Checkbox(
                            checked = mantenerSesion,
                            onCheckedChange = onToggleMantenerSesion,
                            colors = CheckboxDefaults.colors(
                                checkedColor = VerdeOscuro,
                                uncheckedColor = Color(0xFF9CA3AF)
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.auth_login_keep_session),
                            fontSize = 13.sp,
                            color = Color(0xFF374151)
                        )
                    }

                    if (error != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFFEE2E2),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = error,
                                color = Color(0xFFB91C1C),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onIngresar,
                        enabled = !cargando,
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeOscuro,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.auth_login_submit),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
