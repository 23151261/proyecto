package com.example.proyecto

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun PerfilScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val context = LocalContext.current
    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()

    var mostrarEditarDialog by remember { mutableStateOf(false) }
    var mostrarConfirmarSalida by remember { mutableStateOf(false) }
    var reporteDetalle by remember { mutableStateOf<ReporteFirestore?>(null) }

    val misReportes = remember(reportes, perfil.uid) {
        if (perfil.uid.isBlank()) emptyList()
        else reportes.filter { it.autorUid == perfil.uid }
    }
    val misResueltos = remember(misReportes) {
        misReportes.count { it.estado.uppercase() == "RESUELTO" }
    }
    val idiomaActual = remember { LanguageManager.getSavedLanguage(context) }
    val nivelTexto = stringResource(nivelResId(perfil.ecoPuntos))
    val rolTexto = obtenerEtiquetaRol(perfil.rol)

    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    Scaffold(
        containerColor = EcoFondoGris,
        bottomBar = { EcoBottomNavBar(navController = navController, selectedIndex = 3) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EcoTopBar(
                titulo = stringResource(R.string.profile_title),
                inicialesUsuario = iniciales,
                reportesCount = reportes.size,
                onPerfilClick = {}
            )

            if (perfil.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EcoVerdeOscuro)
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tarjeta principal del usuario con datos reales de Firebase
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(76.dp),
                                shape = CircleShape,
                                color = Color(0xFFE8F5E9),
                                border = BorderStroke(2.dp, EcoVerdeOscuro)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (iniciales.isNotBlank()) {
                                        Text(
                                            text = iniciales,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EcoVerdeOscuro
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = stringResource(R.string.cd_profile),
                                            tint = EcoVerdeOscuro,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = perfil.nombre.ifBlank { stringResource(R.string.user_default_name) },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFECFDF5)
                            ) {
                                Text(
                                    text = "$rolTexto • $nivelTexto",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EcoVerdeOscuro,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = { mostrarEditarDialog = true },
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, EcoVerdeOscuro)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = EcoVerdeOscuro,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.profile_edit), color = EcoVerdeOscuro, fontSize = 13.sp)
                            }
                        }
                    }

                    // Estadísticas reales del usuario
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PerfilStatCard(
                            modifier = Modifier.weight(1f),
                            icono = Icons.Default.Eco,
                            valor = "%,d".format(perfil.ecoPuntos),
                            etiqueta = stringResource(R.string.profile_ecopoints)
                        )
                        PerfilStatCard(
                            modifier = Modifier.weight(1f),
                            icono = Icons.Default.Description,
                            valor = "${misReportes.size}",
                            etiqueta = stringResource(R.string.profile_my_reports)
                        )
                        PerfilStatCard(
                            modifier = Modifier.weight(1f),
                            icono = Icons.Default.CheckCircle,
                            valor = "$misResueltos",
                            etiqueta = stringResource(R.string.profile_resolved)
                        )
                    }

                    // Progreso de Nivel real
                    val objetivo = proximoUmbralNivel(perfil.ecoPuntos)
                    val progreso = (perfil.ecoPuntos.toFloat() / objetivo.toFloat()).coerceIn(0f, 1f)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = EcoVerdeTarjetas)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = nivelTexto,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = stringResource(R.string.profile_pts_progress, perfil.ecoPuntos, objetivo),
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progreso },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF86EFAC),
                                trackColor = Color(0xFF064E3B)
                            )
                        }
                    }

                    // Información de la cuenta en Firebase
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_account_data),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B7280)
                            )
                            FilaDatoPerfil(
                                icono = Icons.Default.Email,
                                etiqueta = stringResource(R.string.profile_email),
                                valor = perfil.correo.ifBlank { stringResource(R.string.profile_not_registered) }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6))
                            FilaDatoPerfil(
                                icono = Icons.Default.Phone,
                                etiqueta = stringResource(R.string.profile_phone),
                                valor = perfil.telefono.ifBlank { stringResource(R.string.profile_no_phone) }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6))
                            FilaDatoPerfil(
                                icono = Icons.Default.LocationCity,
                                etiqueta = stringResource(R.string.profile_neighborhood),
                                valor = perfil.barrio.ifBlank { stringResource(R.string.profile_no_zone) }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6))
                            FilaDatoPerfil(
                                icono = Icons.Default.Badge,
                                etiqueta = stringResource(R.string.profile_account_type),
                                valor = rolTexto
                            )
                        }
                    }

                    // Configuración de perfil (Idioma: Español, English, 日本語)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_settings_section),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B7280)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = EcoVerdeOscuro,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.profile_language_label),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF111827)
                                    )
                                    Text(
                                        text = stringResource(R.string.profile_language_desc),
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    val selected = lang == idiomaActual
                                    Surface(
                                        onClick = {
                                            if (!selected) {
                                                LanguageManager.applyLanguageAndRecreate(context, lang)
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) EcoVerdeOscuro else Color(0xFFF9FAFB),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (selected) EcoVerdeOscuro else Color(0xFFE5E7EB)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = lang.nativeLabel,
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else Color(0xFF374151),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Mis reportes en Firebase
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.profile_my_reports_header, misReportes.size),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6B7280)
                                )
                                Text(
                                    text = stringResource(R.string.profile_new_plus),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EcoVerdeOscuro,
                                    modifier = Modifier.clickable {
                                        navController.navigate(Rutas.NUEVO_REPORTE)
                                    }
                                )
                            }

                            if (misReportes.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.profile_no_reports),
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            } else {
                                misReportes.take(5).forEach { rep ->
                                    val (icono, colorIcono, fondoIcono) = obtenerEstiloCategoria(rep.categoria)
                                    val (estadoFondo, estadoColor) = obtenerEstiloEstado(rep.estado)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { reporteDetalle = rep }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(fondoIcono, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = icono,
                                                    contentDescription = null,
                                                    tint = colorIcono,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = obtenerTituloReporteLocalizado(rep.titulo, rep.categoria),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF111827)
                                                )
                                                Text(
                                                    text = rep.fechaText.ifBlank { stringResource(R.string.recent_label) },
                                                    fontSize = 11.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = estadoFondo
                                        ) {
                                            Text(
                                                text = obtenerEtiquetaEstado(rep.estado),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = estadoColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Botón Cerrar Sesión
                    OutlinedButton(
                        onClick = { mostrarConfirmarSalida = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFDC2626)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.action_logout),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_logout), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (mostrarEditarDialog) {
        var nombreEdit by remember(perfil.nombre) { mutableStateOf(perfil.nombre) }
        var telefonoEdit by remember(perfil.telefono) { mutableStateOf(perfil.telefono) }
        var barrioEdit by remember(perfil.barrio) { mutableStateOf(perfil.barrio) }
        var guardando by remember { mutableStateOf(false) }

        val profileUpdatedMsg = stringResource(R.string.profile_updated_toast)
        AlertDialog(
            onDismissRequest = { if (!guardando) mostrarEditarDialog = false },
            title = { Text(stringResource(R.string.profile_edit_dialog_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nombreEdit,
                        onValueChange = { nombreEdit = it },
                        label = { Text(stringResource(R.string.reg_full_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = telefonoEdit,
                        onValueChange = { telefonoEdit = it },
                        label = { Text(stringResource(R.string.profile_phone)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = barrioEdit,
                        onValueChange = { barrioEdit = it },
                        label = { Text(stringResource(R.string.profile_neighborhood)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !guardando && nombreEdit.isNotBlank(),
                    onClick = {
                        guardando = true
                        appViewModel.actualizarPerfil(
                            context = context,
                            nombre = nombreEdit,
                            telefono = telefonoEdit,
                            barrio = barrioEdit,
                            onSuccess = {
                                guardando = false
                                mostrarEditarDialog = false
                                Toast.makeText(context, profileUpdatedMsg, Toast.LENGTH_SHORT).show()
                            },
                            onError = { err ->
                                guardando = false
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoVerdeOscuro)
                ) {
                    Text(if (guardando) stringResource(R.string.action_saving) else stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { mostrarEditarDialog = false }
                ) {
                    Text(stringResource(R.string.action_cancel), color = Color.Gray)
                }
            }
        )
    }

    if (mostrarConfirmarSalida) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarSalida = false },
            title = { Text(stringResource(R.string.profile_logout_dialog_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.profile_logout_dialog_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarConfirmarSalida = false
                        appViewModel.cerrarSesion()
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(stringResource(R.string.action_exit))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmarSalida = false }) {
                    Text(stringResource(R.string.action_cancel), color = Color.Gray)
                }
            }
        )
    }

    reporteDetalle?.let { rep ->
        ReporteDetalleDialog(
            reporte = rep,
            onDismiss = { reporteDetalle = null }
        )
    }
}

@Composable
private fun PerfilStatCard(
    modifier: Modifier = Modifier,
    icono: ImageVector,
    valor: String,
    etiqueta: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = EcoVerdeOscuro,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = valor,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF111827)
            )
            Text(
                text = etiqueta,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun FilaDatoPerfil(
    icono: ImageVector,
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = EcoVerdeOscuro,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = etiqueta, fontSize = 11.sp, color = Color.Gray)
            Text(
                text = valor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF111827)
            )
        }
    }
}
