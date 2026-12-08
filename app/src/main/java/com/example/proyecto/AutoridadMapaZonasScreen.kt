package com.example.proyecto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

private val VerdePrincipal = Color(0xFF0B3D2E)
private val AzulPetroleo = Color(0xFF074264)
private val RojoAlerta = Color(0xFFDC2626)

@Composable
fun AutoridadMapaZonasScreen(
    categoriaInicial: CategoriaEspacial,
    reportes: List<ReporteFirestore>,
    ordenes: List<OrdenInspeccionFirestore>,
    onCategoriaChange: (CategoriaEspacial) -> Unit,
    onVolver: () -> Unit,
    onPuntoClick: (PuntoCalienteItem) -> Unit,
    onGenerarOrden: (PuntoCalienteItem?) -> Unit
) {
    val context = LocalContext.current
    var esSatelital by rememberSaveable { mutableStateOf(false) }

    val puntos = remember(categoriaInicial, reportes) {
        obtenerPuntosCalientesParaCategoria(context, categoriaInicial, reportes)
    }

    val indicadores = remember(categoriaInicial) {
        indicadoresPorCategoriaEspacial(context, categoriaInicial)
    }

    val indiceValor = remember(categoriaInicial, reportes) {
        val deCat = reportes.filter { categoriaEspacialDeReporte(it.categoria) == categoriaInicial }
        when (categoriaInicial) {
            CategoriaEspacial.RESIDUOS -> if (deCat.isEmpty()) 68 else (58 + (deCat.count { it.estado.equals("RESUELTO", true) } * 5)).coerceIn(42, 92)
            CategoriaEspacial.AGUA -> if (deCat.isEmpty()) 54 else (50 + (deCat.count { it.estado.equals("RESUELTO", true) } * 6)).coerceIn(38, 90)
            CategoriaEspacial.AIRE -> if (deCat.isEmpty()) 72 else (64 + (deCat.count { it.estado.equals("RESUELTO", true) } * 5)).coerceIn(45, 94)
        }
    }

    val indiceTitulo = when (categoriaInicial) {
        CategoriaEspacial.RESIDUOS -> stringResource(R.string.admin_map_idx_general)
        CategoriaEspacial.AGUA -> stringResource(R.string.admin_map_idx_water)
        CategoriaEspacial.AIRE -> stringResource(R.string.admin_map_idx_air)
    }

    val indiceTendencia = when (categoriaInicial) {
        CategoriaEspacial.RESIDUOS -> "+4.2% esta sem."
        CategoriaEspacial.AGUA -> "-2.8% esta sem."
        CategoriaEspacial.AIRE -> "+1.9% esta sem."
    }

    val zonasCriticasCount = remember(categoriaInicial, puntos, reportes) {
        val reales = reportes.count {
            categoriaEspacialDeReporte(it.categoria) == categoriaInicial &&
                it.estado.equals("PENDIENTE", true)
        }
        when (categoriaInicial) {
            CategoriaEspacial.RESIDUOS -> if (reales > 0) reales else 12
            CategoriaEspacial.AGUA -> if (reales > 0) reales else 7
            CategoriaEspacial.AIRE -> if (reales > 0) reales else 9
        }
    }

    val intervencionesActivas = remember(ordenes, categoriaInicial) {
        val reales = ordenes.count {
            it.categoria.isBlank() || categoriaEspacialDeReporte(it.categoria) == categoriaInicial
        }
        if (reales > 0) reales else when (categoriaInicial) {
            CategoriaEspacial.RESIDUOS -> 8
            CategoriaEspacial.AGUA -> 5
            CategoriaEspacial.AIRE -> 6
        }
    }

    val mapView = rememberOsmMapViewWithLifecycle(
        initialCenter = puntos.firstOrNull()?.let { GeoPoint(it.latitud, it.longitud) } ?: AGUASCALIENTES_CENTRO,
        initialZoom = 12.6
    )

    // Actualizar capas de calor y marcadores cuando cambie de pestaña o modo de mapa
    LaunchedEffect(mapView, puntos, esSatelital, categoriaInicial) {
        mapView.setTileSource(if (esSatelital) SatelliteTileSource else ArcGISStreetTileSource)
        mapView.overlays.clear()

        puntos.forEach { punto ->
            val center = GeoPoint(punto.latitud, punto.longitud)
            val colorOuter = when (punto.prioridad) {
                "Alta" -> 0x33F59E0B
                "Media" -> 0x2E3B82F6
                else -> 0x2610B981
            }
            val colorInner = when (punto.prioridad) {
                "Alta" -> 0x55DC2626
                "Media" -> 0x45074264
                else -> 0x3A16A34A
            }

            val halo = Polygon(mapView).apply {
                points = Polygon.pointsAsCircle(center, 1150.0)
                fillPaint.color = colorOuter
                outlinePaint.color = 0x00000000
                outlinePaint.strokeWidth = 0f
            }
            val nucleo = Polygon(mapView).apply {
                points = Polygon.pointsAsCircle(center, 580.0)
                fillPaint.color = colorInner
                outlinePaint.color = 0x00000000
                outlinePaint.strokeWidth = 0f
            }
            mapView.overlays.add(halo)
            mapView.overlays.add(nucleo)

            val pinColor = when (punto.prioridad) {
                "Alta" -> android.graphics.Color.parseColor("#DC2626")
                "Media" -> android.graphics.Color.parseColor("#074264")
                else -> android.graphics.Color.parseColor("#0B3D2E")
            }
            val marker = Marker(mapView).apply {
                position = center
                title = punto.titulo
                snippet = context.getString(R.string.admin_map_marker_snippet, punto.reportesCount, punto.prioridad)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = crearPinDrawable(context, pinColor)
                setOnMarkerClickListener { _, _ ->
                    onPuntoClick(punto)
                    true
                }
            }
            mapView.overlays.add(marker)
        }

        val primerPunto = puntos.firstOrNull()
        if (primerPunto != null && estaEnAguascalientes(GeoPoint(primerPunto.latitud, primerPunto.longitud))) {
            mapView.controller.animateTo(GeoPoint(primerPunto.latitud, primerPunto.longitud), 12.6, 500L)
        }
        mapView.invalidate()
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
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
                            contentDescription = "Volver al dashboard",
                            tint = Color(0xFF1F2937)
                        )
                    }
                    Text(
                        text = stringResource(R.string.admin_map_title),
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
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.admin_map_spatial_title),
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF111827)
            )

            // Selector segmentado: Residuos | Agua | Aire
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
                    CategoriaEspacial.entries.forEach { cat ->
                        val seleccionado = cat == categoriaInicial
                        Surface(
                            onClick = { onCategoriaChange(cat) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (seleccionado) VerdePrincipal else Color.Transparent,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = stringResource(cat.tituloTabRes),
                                    fontSize = 13.sp,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                    color = if (seleccionado) Color.White else Color(0xFF4B5563)
                                )
                            }
                        }
                    }
                }
            }

            // Mapa interactivo de calor con leyenda flotante
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    AndroidView(
                        factory = { mapView },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Etiqueta superior izquierda
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xE6FFFFFF),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(
                                text = "URBAN HEAT MAP",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1F2937),
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = stringResource(R.string.admin_map_heat_sub, stringResource(categoriaInicial.tituloAnalisisRes).uppercase()),
                                fontSize = 8.sp,
                                color = Color(0xFF4B5563)
                            )
                        }
                    }

                    // Botones flotantes derechos (capas / centrar)
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { esSatelital = !esSatelital },
                            shape = CircleShape,
                            color = Color(0xF2FFFFFF),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Layers,
                                    contentDescription = "Cambiar tipo de mapa",
                                    tint = if (esSatelital) VerdePrincipal else Color(0xFF374151),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                val centro = puntos.firstOrNull()?.let { GeoPoint(it.latitud, it.longitud) }
                                    ?: AGUASCALIENTES_CENTRO
                                mapView.controller.animateTo(centro, 13.0, 500L)
                            },
                            shape = CircleShape,
                            color = Color(0xF2FFFFFF),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.NearMe,
                                    contentDescription = "Centrar zona crítica",
                                    tint = VerdePrincipal,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Leyenda flotante inferior INTENSIDAD CRÍTICA
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xF7FFFFFF),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.admin_map_intensity),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F2937),
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = stringResource(R.string.admin_map_live),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0D6E52)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                listOf(
                                    Color(0xFF3A7D63),
                                    Color(0xFFF5B041),
                                    Color(0xFFB4690E),
                                    Color(0xFFEF4444),
                                    Color(0xFFB91C1C)
                                ).forEach { colorSeg ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(colorSeg)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.admin_map_low), fontSize = 10.sp, color = Color(0xFF6B7280))
                                Text(stringResource(R.string.admin_map_moderate), fontSize = 10.sp, color = Color(0xFF6B7280))
                                Text(stringResource(R.string.admin_map_critical), fontSize = 10.sp, color = Color(0xFF6B7280))
                            }
                        }
                    }
                }
            }

            // Dos tarjetas resumen lado a lado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFEAF7EE),
                    border = BorderStroke(1.dp, Color(0xFFD1EAD9)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (categoriaInicial) {
                                    CategoriaEspacial.RESIDUOS -> Icons.Outlined.DeviceThermostat
                                    CategoriaEspacial.AGUA -> Icons.Outlined.WaterDrop
                                    CategoriaEspacial.AIRE -> Icons.Outlined.Air
                                },
                                contentDescription = null,
                                tint = VerdePrincipal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = indiceTitulo,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdePrincipal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "$indiceValor/100",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = VerdePrincipal,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = indiceTendencia,
                                fontSize = 11.sp,
                                color = Color(0xFF374151)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF0F5FA),
                    border = BorderStroke(1.dp, Color(0xFFDCE6F2)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = AzulPetroleo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.admin_map_critical_zones),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulPetroleo,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = zonasCriticasCount.toString(),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = stringResource(R.string.admin_map_interventions, intervencionesActivas),
                            fontSize = 11.sp,
                            color = Color(0xFF4B5563)
                        )
                    }
                }
            }

            // Puntos Calientes Detectados
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.admin_map_hotspots),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827),
                    lineHeight = 26.sp
                )
                Text(
                    text = stringResource(R.string.admin_map_results, puntos.size),
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                puntos.forEach { punto ->
                    PuntoCalienteCard(
                        punto = punto,
                        onClick = { onPuntoClick(punto) }
                    )
                }
            }

            // Tarjeta Acción Recomendada
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFF0F7F3),
                border = BorderStroke(1.dp, Color(0xFFB7DEC9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = VerdePrincipal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.admin_map_recommended_action),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdePrincipal
                        )
                    }

                    Text(
                        text = recomendacionPorCategoriaEspacial(context, categoriaInicial),
                        fontSize = 13.sp,
                        color = Color(0xFF374151),
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = { onGenerarOrden(puntos.firstOrNull()) },
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdePrincipal,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_map_generate_order),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Indicadores por Categoría
            Text(
                text = stringResource(R.string.admin_map_indicators_cat),
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF111827)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                indicadores.forEach { ind ->
                    IndicadorCategoriaCard(
                        item = ind,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PuntoCalienteCard(
    punto: PuntoCalienteItem,
    onClick: () -> Unit
) {
    val accentColor = when (punto.prioridad) {
        "Alta" -> RojoAlerta
        "Media" -> AzulPetroleo
        else -> VerdePrincipal
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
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
            // Barra lateral de prioridad
            if (punto.prioridad == "Alta") {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(accentColor)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = punto.categoriaEtiqueta,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            color = Color(0xFF6B7280),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = obtenerEtiquetaPrioridadCorta(punto.prioridad),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = punto.titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(stringResource(R.string.nav_reports), fontSize = 11.sp, color = Color(0xFF6B7280))
                            Text(
                                text = punto.reportesCount.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(Color(0xFFE5E7EB))
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(stringResource(R.string.admin_map_trend_col), fontSize = 11.sp, color = Color(0xFF6B7280))
                            Text(
                                text = punto.tendenciaText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (punto.tendenciaPositiva) RojoAlerta else Color(0xFF15803D)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Ver detalle",
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IndicadorCategoriaCard(
    item: IndicadorCategoriaItem,
    modifier: Modifier = Modifier
) {
    val accent = Color(item.colorHex)
    val bgTint = if (item.esAgua || item.esAire) Color(0xFFE8F1F8) else Color(0xFFE9F4EE)
    val icon = when {
        item.esAgua -> Icons.Outlined.WaterDrop
        item.esAire -> Icons.Outlined.Air
        else -> Icons.Outlined.DeleteOutline
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgTint,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = item.titulo,
                fontSize = 13.sp,
                color = Color(0xFF4B5563),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.porcentaje}%",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827)
                )
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE5E7EB))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (item.porcentaje / 100f).coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
            }
        }
    }
}
