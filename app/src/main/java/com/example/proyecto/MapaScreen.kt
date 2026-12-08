package com.example.proyecto

import android.Manifest
import android.content.res.Configuration
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun MapaScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || configuration.screenWidthDp > configuration.screenHeightDp
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()

    var busqueda by rememberSaveable { mutableStateOf("") }
    var esSatelital by rememberSaveable { mutableStateOf(false) }
    var reporteSeleccionadoId by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarDetalleDialog by remember { mutableStateOf(false) }
    var centradoInicialHecho by rememberSaveable { mutableStateOf(false) }
    var mostrarPanelLandscape by rememberSaveable { mutableStateOf(false) }

    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    val aguascalientes = AGUASCALIENTES_CENTRO
    val mapView = rememberOsmMapViewWithLifecycle(initialCenter = aguascalientes, initialZoom = 13.5)

    var permisoUbicacionConcedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherPermisoUbicacion = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val ok = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permisoUbicacionConcedido = ok
        if (ok) {
            obtenerUbicacionActual(context) { punto ->
                if (punto != null && estaEnAguascalientes(punto)) {
                    mapView.controller.animateTo(punto, 15.5, 600L)
                } else {
                    mapView.controller.animateTo(aguascalientes, 13.5, 600L)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!permisoUbicacionConcedido) {
            launcherPermisoUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else if (!centradoInicialHecho) {
            centradoInicialHecho = true
            obtenerUbicacionActual(context) { punto ->
                if (punto != null && estaEnAguascalientes(punto)) {
                    mapView.controller.animateTo(punto, 15.0, 500L)
                } else {
                    mapView.controller.animateTo(aguascalientes, 13.5, 500L)
                }
            }
        }
    }

    val myLocationOverlay = remember(mapView) {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
    }

    DisposableEffect(permisoUbicacionConcedido, mapView) {
        if (permisoUbicacionConcedido) {
            myLocationOverlay.enableMyLocation()
            if (!mapView.overlays.contains(myLocationOverlay)) {
                mapView.overlays.add(myLocationOverlay)
            }
        } else {
            myLocationOverlay.disableMyLocation()
            mapView.overlays.remove(myLocationOverlay)
        }
        mapView.invalidate()
        onDispose {
            myLocationOverlay.disableMyLocation()
        }
    }

    LaunchedEffect(esSatelital) {
        mapView.setTileSource(if (esSatelital) SatelliteTileSource else ArcGISStreetTileSource)
        mapView.invalidate()
    }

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

    val reporteSeleccionado = remember(reportesFiltrados, reporteSeleccionadoId) {
        reportesFiltrados.firstOrNull { it.id == reporteSeleccionadoId }
            ?: reportesFiltrados.firstOrNull()
    }

    LaunchedEffect(reportesFiltrados, permisoUbicacionConcedido) {
        mapView.overlays.removeAll { it is Marker }
        reportesFiltrados.forEach { rep ->
            val colorPin = when (rep.categoria.lowercase()) {
                "agua" -> 0xFF0284C7.toInt()
                "residuos" -> 0xFFD97706.toInt()
                "deforestacion" -> 0xFF15803D.toInt()
                else -> 0xFFDC2626.toInt()
            }
            val marker = Marker(mapView).apply {
                position = GeoPoint(rep.latitud, rep.longitud)
                title = rep.titulo
                snippet = rep.ubicacionTexto
                icon = crearPinDrawable(context, colorPin)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                setOnMarkerClickListener { _, _ ->
                    reporteSeleccionadoId = rep.id
                    mapView.controller.animateTo(GeoPoint(rep.latitud, rep.longitud))
                    if (isLandscape) {
                        mostrarDetalleDialog = true
                    }
                    true
                }
            }
            mapView.overlays.add(marker)
        }
        mapView.invalidate()
    }

    Scaffold(
        containerColor = EcoFondoGris,
        bottomBar = { EcoBottomNavBar(navController = navController, selectedIndex = 1) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (!isLandscape) {
                EcoTopBar(
                    titulo = stringResource(R.string.map_title),
                    inicialesUsuario = iniciales,
                    reportesCount = reportes.size,
                    onPerfilClick = { navegarTabPrincipal(navController, Rutas.PERFIL) }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        view.invalidate()
                    }
                )

                if (isLandscape && mostrarPanelLandscape) {
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text(stringResource(R.string.map_search_hint), color = Color.Gray, fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = Color.Gray
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                keyboardController?.hide()
                                val primero = reportesFiltrados.firstOrNull()
                                if (primero != null) {
                                    reporteSeleccionadoId = primero.id
                                    mapView.controller.animateTo(
                                        GeoPoint(primero.latitud, primero.longitud),
                                        15.5,
                                        600L
                                    )
                                } else if (busqueda.isNotBlank()) {
                                    scope.launch {
                                        val encontrado = buscarCoordenadasPorTexto(context, busqueda)
                                        if (encontrado != null) {
                                            mapView.controller.animateTo(encontrado.first, 15.0, 600L)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.map_toast_no_match),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp, top = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = EcoVerdeOscuro,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                } else if (!isLandscape) {
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text(stringResource(R.string.map_search_hint), color = Color.Gray, fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = Color.Gray
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                keyboardController?.hide()
                                val primero = reportesFiltrados.firstOrNull()
                                if (primero != null) {
                                    reporteSeleccionadoId = primero.id
                                    mapView.controller.animateTo(
                                        GeoPoint(primero.latitud, primero.longitud),
                                        15.5,
                                        600L
                                    )
                                } else if (busqueda.isNotBlank()) {
                                    scope.launch {
                                        val encontrado = buscarCoordenadasPorTexto(context, busqueda)
                                        if (encontrado != null) {
                                            mapView.controller.animateTo(encontrado.first, 15.0, 600L)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.map_toast_no_match),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp, top = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = EcoVerdeOscuro,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 16.dp, top = if (isLandscape) 8.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FloatingActionButton(
                        onClick = {
                            if (!permisoUbicacionConcedido) {
                                launcherPermisoUbicacion.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                obtenerUbicacionActual(context) { punto ->
                                    if (punto != null && estaEnAguascalientes(punto)) {
                                        mapView.controller.animateTo(punto, 16.0, 600L)
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.map_toast_centered_me),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        mapView.controller.animateTo(aguascalientes, 13.5, 600L)
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.location_toast_centered_ags),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        },
                        containerColor = Color.White,
                        contentColor = EcoVerdeOscuro,
                        shape = RoundedCornerShape(14.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Mi ubicación",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    FloatingActionButton(
                        onClick = { esSatelital = !esSatelital },
                        containerColor = if (esSatelital) EcoVerdeOscuro else Color.White,
                        contentColor = if (esSatelital) Color.White else Color.DarkGray,
                        shape = RoundedCornerShape(14.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = "Alternar vista satelital",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (isLandscape) {
                        FloatingActionButton(
                            onClick = { mostrarPanelLandscape = !mostrarPanelLandscape },
                            containerColor = if (mostrarPanelLandscape) EcoVerdeOscuro else Color.White,
                            contentColor = if (mostrarPanelLandscape) Color.White else EcoVerdeOscuro,
                            shape = RoundedCornerShape(14.dp),
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Desplegar barra de búsqueda",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (!isLandscape) {
                reporteSeleccionado?.let { rep ->
                    val (icono, colorIcono, fondoIcono) = obtenerEstiloCategoria(rep.categoria)
                    val (estadoFondo, estadoColorTexto) = obtenerEstiloEstado(rep.estado)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFD1D5DB))
                                    .align(Alignment.CenterHorizontally)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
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
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = obtenerTituloReporteLocalizado(rep.titulo, rep.categoria),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF111827)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = Color.Gray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = rep.ubicacionTexto,
                                                fontSize = 12.sp,
                                                color = Color.Gray,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = estadoFondo
                                ) {
                                    Text(
                                        text = obtenerEtiquetaEstado(rep.estado),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = estadoColorTexto,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { mostrarDetalleDialog = true },
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.map_view_detail),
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
                    }
                }
            }
        }
    }

    if (mostrarDetalleDialog && reporteSeleccionado != null) {
        ReporteDetalleDialog(
            reporte = reporteSeleccionado,
            onDismiss = { mostrarDetalleDialog = false }
        )
    }
}
