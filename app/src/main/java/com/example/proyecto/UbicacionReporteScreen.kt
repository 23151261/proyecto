package com.example.proyecto

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun UbicacionReporteScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()
    val borrador by appViewModel.borrador.collectAsState()

    var busquedaTexto by rememberSaveable { mutableStateOf("") }
    var esSatelital by rememberSaveable { mutableStateOf(false) }
    var enviando by remember { mutableStateOf(false) }
    var reportConfirmado by remember { mutableStateOf(false) }
    var gpsInicialAplicado by rememberSaveable { mutableStateOf(false) }

    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    val puntoInicial = remember { GeoPoint(borrador.latitud, borrador.longitud) }
    val mapView = rememberOsmMapViewWithLifecycle(initialCenter = puntoInicial, initialZoom = 15.5)

    var permisosConcedidos by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val ubicacionOk = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permisosConcedidos = ubicacionOk
        if (ubicacionOk) {
            obtenerUbicacionActual(context) { punto ->
                if (punto != null && estaEnAguascalientes(punto)) {
                    mapView.controller.animateTo(punto, 16.0, 500L)
                    appViewModel.actualizarUbicacion(punto.latitude, punto.longitude)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!permisosConcedidos) {
            launcherPermisos.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else if (!gpsInicialAplicado) {
            gpsInicialAplicado = true
            obtenerUbicacionActual(context) { punto ->
                if (punto != null && estaEnAguascalientes(punto)) {
                    mapView.controller.animateTo(punto, 16.0, 400L)
                    appViewModel.actualizarUbicacion(punto.latitude, punto.longitude)
                }
            }
        }
    }

    val myLocationOverlay = remember(mapView) {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
    }

    DisposableEffect(permisosConcedidos, mapView) {
        if (permisosConcedidos) {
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

    // Escuchar el arrastre/movimiento del mapa para actualizar las coordenadas reales del pin central
    DisposableEffect(mapView) {
        val listener = object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                val centro = mapView.mapCenter
                appViewModel.actualizarUbicacion(centro.latitude, centro.longitude)
                return false
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                val centro = mapView.mapCenter
                appViewModel.actualizarUbicacion(centro.latitude, centro.longitude)
                return false
            }
        }
        mapView.addMapListener(listener)
        onDispose {
            mapView.removeMapListener(listener)
        }
    }

    // Geocodificación inversa con debounce cuando cambian las coordenadas
    LaunchedEffect(borrador.latitud, borrador.longitud) {
        delay(500L)
        val direccion = obtenerDireccionDesdeCoordenadas(
            context,
            borrador.latitud,
            borrador.longitud
        )
        if (!direccion.isNullOrBlank()) {
            appViewModel.actualizarUbicacionTexto(direccion)
        }
    }

    val ejecutarBusquedaDireccion = {
        val q = busquedaTexto.trim()
        if (q.isNotBlank()) {
            keyboardController?.hide()
            scope.launch {
                val resultado = buscarCoordenadasPorTexto(context, q)
                if (resultado != null) {
                    val (punto, direccion) = resultado
                    mapView.controller.animateTo(punto, 16.0, 600L)
                    appViewModel.actualizarUbicacion(punto.latitude, punto.longitude, direccion)
                } else {
                    appViewModel.actualizarUbicacionTexto(q)
                    Toast.makeText(
                        context,
                        context.getString(R.string.location_toast_addr_fallback),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    Scaffold(
        containerColor = EcoFondoGris,
        bottomBar = { EcoBottomNavBar(navController = navController, selectedIndex = 2) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            EcoTopBar(
                titulo = stringResource(R.string.location_title),
                inicialesUsuario = iniciales,
                reportesCount = reportes.size,
                onPerfilClick = { navegarTabPrincipal(navController, Rutas.PERFIL) }
            )

            // Contenedor de Mapa Real OpenStreetMap
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                // Pin fijo en el centro del mapa (mientras el usuario arrastra el mapa debajo)
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = EcoVerdeOscuro,
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = stringResource(R.string.location_drag_map),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFFEA580C), CircleShape)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = "Marcador de Ubicación",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // Buscador de dirección flotante
                OutlinedTextField(
                    value = busquedaTexto,
                    onValueChange = { busquedaTexto = it },
                    placeholder = { Text(stringResource(R.string.location_search_hint), color = Color.Gray, fontSize = 13.sp) },
                    trailingIcon = {
                        IconButton(onClick = ejecutarBusquedaDireccion) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar ubicación",
                                tint = EcoVerdeOscuro
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { ejecutarBusquedaDireccion() }),
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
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

                // Botones flotantes (GPS y Capas)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 16.dp, top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FloatingActionButton(
                        onClick = {
                            if (!permisosConcedidos) {
                                launcherPermisos.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                obtenerUbicacionActual(context) { punto ->
                                    if (punto != null && estaEnAguascalientes(punto)) {
                                        mapView.controller.animateTo(punto, 16.5, 500L)
                                        appViewModel.actualizarUbicacion(punto.latitude, punto.longitude)
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.location_toast_gps_updated),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        mapView.controller.animateTo(AGUASCALIENTES_CENTRO, 14.5, 500L)
                                        appViewModel.actualizarUbicacion(
                                            AGUASCALIENTES_CENTRO.latitude,
                                            AGUASCALIENTES_CENTRO.longitude,
                                            "Aguascalientes, Ags."
                                        )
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
                            contentDescription = "Capas del mapa",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Tarjeta inferior con detalle de ubicación y Confirmación real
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFFECFDF5), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Ubicación",
                                tint = EcoVerdeOscuro,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.location_selected_label),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EcoVerdeOscuro
                                )
                                Text(
                                    text = if (permisosConcedidos) stringResource(R.string.location_gps_active) else stringResource(R.string.location_manual_map),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = borrador.ubicacionTexto,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827),
                                maxLines = 2
                            )

                            Text(
                                text = stringResource(R.string.location_coords, "%.6f".format(borrador.latitud), "%.6f".format(borrador.longitud)),
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(Color(0xFFFEF3C7), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = stringResource(R.string.location_tip),
                                fontSize = 12.sp,
                                color = Color(0xFF92400E),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (!enviando) navController.popBackStack() },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            border = BorderStroke(1.dp, Color.LightGray),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.action_back), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            enabled = !enviando,
                            onClick = {
                                enviando = true
                                appViewModel.enviarReporte(
                                    context = context,
                                    onSuccess = {
                                        enviando = false
                                        reportConfirmado = true
                                    },
                                    onError = { errorMsg ->
                                        enviando = false
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EcoVerdeOscuro,
                                contentColor = Color.White
                            )
                        ) {
                            if (enviando) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(R.string.action_confirm), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (reportConfirmado) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text(stringResource(R.string.location_success_title), fontWeight = FontWeight.Bold) },
                text = {
                    Text(stringResource(R.string.location_success_body))
                },
                confirmButton = {
                    Button(
                        onClick = {
                            reportConfirmado = false
                            navController.navigate(Rutas.INICIO) {
                                popUpTo(Rutas.INICIO) { inclusive = true }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EcoVerdeOscuro)
                    ) {
                        Text(stringResource(R.string.location_back_home))
                    }
                }
            )
        }
    }
}
