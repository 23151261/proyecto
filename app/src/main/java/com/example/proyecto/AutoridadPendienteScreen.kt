package com.example.proyecto

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val AdminVerde = Color(0xFF0B3D2E)
private val AdminAzul = Color(0xFF074264)
private val AdminFondo = Color(0xFFF6F8F9)
private val AdminRojo = Color(0xFFDC2626)

private data class AlertaTablaFila(
    val codigo: String,
    val categoria: String,
    val zona: String,
    val punto: PuntoCalienteItem
)

@Composable
fun AutoridadPendienteScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val context = LocalContext.current
    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()
    val cargando by appViewModel.cargandoReportes.collectAsState()
    val ordenes by appViewModel.ordenesInspeccion.collectAsState()

    var rutaActual by rememberSaveable { mutableStateOf(AdminScreenRoute.DASHBOARD) }
    var rutaAnteriorDetalle by rememberSaveable { mutableStateOf(AdminScreenRoute.DASHBOARD) }
    var rutaAnteriorOrden by rememberSaveable { mutableStateOf(AdminScreenRoute.MAPA_ZONAS) }
    var categoriaEspacial by rememberSaveable { mutableStateOf(CategoriaEspacial.RESIDUOS) }
    var reportesListaTab by rememberSaveable { mutableIntStateOf(0) }
    var puntoSeleccionado by remember { mutableStateOf<PuntoCalienteItem?>(null) }

    var busqueda by rememberSaveable { mutableStateOf("") }
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var mostrarMenuUsuario by remember { mutableStateOf(false) }

    BackHandler(enabled = rutaActual != AdminScreenRoute.DASHBOARD) {
        rutaActual = when (rutaActual) {
            AdminScreenRoute.ORDEN_INSPECCION -> rutaAnteriorOrden
            AdminScreenRoute.DETALLE_PUNTO -> rutaAnteriorDetalle
            AdminScreenRoute.MAPA_ZONAS, AdminScreenRoute.REPORTES_LISTA -> AdminScreenRoute.DASHBOARD
            AdminScreenRoute.DASHBOARD -> AdminScreenRoute.DASHBOARD
        }
    }

    when (rutaActual) {
        AdminScreenRoute.MAPA_ZONAS -> {
            AutoridadMapaZonasScreen(
                categoriaInicial = categoriaEspacial,
                reportes = reportes,
                ordenes = ordenes,
                onCategoriaChange = { categoriaEspacial = it },
                onVolver = { rutaActual = AdminScreenRoute.DASHBOARD },
                onPuntoClick = { punto ->
                    puntoSeleccionado = punto
                    rutaAnteriorDetalle = AdminScreenRoute.MAPA_ZONAS
                    rutaActual = AdminScreenRoute.DETALLE_PUNTO
                },
                onGenerarOrden = { punto ->
                    puntoSeleccionado = punto
                    rutaAnteriorOrden = AdminScreenRoute.MAPA_ZONAS
                    rutaActual = AdminScreenRoute.ORDEN_INSPECCION
                }
            )
            return
        }

        AdminScreenRoute.DETALLE_PUNTO -> {
            val punto = puntoSeleccionado ?: obtenerPuntosCalientesParaCategoria(categoriaEspacial, reportes).first()
            val ordenesRel = remember(ordenes, punto) {
                ordenes.filter {
                    (punto.reporteOriginal != null && it.reporteId == punto.reporteOriginal.id) ||
                        it.reporteTitulo.equals(punto.titulo, true) ||
                        it.ubicacionTexto.equals(punto.ubicacionTexto, true)
                }
            }
            AutoridadDetallePuntoScreen(
                punto = punto,
                ordenesRelacionadas = ordenesRel,
                onVolver = { rutaActual = rutaAnteriorDetalle },
                onCambiarEstado = { reporteId, nuevoEstado ->
                    appViewModel.actualizarEstadoReporte(
                        reporteId = reporteId,
                        nuevoEstado = nuevoEstado,
                        onError = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                    )
                },
                onGenerarOrden = { p ->
                    puntoSeleccionado = p
                    rutaAnteriorOrden = AdminScreenRoute.DETALLE_PUNTO
                    rutaActual = AdminScreenRoute.ORDEN_INSPECCION
                }
            )
            return
        }

        AdminScreenRoute.ORDEN_INSPECCION -> {
            val puntosCategoria = remember(categoriaEspacial, reportes) {
                obtenerPuntosCalientesParaCategoria(categoriaEspacial, reportes)
            }
            AutoridadOrdenInspeccionScreen(
                puntoInicial = puntoSeleccionado,
                puntosDisponibles = puntosCategoria,
                categoriaActual = categoriaEspacial,
                onVolver = { rutaActual = rutaAnteriorOrden },
                onEmitirOrden = { folio, reporteId, reporteTitulo, categoria, ubicacionTexto, lat, lng, resp, fecha, hora, prio, acciones, obs, onOk, onErr ->
                    appViewModel.crearOrdenInspeccion(
                        folio = folio,
                        reporteId = reporteId,
                        reporteTitulo = reporteTitulo,
                        categoria = categoria,
                        ubicacionTexto = ubicacionTexto,
                        latitud = lat,
                        longitud = lng,
                        responsable = resp,
                        fechaInspeccion = fecha,
                        horaInspeccion = hora,
                        prioridad = prio,
                        acciones = acciones,
                        observaciones = obs,
                        onSuccess = onOk,
                        onError = onErr
                    )
                },
                onVerOrdenesEmitidas = {
                    reportesListaTab = 1
                    rutaActual = AdminScreenRoute.REPORTES_LISTA
                }
            )
            return
        }

        AdminScreenRoute.REPORTES_LISTA -> {
            AutoridadReportesListaScreen(
                tabInicial = reportesListaTab,
                reportes = reportes,
                ordenes = ordenes,
                onVolver = { rutaActual = AdminScreenRoute.DASHBOARD },
                onSeleccionarReporte = { rep ->
                    puntoSeleccionado = puntoCalienteDesdeReporte(rep)
                    rutaAnteriorDetalle = AdminScreenRoute.REPORTES_LISTA
                    rutaActual = AdminScreenRoute.DETALLE_PUNTO
                }
            )
            return
        }

        AdminScreenRoute.DASHBOARD -> Unit
    }

    val pendientes = reportes.count { it.estado.equals("PENDIENTE", true) }
    val resueltos = reportes.count { it.estado.equals("RESUELTO", true) }
    val criticosMostrar = pendientes

    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "AD" }

    val filasAlertas = remember(reportes, busqueda) {
        val q = busqueda.trim().lowercase()
        val base = if (reportes.isNotEmpty()) {
            reportes.mapIndexed { idx, rep ->
                AlertaTablaFila(
                    codigo = formatearCodigoReporte(rep, idx),
                    categoria = etiquetaCortaCategoria(rep.categoria),
                    zona = rep.ubicacionTexto.ifBlank { "Aguascalientes" },
                    punto = puntoCalienteDesdeReporte(rep)
                )
            }
        } else {
            listOf(
                AlertaTablaFila(
                    codigo = "REP-9021",
                    categoria = "Residuos Sólidos",
                    zona = "Sector Norte",
                    punto = obtenerPuntosCalientesParaCategoria(CategoriaEspacial.RESIDUOS, emptyList()).first()
                ),
                AlertaTablaFila(
                    codigo = "REP-9018",
                    categoria = "Calidad del Agua",
                    zona = "Ribera Sur",
                    punto = obtenerPuntosCalientesParaCategoria(CategoriaEspacial.AGUA, emptyList())[1]
                ),
                AlertaTablaFila(
                    codigo = "REP-9015",
                    categoria = "Contaminación Aire",
                    zona = "Centro",
                    punto = obtenerPuntosCalientesParaCategoria(CategoriaEspacial.AIRE, emptyList())[1]
                )
            )
        }
        if (q.isBlank()) {
            base.take(5)
        } else {
            base.filter {
                it.codigo.lowercase().contains(q) ||
                    it.categoria.lowercase().contains(q) ||
                    it.zona.lowercase().contains(q) ||
                    it.punto.titulo.lowercase().contains(q)
            }.take(8)
        }
    }

    Scaffold(
        containerColor = AdminFondo,
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.width(36.dp))

                    Text(
                        text = "Panel de Control Administrador",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box {
                            IconButton(onClick = { mostrarNotificaciones = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Alertas críticas",
                                    tint = Color(0xFF1F2937)
                                )
                            }
                            if (criticosMostrar > 0 || reportes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-10).dp, y = 10.dp)
                                        .clip(CircleShape)
                                        .background(AdminRojo)
                                )
                            }
                        }

                        Box {
                            Surface(
                                onClick = { mostrarMenuUsuario = true },
                                shape = CircleShape,
                                color = AdminAzul,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = iniciales,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = mostrarMenuUsuario,
                                onDismissRequest = { mostrarMenuUsuario = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                perfil.nombre.ifBlank { "Administrador" },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                perfil.correo.ifBlank { "Portal de Autoridades" },
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    },
                                    onClick = { mostrarMenuUsuario = false }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Outlined.Map, contentDescription = null, tint = AdminVerde) },
                                    text = { Text("Análisis Espacial") },
                                    onClick = {
                                        mostrarMenuUsuario = false
                                        rutaActual = AdminScreenRoute.MAPA_ZONAS
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Assignment, contentDescription = null, tint = AdminVerde) },
                                    text = { Text("Órdenes Emitidas (${ordenes.size})") },
                                    onClick = {
                                        mostrarMenuUsuario = false
                                        reportesListaTab = 1
                                        rutaActual = AdminScreenRoute.REPORTES_LISTA
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = AdminRojo) },
                                    text = { Text("Cerrar sesión", color = AdminRojo) },
                                    onClick = {
                                        mostrarMenuUsuario = false
                                        appViewModel.cerrarSesion()
                                        navController.navigate(Rutas.LOGIN) { popUpTo(0) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Barra de búsqueda
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = {
                    Text(
                        text = "Buscar reportes...",
                        color = Color(0xFF6B7280),
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Buscar reportes",
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFECEEF1),
                    unfocusedContainerColor = Color(0xFFECEEF1),
                    focusedBorderColor = AdminVerde,
                    unfocusedBorderColor = Color(0xFFE2E6EA)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Tarjeta Hero de Bienvenida
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFEEF3EF),
                border = BorderStroke(1.dp, Color(0xFFE0E8E2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "¡Bienvenido de nuevo,\nAdministrador!",
                        fontFamily = FontFamily.Serif,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        lineHeight = 33.sp
                    )

                    Text(
                        text = buildAnnotatedString {
                            append("Monitorea el estado ambiental de la ciudad en tiempo real. Tienes ")
                            withStyle(SpanStyle(color = AdminRojo, fontWeight = FontWeight.Bold)) {
                                append("$criticosMostrar reportes críticos")
                            }
                            append(" que requieren atención inmediata hoy.")
                        },
                        fontSize = 14.sp,
                        color = Color(0xFF4B5563),
                        lineHeight = 20.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                reportesListaTab = 0
                                rutaActual = AdminScreenRoute.REPORTES_LISTA
                            },
                            shape = RoundedCornerShape(26.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AdminVerde,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Ver Reportes",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                exportarResumenAdminPdf(context, reportes, ordenes)
                                    .onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.localizedMessage ?: "No se pudo generar el PDF",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },
                            shape = RoundedCornerShape(26.dp),
                            border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF1F2937)
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Descargar PDF",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Image(
                        painter = painterResource(id = R.drawable.admin_hero_illustration),
                        contentDescription = "Monitoreo ambiental inteligente",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }

            if (cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AdminVerde, modifier = Modifier.size(28.dp))
                }
            }

            // 4 Tarjetas KPI apiladas verticalmente (estilo exacto del diseño)
            AdminKpiCard(
                titulo = "REPORTES TOTALES",
                valor = formatearEntero(reportes.size),
                tendencia = "+12%",
                esPositiva = true,
                icono = Icons.Outlined.GridView,
                iconoColor = AdminVerde,
                iconoFondo = Color(0xFFE7F3EC),
                badgeColor = Color(0xFF0B3D2E),
                badgeFondo = Color(0xFFE6F4EA)
            )

            AdminKpiCard(
                titulo = "CRÍTICOS PENDIENTES",
                valor = pendientes.toString(),
                tendencia = "-5%",
                esPositiva = false,
                icono = Icons.Outlined.WarningAmber,
                iconoColor = AdminRojo,
                iconoFondo = Color(0xFFFDECEC),
                badgeColor = AdminRojo,
                badgeFondo = Color(0xFFFDECEC)
            )

            AdminKpiCard(
                titulo = "RESUELTOS (MES)",
                valor = resueltos.toString(),
                tendencia = "+8%",
                esPositiva = true,
                icono = Icons.Outlined.CheckCircle,
                iconoColor = AdminVerde,
                iconoFondo = Color(0xFFE7F3EC),
                badgeColor = AdminVerde,
                badgeFondo = Color(0xFFE6F4EA)
            )

            AdminKpiCard(
                titulo = "TIEMPO DE RESPUESTA",
                valor = "4.2h",
                tendencia = "-15%",
                esPositiva = false,
                icono = Icons.Outlined.Schedule,
                iconoColor = AdminAzul,
                iconoFondo = Color(0xFFEBF2F7),
                badgeColor = AdminRojo,
                badgeFondo = Color(0xFFFDECEC)
            )

            // Gráfica de Tendencia de Gestión
            TendenciaGestionCard(reportes = reportes)

            // Gráfica de Distribución por Categoría
            DistribucionCategoriaCard(
                reportes = reportes,
                onSeleccionarCategoria = { cat ->
                    categoriaEspacial = cat
                    rutaActual = AdminScreenRoute.MAPA_ZONAS
                }
            )

            // Alertas Recientes (tabla ID | CATEGORÍA | ZONA)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEAEEF2)),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Alertas Recientes",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Últimos reportes ingresados al sistema",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }

                    // Encabezado de tabla
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF4F6F8))
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "ID",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B7280),
                            modifier = Modifier.weight(0.95f)
                        )
                        Text(
                            text = "CATEGORÍA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B7280),
                            modifier = Modifier.weight(1.35f)
                        )
                        Text(
                            text = "ZONA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B7280),
                            modifier = Modifier.weight(1.1f)
                        )
                    }

                    if (filasAlertas.isEmpty()) {
                        Text(
                            text = "No se encontraron alertas con esa búsqueda.",
                            fontSize = 13.sp,
                            color = Color(0xFF6B7280),
                            modifier = Modifier.padding(18.dp)
                        )
                    } else {
                        filasAlertas.forEachIndexed { idx, fila ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        puntoSeleccionado = fila.punto
                                        rutaAnteriorDetalle = AdminScreenRoute.DASHBOARD
                                        rutaActual = AdminScreenRoute.DETALLE_PUNTO
                                    }
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = fila.codigo,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827),
                                    modifier = Modifier.weight(0.95f)
                                )
                                Text(
                                    text = fila.categoria,
                                    fontSize = 13.sp,
                                    color = Color(0xFF4B5563),
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .padding(end = 6.dp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = fila.zona,
                                    fontSize = 13.sp,
                                    color = Color(0xFF4B5563),
                                    modifier = Modifier.weight(1.1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (idx < filasAlertas.lastIndex) {
                                HorizontalDivider(
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tarjeta destacada Mapa de Zonas Críticas
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AdminAzul,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Mapa de Zonas Críticas",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Análisis geoespacial en tiempo real",
                        fontSize = 13.sp,
                        color = Color(0xFFC7DFF0)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Identifica patrones geográficos y optimiza el despliegue de cuadrillas de limpieza.",
                        fontSize = 14.sp,
                        color = Color.White,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = { rutaActual = AdminScreenRoute.MAPA_ZONAS },
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AdminAzul
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Abrir Mapa",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (mostrarNotificaciones) {
        AlertDialog(
            onDismissRequest = { mostrarNotificaciones = false },
            title = { Text("Alertas Críticas del Día", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Hay $criticosMostrar reportes pendientes de atención y ${ordenes.size} órdenes de inspección emitidas.",
                        fontSize = 13.sp,
                        color = Color(0xFF374151)
                    )
                    filasAlertas.take(3).forEach { alerta ->
                        Surface(
                            onClick = {
                                mostrarNotificaciones = false
                                puntoSeleccionado = alerta.punto
                                rutaAnteriorDetalle = AdminScreenRoute.DASHBOARD
                                rutaActual = AdminScreenRoute.DETALLE_PUNTO
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF3F7F4),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${alerta.codigo} · ${alerta.categoria}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AdminVerde)
                                Text(alerta.zona, fontSize = 11.sp, color = Color(0xFF4B5563))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarNotificaciones = false
                        rutaActual = AdminScreenRoute.MAPA_ZONAS
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminVerde)
                ) {
                    Text("Ir a Mapa Zonas")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarNotificaciones = false }) {
                    Text("Cerrar", color = AdminVerde)
                }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    titulo: String,
    valor: String,
    tendencia: String,
    esPositiva: Boolean,
    icono: ImageVector,
    iconoColor: Color,
    iconoFondo: Color,
    badgeColor: Color,
    badgeFondo: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFEAEEF2)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = iconoFondo,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = iconoColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = badgeFondo
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (esPositiva) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = tendencia,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = titulo,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = valor,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827)
                )
            }
        }
    }
}
