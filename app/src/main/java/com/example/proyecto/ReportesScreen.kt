package com.example.proyecto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ReportesScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()
    val cargando by appViewModel.cargandoReportes.collectAsState()

    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtroSeleccionado by rememberSaveable { mutableStateOf("TODOS") }
    var reporteDetalle by remember { mutableStateOf<ReporteFirestore?>(null) }
    var mostrarBuscadorLandscape by rememberSaveable { mutableStateOf(false) }

    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    val filtros = listOf(
        "TODOS" to stringResource(R.string.filter_all),
        "MIOS" to stringResource(R.string.filter_mine),
        "PENDIENTE" to stringResource(R.string.filter_pending),
        "EN CURSO" to stringResource(R.string.filter_in_progress),
        "RESUELTO" to stringResource(R.string.filter_resolved)
    )

    val reportesFiltrados = remember(reportes, busqueda, filtroSeleccionado, perfil.uid) {
        val q = busqueda.trim().lowercase()
        reportes.filter { rep ->
            val cumpleFiltro = when (filtroSeleccionado) {
                "MIOS" -> rep.autorUid == perfil.uid && perfil.uid.isNotBlank()
                "PENDIENTE", "EN CURSO", "RESUELTO" -> rep.estado.uppercase() == filtroSeleccionado
                else -> true
            }
            val cumpleBusqueda = q.isBlank() ||
                rep.titulo.lowercase().contains(q) ||
                rep.ubicacionTexto.lowercase().contains(q) ||
                rep.descripcion.lowercase().contains(q)
            cumpleFiltro && cumpleBusqueda
        }
    }

    Scaffold(
        containerColor = EcoFondoGris,
        bottomBar = { EcoBottomNavBar(navController = navController, selectedIndex = 2) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Rutas.NUEVO_REPORTE) },
                containerColor = EcoVerdeOscuro,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_report_title))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            EcoTopBar(
                titulo = stringResource(R.string.reports_title),
                inicialesUsuario = iniciales,
                reportesCount = reportes.size,
                onPerfilClick = { navegarTabPrincipal(navController, Rutas.PERFIL) }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 6.dp else 10.dp)
            ) {
                if (!isLandscape || mostrarBuscadorLandscape) {
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text(stringResource(R.string.reports_search_placeholder), color = Color.Gray, fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.action_search), tint = Color.Gray)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = EcoVerdeOscuro,
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLandscape) {
                        FilterChip(
                            selected = mostrarBuscadorLandscape,
                            onClick = { mostrarBuscadorLandscape = !mostrarBuscadorLandscape },
                            label = { Text("🔍 Buscar", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EcoVerdeOscuro,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    filtros.forEach { (clave, etiqueta) ->
                        val seleccionado = filtroSeleccionado == clave
                        FilterChip(
                            selected = seleccionado,
                            onClick = { filtroSeleccionado = clave },
                            label = { Text(etiqueta, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EcoVerdeOscuro,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (cargando) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EcoVerdeOscuro)
                }
            } else if (reportesFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.reports_empty_filter),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(reportesFiltrados, key = { it.id }) { rep ->
                        val (icono, colorIcono, fondoIcono) = obtenerEstiloCategoria(rep.categoria)
                        val (estadoFondo, estadoColor) = obtenerEstiloEstado(rep.estado)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reporteDetalle = rep },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(fondoIcono, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icono,
                                        contentDescription = null,
                                        tint = colorIcono,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = obtenerTituloReporteLocalizado(rep.titulo, rep.categoria),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111827)
                                    )
                                    if (rep.descripcion.isNotBlank()) {
                                        Text(
                                            text = rep.descripcion,
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            maxLines = 2
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${rep.ubicacionTexto} • ${rep.fechaText.ifBlank { stringResource(R.string.recent_label) }}",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = estadoFondo
                                ) {
                                    Text(
                                        text = obtenerEtiquetaEstado(rep.estado),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = estadoColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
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
