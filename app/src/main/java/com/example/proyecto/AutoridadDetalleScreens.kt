package com.example.proyecto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

private val DetalleVerde = Color(0xFF0B3D2E)
private val DetalleAzul = Color(0xFF074264)
private val DetalleRojo = Color(0xFFDC2626)

@Composable
fun AutoridadDetallePuntoScreen(
    punto: PuntoCalienteItem,
    ordenesRelacionadas: List<OrdenInspeccionFirestore>,
    onVolver: () -> Unit,
    onCambiarEstado: (String, String) -> Unit,
    onGenerarOrden: (PuntoCalienteItem) -> Unit
) {
    val context = LocalContext.current
    var estadoActual by remember(punto.id, punto.estado) { mutableStateOf(punto.estado.uppercase()) }
    var mensajeEstado by remember { mutableStateOf<String?>(null) }

    val accentColor = when (punto.prioridad) {
        "Alta" -> DetalleRojo
        "Media" -> DetalleAzul
        else -> DetalleVerde
    }

    val bitmaps = remember(punto.reporteOriginal?.fotosBase64) {
        punto.reporteOriginal?.fotosBase64?.mapNotNull { decodificarBase64Bitmap(it) } ?: emptyList()
    }

    val center = remember(punto.latitud, punto.longitud) {
        GeoPoint(punto.latitud, punto.longitud)
    }
    val mapView = rememberOsmMapViewWithLifecycle(initialCenter = center, initialZoom = 15.0)

    LaunchedEffect(mapView, center, punto.prioridad) {
        mapView.setTileSource(ArcGISStreetTileSource)
        mapView.overlays.clear()

        val halo = Polygon(mapView).apply {
            points = Polygon.pointsAsCircle(center, 380.0)
            fillPaint.color = when (punto.prioridad) {
                "Alta" -> 0x40DC2626
                "Media" -> 0x35074264
                else -> 0x350B3D2E
            }
            outlinePaint.color = when (punto.prioridad) {
                "Alta" -> 0x99DC2626.toInt()
                "Media" -> 0x99074264.toInt()
                else -> 0x990B3D2E.toInt()
            }
            outlinePaint.strokeWidth = 3f
        }
        mapView.overlays.add(halo)

        val pinColor = when (punto.prioridad) {
            "Alta" -> android.graphics.Color.parseColor("#DC2626")
            "Media" -> android.graphics.Color.parseColor("#074264")
            else -> android.graphics.Color.parseColor("#0B3D2E")
        }
        val marker = Marker(mapView).apply {
            position = center
            title = punto.titulo
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = crearPinDrawable(context, pinColor)
        }
        mapView.overlays.add(marker)
        mapView.controller.setCenter(center)
        mapView.controller.setZoom(15.0)
        mapView.invalidate()
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(
                        onClick = onVolver,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color(0xFF1F2937)
                        )
                    }
                    Text(
                        text = stringResource(R.string.admin_detail_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { onGenerarOrden(punto) },
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DetalleVerde,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.admin_map_generate_order),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta principal de identificación del punto caliente
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(accentColor)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF3F4F6)
                            ) {
                                Text(
                                    text = punto.categoriaEtiqueta,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4B5563),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accentColor
                            ) {
                                Text(
                                    text = stringResource(R.string.admin_detail_priority, obtenerEtiquetaPrioridadCorta(punto.prioridad)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = punto.titulo,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = DetalleVerde,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = punto.ubicacionTexto,
                                fontSize = 13.sp,
                                color = Color(0xFF4B5563)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.admin_detail_coord, "%.4f".format(punto.latitud), "%.4f".format(punto.longitud)),
                                fontSize = 11.sp,
                                color = Color(0xFF6B7280)
                            )
                            Text(
                                text = punto.fechaText.ifBlank { stringResource(R.string.recent_label) },
                                fontSize = 11.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                }
            }

            // Métricas del punto caliente
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetalleMetricChip(
                    titulo = stringResource(R.string.home_stat_reports),
                    valor = punto.reportesCount.toString(),
                    colorValor = Color(0xFF111827),
                    modifier = Modifier.weight(1f)
                )
                DetalleMetricChip(
                    titulo = stringResource(R.string.admin_map_trend_col).uppercase(),
                    valor = punto.tendenciaText,
                    colorValor = if (punto.tendenciaPositiva) DetalleRojo else Color(0xFF15803D),
                    modifier = Modifier.weight(1f)
                )
                DetalleMetricChip(
                    titulo = stringResource(R.string.admin_order_priority_label).uppercase(),
                    valor = obtenerEtiquetaEstado(estadoActual),
                    colorValor = DetalleVerde,
                    modifier = Modifier.weight(1.2f)
                )
            }

            // Minimapa geográfico del punto
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    AndroidView(
                        factory = { mapView },
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xEBFFFFFF),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_detail_impact_radius),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Diagnóstico / Descripción
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_detail_diagnosis),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = punto.descripcion,
                        fontSize = 13.sp,
                        color = Color(0xFF374151),
                        lineHeight = 19.sp
                    )
                    val autor = punto.reporteOriginal?.autorNombre
                    if (!autor.isNullOrBlank()) {
                        Text(
                            text = stringResource(R.string.detail_reported_by, autor),
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }

            // Evidencia fotográfica si proviene de un reporte con fotos
            if (bitmaps.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_detail_citizen_evidence),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(bitmaps) { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Evidencia del reporte",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Control de estado del punto / reporte
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_detail_ops_tracking),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = stringResource(R.string.admin_detail_ops_desc),
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("PENDIENTE", "EN CURSO", "RESUELTO").forEach { estadoOpt ->
                            val selected = estadoActual == estadoOpt
                            val estadoLabel = obtenerEtiquetaEstado(estadoOpt)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    estadoActual = estadoOpt
                                    if (punto.reporteOriginal != null) {
                                        onCambiarEstado(punto.reporteOriginal.id, estadoOpt)
                                        mensajeEstado = context.getString(R.string.admin_detail_status_updated, estadoLabel)
                                    } else {
                                        mensajeEstado = context.getString(R.string.admin_detail_status_marked, estadoLabel)
                                    }
                                },
                                label = {
                                    Text(
                                        text = estadoLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DetalleVerde,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    if (mensajeEstado != null) {
                        Text(
                            text = mensajeEstado!!,
                            fontSize = 12.sp,
                            color = DetalleVerde,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Órdenes de inspección previas para este punto
            if (ordenesRelacionadas.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_detail_related_orders),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        ordenesRelacionadas.forEach { ord ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF3F7F4),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = ord.folio,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DetalleVerde
                                        )
                                        Text(
                                            text = "${obtenerEtiquetaPrioridad(ord.prioridad)} · ${obtenerEtiquetaEstado(ord.estado)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF4B5563)
                                        )
                                    }
                                    Text(
                                        text = stringResource(
                                            R.string.admin_order_responsible,
                                            obtenerResponsableLocalizado(ord.responsable)
                                        ),
                                        fontSize = 12.sp,
                                        color = Color(0xFF1F2937)
                                    )
                                    Text(
                                        text = stringResource(R.string.admin_order_scheduled, "${ord.fechaInspeccion} ${ord.horaInspeccion}".trim()),
                                        fontSize = 11.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DetalleMetricChip(
    titulo: String,
    valor: String,
    colorValor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6B7280)
            )
            Text(
                text = valor,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorValor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoridadOrdenInspeccionScreen(
    puntoInicial: PuntoCalienteItem?,
    puntosDisponibles: List<PuntoCalienteItem>,
    categoriaActual: CategoriaEspacial,
    onVolver: () -> Unit,
    onEmitirOrden: (
        folio: String,
        reporteId: String,
        reporteTitulo: String,
        categoria: String,
        ubicacionTexto: String,
        latitud: Double,
        longitud: Double,
        responsable: String,
        fechaInspeccion: String,
        horaInspeccion: String,
        prioridad: String,
        acciones: List<String>,
        observaciones: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onVerOrdenesEmitidas: () -> Unit
) {
    val context = LocalContext.current
    val opcionesZona = remember(puntoInicial, puntosDisponibles) {
        val lista = puntosDisponibles.toMutableList()
        if (puntoInicial != null && lista.none { it.id == puntoInicial.id }) {
            lista.add(0, puntoInicial)
        }
        lista
    }

    var zonaSeleccionada by remember(puntoInicial, opcionesZona) {
        mutableStateOf(puntoInicial ?: opcionesZona.firstOrNull())
    }

    val folioGenerado = remember {
        "ORD-2026-${(104..899).random()}"
    }

    var responsable by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf(generarFechaSugerida(0)) }
    var hora by rememberSaveable { mutableStateOf("09:00") }
    var prioridad by rememberSaveable {
        mutableStateOf(
            when (zonaSeleccionada?.prioridad) {
                "Alta" -> "ALTA"
                "Media" -> "MEDIA"
                else -> "ALTA"
            }
        )
    }
    var observaciones by rememberSaveable { mutableStateOf("") }
    val accionesSeleccionadas = remember(categoriaActual) {
        mutableStateListOf<String>().apply {
            accionesSugeridasPorCategoria(context, categoriaActual).firstOrNull()?.let { add(it) }
        }
    }

    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var ordenEmitida by remember { mutableStateOf(false) }

    val brigadasSugeridas = remember(categoriaActual) {
        when (categoriaActual) {
            CategoriaEspacial.RESIDUOS -> listOf(
                context.getString(R.string.brig_waste_1),
                context.getString(R.string.brig_waste_2),
                context.getString(R.string.brig_waste_3)
            )
            CategoriaEspacial.AGUA -> listOf(
                context.getString(R.string.brig_water_1),
                context.getString(R.string.brig_water_2),
                context.getString(R.string.brig_water_3)
            )
            CategoriaEspacial.AIRE -> listOf(
                context.getString(R.string.brig_air_1),
                context.getString(R.string.brig_air_2),
                context.getString(R.string.brig_air_3)
            )
        }
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(
                        onClick = onVolver,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color(0xFF1F2937)
                        )
                    }
                    Text(
                        text = stringResource(R.string.admin_order_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    ) { paddingValues ->
        if (ordenEmitida) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEAF7EE),
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = DetalleVerde,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.admin_order_issued_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.admin_order_issued_body, folioGenerado),
                    fontSize = 14.sp,
                    color = Color(0xFF4B5563),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResumenFilaOrden(stringResource(R.string.admin_order_folio), folioGenerado)
                        ResumenFilaOrden(stringResource(R.string.admin_order_zone), zonaSeleccionada?.titulo ?: stringResource(categoriaActual.tituloAnalisisRes))
                        ResumenFilaOrden(stringResource(R.string.admin_order_brigade_resp), responsable)
                        ResumenFilaOrden(stringResource(R.string.admin_order_datetime), "$fecha · $hora")
                        ResumenFilaOrden(stringResource(R.string.admin_order_priority_label), obtenerEtiquetaPrioridad(prioridad))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onVerOrdenesEmitidas,
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DetalleVerde),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(stringResource(R.string.admin_order_view_issued), fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onVolver,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, DetalleVerde),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.admin_order_back_spatial), color = DetalleVerde, fontWeight = FontWeight.SemiBold)
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado Folio y Contexto
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFF0F7F3),
                border = BorderStroke(1.dp, Color(0xFFB7DEC9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Badge,
                                contentDescription = null,
                                tint = DetalleVerde,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = folioGenerado,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DetalleVerde
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DetalleVerde
                        ) {
                            Text(
                                text = stringResource((zonaSeleccionada?.categoriaEspacial ?: categoriaActual).tituloTabRes).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = zonaSeleccionada?.titulo ?: stringResource(R.string.admin_order_inspection_prefix, stringResource(categoriaActual.tituloAnalisisRes)),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = zonaSeleccionada?.ubicacionTexto ?: "Aguascalientes, Ags.",
                        fontSize = 12.sp,
                        color = Color(0xFF4B5563)
                    )

                    if (opcionesZona.size > 1) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.admin_order_change_target),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4B5563)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            opcionesZona.forEach { opcion ->
                                val selected = opcion.id == zonaSeleccionada?.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { zonaSeleccionada = opcion },
                                    label = { Text(opcion.titulo, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DetalleVerde,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Responsable / Brigada
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_order_assign_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        brigadasSugeridas.forEach { sug ->
                            FilterChip(
                                selected = responsable == sug,
                                onClick = { responsable = sug; error = null },
                                label = { Text(sug, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DetalleVerde,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = responsable,
                        onValueChange = { responsable = it; error = null },
                        label = { Text(stringResource(R.string.admin_order_inspector_label)) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF6B7280))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Fecha y hora de inspección
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_order_datetime_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            stringResource(R.string.admin_order_today) to generarFechaSugerida(0),
                            stringResource(R.string.admin_order_tomorrow) to generarFechaSugerida(1),
                            stringResource(R.string.admin_order_in_3_days) to generarFechaSugerida(3)
                        ).forEach { (label, dateVal) ->
                            FilterChip(
                                selected = fecha == dateVal,
                                onClick = { fecha = dateVal; error = null },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DetalleVerde,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = fecha,
                            onValueChange = { fecha = it; error = null },
                            label = { Text(stringResource(R.string.admin_order_date)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = hora,
                            onValueChange = { hora = it },
                            label = { Text(stringResource(R.string.admin_order_time)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Prioridad y Protocolo
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_order_priority_level),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("BAJA", "MEDIA", "ALTA", "CRÍTICA").forEach { nivel ->
                            val selected = prioridad == nivel
                            val selColor = when (nivel) {
                                "CRÍTICA", "ALTA" -> DetalleRojo
                                "MEDIA" -> DetalleAzul
                                else -> DetalleVerde
                            }
                            Surface(
                                onClick = { prioridad = nivel },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) selColor else Color(0xFFF3F4F6),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = obtenerEtiquetaPrioridad(nivel),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else Color(0xFF4B5563)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    Text(
                        text = stringResource(R.string.admin_order_protocol_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )

                    val catEfectiva = zonaSeleccionada?.categoriaEspacial ?: categoriaActual
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        accionesSugeridasPorCategoria(context, catEfectiva).forEach { accion ->
                            val activa = accionesSeleccionadas.contains(accion)
                            FilterChip(
                                selected = activa,
                                onClick = {
                                    if (activa) accionesSeleccionadas.remove(accion)
                                    else accionesSeleccionadas.add(accion)
                                },
                                leadingIcon = if (activa) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                } else null,
                                label = { Text(accion, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFEAF7EE),
                                    selectedLabelColor = DetalleVerde,
                                    selectedLeadingIconColor = DetalleVerde
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = observaciones,
                        onValueChange = { observaciones = it },
                        label = { Text(stringResource(R.string.admin_order_obs_label)) },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (error != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEE2E2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error!!,
                        color = Color(0xFFB91C1C),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                enabled = !guardando,
                onClick = {
                    when {
                        responsable.isBlank() -> error = context.getString(R.string.admin_order_err_resp)
                        fecha.isBlank() -> error = context.getString(R.string.admin_order_err_date)
                        else -> {
                            guardando = true
                            error = null
                            val punto = zonaSeleccionada
                            onEmitirOrden(
                                folioGenerado,
                                punto?.reporteOriginal?.id ?: (punto?.id ?: ""),
                                punto?.titulo ?: context.getString(
                                    R.string.admin_order_inspection_prefix,
                                    context.getString(categoriaActual.tituloAnalisisRes)
                                ),
                                (punto?.categoriaEspacial ?: categoriaActual).name.lowercase(),
                                punto?.ubicacionTexto ?: "Aguascalientes, Ags.",
                                punto?.latitud ?: AGUASCALIENTES_CENTRO.latitude,
                                punto?.longitud ?: AGUASCALIENTES_CENTRO.longitude,
                                responsable,
                                fecha,
                                hora,
                                prioridad,
                                accionesSeleccionadas.toList(),
                                observaciones,
                                {
                                    guardando = false
                                    ordenEmitida = true
                                },
                                { msg ->
                                    guardando = false
                                    error = msg
                                }
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DetalleVerde),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (guardando) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.admin_order_confirm_btn),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ResumenFilaOrden(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, fontSize = 12.sp, color = Color(0xFF6B7280))
        Text(
            valor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827),
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Composable
fun AutoridadReportesListaScreen(
    tabInicial: Int = 0, // 0 = Reportes, 1 = Órdenes emitidas
    reportes: List<ReporteFirestore>,
    ordenes: List<OrdenInspeccionFirestore>,
    onVolver: () -> Unit,
    onSeleccionarReporte: (ReporteFirestore) -> Unit
) {
    val context = LocalContext.current
    var tabActual by rememberSaveable { mutableStateOf(tabInicial) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtroEstado by rememberSaveable { mutableStateOf("TODOS") }

    val reportesFiltrados = remember(reportes, busqueda, filtroEstado) {
        val q = busqueda.trim().lowercase()
        reportes.filter { rep ->
            val okEstado = filtroEstado == "TODOS" || rep.estado.equals(filtroEstado, true)
            val okBusq = q.isBlank() ||
                rep.titulo.lowercase().contains(q) ||
                rep.ubicacionTexto.lowercase().contains(q) ||
                rep.categoria.lowercase().contains(q)
            okEstado && okBusq
        }
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(
                        onClick = onVolver,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color(0xFF1F2937)
                        )
                    }
                    Text(
                        text = stringResource(R.string.admin_list_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFEDF1F5),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        0 to stringResource(R.string.admin_list_tab_reports, reportes.size),
                        1 to stringResource(R.string.admin_list_tab_orders, ordenes.size)
                    ).forEach { (idx, label) ->
                        val sel = tabActual == idx
                        Surface(
                            onClick = { tabActual = idx },
                            shape = RoundedCornerShape(11.dp),
                            color = if (sel) DetalleVerde else Color.Transparent,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) Color.White else Color(0xFF4B5563)
                                )
                            }
                        }
                    }
                }
            }

            if (tabActual == 0) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    placeholder = { Text(stringResource(R.string.admin_list_search_hint), fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF6B7280)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = DetalleVerde,
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "TODOS" to stringResource(R.string.filter_all),
                        "PENDIENTE" to stringResource(R.string.filter_pending),
                        "EN CURSO" to stringResource(R.string.filter_in_progress),
                        "RESUELTO" to stringResource(R.string.filter_resolved)
                    ).forEach { (k, label) ->
                        FilterChip(
                            selected = filtroEstado == k,
                            onClick = { filtroEstado = k },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DetalleVerde,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (reportesFiltrados.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.admin_list_empty_reports),
                                    color = Color(0xFF6B7280),
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(reportesFiltrados, key = { it.id }) { rep ->
                            val (estadoBg, estadoFg) = obtenerEstiloEstado(rep.estado)
                            Surface(
                                onClick = { onSeleccionarReporte(rep) },
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = estadoBg) {
                                            Text(
                                                text = obtenerEtiquetaEstado(rep.estado),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = estadoFg,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = obtenerTituloReporteLocalizado(rep.titulo, rep.categoria),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF111827)
                                        )
                                        Text(
                                            text = "${etiquetaCortaCategoria(context, rep.categoria)} · ${rep.ubicacionTexto}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = Color(0xFF9CA3AF)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (ordenes.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Description,
                                        contentDescription = null,
                                        tint = Color(0xFF9CA3AF),
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.admin_list_empty_orders),
                                        color = Color(0xFF6B7280),
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(ordenes, key = { it.id }) { ord ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ord.folio,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DetalleVerde
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (ord.prioridad == "ALTA" || ord.prioridad == "CRÍTICA") Color(0xFFFEE2E2) else Color(0xFFE8F1F8)
                                        ) {
                                            Text(
                                                text = obtenerEtiquetaPrioridad(ord.prioridad),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (ord.prioridad == "ALTA" || ord.prioridad == "CRÍTICA") DetalleRojo else DetalleAzul,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = obtenerTituloReporteLocalizado(ord.reporteTitulo, ord.categoria),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111827)
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.admin_order_responsible,
                                            obtenerResponsableLocalizado(ord.responsable)
                                        ),
                                        fontSize = 12.sp,
                                        color = Color(0xFF374151)
                                    )
                                    Text(
                                        text = stringResource(R.string.admin_order_scheduled, "${ord.fechaInspeccion} ${ord.horaInspeccion}".trim()),
                                        fontSize = 12.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                    if (ord.acciones.isNotEmpty()) {
                                        val accionesLocalizadas = ord.acciones.map { obtenerAccionLocalizada(it) }
                                        Text(
                                            text = stringResource(R.string.admin_order_protocol, accionesLocalizadas.joinToString(", ")),
                                            fontSize = 11.sp,
                                            color = DetalleVerde
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
