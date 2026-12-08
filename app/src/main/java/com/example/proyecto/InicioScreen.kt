package com.example.proyecto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun InicioScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()
    val cargandoReportes by appViewModel.cargandoReportes.collectAsState()
    val totalVoluntarios by appViewModel.totalVoluntarios.collectAsState()

    var busqueda by rememberSaveable { mutableStateOf("") }
    var reporteDetalle by remember { mutableStateOf<ReporteFirestore?>(null) }

    val primerNombre = perfil.nombre.trim().split(" ").firstOrNull().orEmpty().ifBlank {
        stringResource(R.string.user_default_name)
    }
    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    val misReportesCount = reportes.count { it.autorUid == perfil.uid && perfil.uid.isNotBlank() }
    val totalReportesCount = reportes.size.toLong()
    val reportesResueltosCount = reportes.count { it.estado.uppercase() == "RESUELTO" }.toLong()

    val reportesFiltrados = remember(reportes, busqueda) {
        val q = busqueda.trim().lowercase()
        if (q.isBlank()) {
            reportes
        } else {
            reportes.filter {
                it.titulo.lowercase().contains(q) ||
                    it.ubicacionTexto.lowercase().contains(q) ||
                    it.categoria.lowercase().contains(q)
            }
        }
    }

    Scaffold(
        containerColor = EcoFondoGris,
        bottomBar = { EcoBottomNavBar(navController = navController, selectedIndex = 0) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EcoTopBar(
                titulo = stringResource(R.string.app_name),
                inicialesUsuario = iniciales,
                reportesCount = reportes.size,
                onPerfilClick = { navegarTabPrincipal(navController, Rutas.PERFIL) }
            )

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Buscador
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    placeholder = { Text(stringResource(R.string.home_search_placeholder), color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = Color.Gray
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF3F4F6),
                        unfocusedContainerColor = Color(0xFFF3F4F6),
                        disabledContainerColor = Color(0xFFF3F4F6),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                // Saludo al usuario (datos reales de Firebase)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navegarTabPrincipal(navController, Rutas.PERFIL) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_hello, primerNombre),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = if (perfil.barrio.isNotBlank()) {
                                stringResource(R.string.home_zone, perfil.barrio)
                            } else {
                                stringResource(R.string.home_commitment)
                            },
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }

                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.5.dp, EcoVerdeOscuro)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (iniciales.isNotBlank()) {
                                Text(
                                    text = iniciales,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EcoVerdeOscuro
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Avatar",
                                    tint = EcoVerdeOscuro,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                // Tarjeta informativa
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    color = Color(0xFFE8F5E9),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = "Desafío verde",
                                tint = EcoVerdeOscuro,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_banner_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_banner_desc),
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Progreso de Nivel y EcoPuntos reales desde Firebase
                val proximoObjetivo = proximoUmbralNivel(perfil.ecoPuntos)
                val progreso = (perfil.ecoPuntos.toFloat() / proximoObjetivo.toFloat()).coerceIn(0f, 1f)
                val puntosRestantes = (proximoObjetivo - perfil.ecoPuntos).coerceAtLeast(0L)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_level_progress),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B7280)
                        )

                        Text(
                            text = stringResource(nivelResId(perfil.ecoPuntos)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EcoVerdeOscuro
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navegarTabPrincipal(navController, Rutas.PERFIL) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = EcoVerdeTarjetas)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.home_your_ecopoints),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA7F3D0)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (perfil.cargando) "..." else "%,d".format(perfil.ecoPuntos),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Text(
                                    text = stringResource(R.string.home_your_reports_count, misReportesCount),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFA7F3D0)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0xFF86EFAC), Color(0xFF15803D))
                                        ),
                                        shape = CircleShape
                                    )
                                    .border(2.dp, Color(0xFFA7F3D0), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "${perfil.ecoPuntos}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progreso },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EcoVerdeOscuro,
                        trackColor = Color(0xFFE5E7EB)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.home_next_level, "%,d".format(proximoObjetivo)),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = stringResource(R.string.home_remaining_pts, "%,d".format(puntosRestantes)),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Acciones Rápidas
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.home_quick_actions),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController.navigate(Rutas.NUEVO_REPORTE) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color(0xFFDC2626), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = stringResource(R.string.home_new_report),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.home_new_report),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827)
                                )
                                Text(
                                    text = stringResource(R.string.home_new_report_sub),
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navegarTabPrincipal(navController, Rutas.MAPA_LOCAL) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color(0xFF0F4C81), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = stringResource(R.string.home_local_map),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.home_local_map),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827)
                                )
                                Text(
                                    text = stringResource(R.string.home_local_map_sub),
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                // Seguimiento Reciente (100% Firestore)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_recent_tracking),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B7280)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { navegarTabPrincipal(navController, Rutas.REPORTES) }
                        ) {
                            Text(
                                text = stringResource(R.string.home_see_all),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EcoVerdeOscuro
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = EcoVerdeOscuro,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF3F4F6))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (cargandoReportes) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = EcoVerdeOscuro)
                                }
                            } else if (reportesFiltrados.isEmpty()) {
                                Text(
                                    text = if (busqueda.isBlank()) {
                                        stringResource(R.string.home_empty_reports)
                                    } else {
                                        stringResource(R.string.home_empty_search, busqueda)
                                    },
                                    fontSize = 13.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(12.dp)
                                )
                            } else {
                                reportesFiltrados.take(5).forEach { rep ->
                                    val (icono, colorIcono, fondoIcono) = obtenerEstiloCategoria(rep.categoria)
                                    val (estadoFondo, estadoColorTexto) = obtenerEstiloEstado(rep.estado)

                                    ItemSeguimiento(
                                        icono = icono,
                                        colorIcono = colorIcono,
                                        fondoIcono = fondoIcono,
                                        titulo = obtenerTituloReporteLocalizado(rep.titulo, rep.categoria),
                                        tiempo = rep.fechaText.ifBlank { stringResource(R.string.recent_label) },
                                        subtextoMapa = rep.ubicacionTexto.take(22),
                                        estadoTexto = obtenerEtiquetaEstado(rep.estado),
                                        estadoFondo = estadoFondo,
                                        estadoColorTexto = estadoColorTexto,
                                        onClick = { reporteDetalle = rep }
                                    )
                                }
                            }
                        }
                    }
                }

                // Impacto Comunitario (Totales Reales de Firestore)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.home_community_impact),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TarjeEstadistica(
                            modifier = Modifier.weight(1f),
                            icono = Icons.Default.Autorenew,
                            numero = "%,d".format(totalReportesCount),
                            etiqueta = stringResource(R.string.home_stat_reports)
                        )

                        TarjeEstadistica(
                            modifier = Modifier.weight(1f),
                            icono = Icons.Default.Eco,
                            numero = "%,d".format(reportesResueltosCount),
                            etiqueta = stringResource(R.string.home_stat_resolved)
                        )

                        TarjeEstadistica(
                            modifier = Modifier.weight(1f),
                            icono = Icons.Default.Groups,
                            numero = "%,d".format(totalVoluntarios),
                            etiqueta = stringResource(R.string.home_stat_volunteers)
                        )
                    }
                }
            }
        }
    }

    reporteDetalle?.let { rep ->
        ReporteDetalleDialog(
            reporte = rep,
            onDismiss = { reporteDetalle = null }
        )
    }
}

@Composable
private fun ItemSeguimiento(
    icono: ImageVector,
    colorIcono: Color,
    fondoIcono: Color,
    titulo: String,
    tiempo: String,
    subtextoMapa: String? = null,
    estadoTexto: String,
    estadoFondo: Color,
    estadoColorTexto: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(fondoIcono, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = titulo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tiempo,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    if (!subtextoMapa.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = subtextoMapa,
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = estadoFondo
        ) {
            Text(
                text = estadoTexto,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = estadoColorTexto,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TarjeEstadistica(
    modifier: Modifier = Modifier,
    icono: ImageVector,
    numero: String,
    etiqueta: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = EcoVerdeOscuro,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = numero,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            Text(
                text = etiqueta,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}
