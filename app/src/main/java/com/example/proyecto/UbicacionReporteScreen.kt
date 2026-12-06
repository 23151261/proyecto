package com.example.proyecto

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import kotlin.math.roundToInt

private val VerdeOscuro = Color(0xFF0B3D2E)
private val FondoGris = Color(0xFFF8F9FA)

@Composable
fun UbicacionReporteScreen(navController: NavController) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var busquedaUbicacion by remember {
        mutableStateOf("Av Tecnológico, Instituto Tecnológico de Agua...")
    }
    var reportConfirmado by remember { mutableStateOf(false) }

    // Manejo de Permisos de Ubicación y Cámara
    var permisosConcedidos by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val ubicacionOk = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permisosConcedidos = ubicacionOk
    }

    LaunchedEffect(Unit) {
        if (!permisosConcedidos) {
            launcherPermisos.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.CAMERA
                )
            )
        }
    }

    // Coordenadas simuladas dinámicas al arrastrar
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val latitudBase = 21.87820135422561
    val longitudBase = -102.2609083753366

    val latitudActual = latitudBase + (offsetY * 0.00001)
    val longitudActual = longitudBase + (offsetX * 0.00001)

    Scaffold(
        containerColor = FondoGris,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        navController.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.INICIO) { inclusive = true }
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VerdeOscuro,
                        selectedTextColor = VerdeOscuro,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        navController.navigate(Rutas.MAPA_LOCAL)
                    },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Mapa") },
                    label = { Text("Mapa", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VerdeOscuro,
                        selectedTextColor = VerdeOscuro,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Reportes") },
                    label = { Text("Reportes", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VerdeOscuro,
                        selectedTextColor = VerdeOscuro,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VerdeOscuro,
                        selectedTextColor = VerdeOscuro,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. Encabezado Superior: Ubicación del Reporte
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(48.dp))

                Text(
                    text = "Ubicación del Reporte",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        IconButton(onClick = { /* Notificaciones */ }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notificaciones",
                                tint = Color(0xFF374151)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.Red, CircleShape)
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = Color(0xFFE5E7EB),
                        border = BorderStroke(1.dp, Color.White)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Perfil",
                                tint = Color(0xFF6B7280)
                            )
                        }
                    }
                }
            }

            // 2. Contenedor del Mapa Interactivo y Controles Flotantes
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFE2E8F0))
            ) {
                // Dibujo simulado del Mapa (Calles de Aguascalientes)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, _, _ ->
                                offsetX += pan.x
                                offsetY += pan.y
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height

                    // Fondo del mapa
                    drawRect(color = Color(0xFFE5E9F0))

                    // Manzanas / Zonas verdes del mapa
                    drawRoundRect(
                        color = Color(0xFFD1FAE5),
                        topLeft = Offset(width * 0.1f + offsetX, height * 0.1f + offsetY),
                        size = androidx.compose.ui.geometry.Size(200f, 150f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                    )
                    drawRoundRect(
                        color = Color(0xFFF3E8FF),
                        topLeft = Offset(width * 0.5f + offsetX, height * 0.2f + offsetY),
                        size = androidx.compose.ui.geometry.Size(220f, 180f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                    )

                    // Calles / Avenidas principales (Líneas azules y blancas)
                    val callePrincipal = Path().apply {
                        moveTo(0f + offsetX, height * 0.4f + offsetY)
                        lineTo(width + offsetX, height * 0.4f + offsetY)
                    }
                    drawPath(callePrincipal, color = Color(0xFF3B82F6), style = Stroke(width = 10f))

                    val anilloPeriferico = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                width * 0.1f + offsetX,
                                height * 0.15f + offsetY,
                                width * 0.9f + offsetX,
                                height * 0.75f + offsetY
                            )
                        )
                    }
                    drawPath(anilloPeriferico, color = Color(0xFF60A5FA), style = Stroke(width = 8f))

                    val avenidaDiagonal = Path().apply {
                        moveTo(width * 0.2f + offsetX, 0f + offsetY)
                        lineTo(width * 0.8f + offsetX, height + offsetY)
                    }
                    drawPath(avenidaDiagonal, color = Color(0xFF93C5FD), style = Stroke(width = 6f))
                }

                // Etiqueta Aguascalientes en el centro del mapa
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt() - 60) }
                ) {
                    Text(
                        text = "Aguascalientes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                }

                // Pin de Marcador Naranja en el Centro
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Insignia "ARRASTRAR MAPA"
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = VerdeOscuro,
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = "ARRASTRAR MAPA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))

                        // Marcador de Mapa Naranja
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

                // Buscador flotante en la parte superior izquierda del mapa
                OutlinedTextField(
                    value = busquedaUbicacion,
                    onValueChange = { busquedaUbicacion = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar ubicación",
                            tint = Color.Gray
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                // Botones Flotantes en la parte superior derecha del mapa
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 16.dp, top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón Mi Ubicación / GPS
                    FloatingActionButton(
                        onClick = {
                            offsetX = 0f
                            offsetY = 0f
                            if (!permisosConcedidos) {
                                launcherPermisos.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                Toast.makeText(
                                    context,
                                    "Ubicación GPS actualizada",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        containerColor = Color.White,
                        contentColor = VerdeOscuro,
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

                    // Botón Capas de Mapa
                    FloatingActionButton(
                        onClick = { /* Cambiar capa */ },
                        containerColor = Color.White,
                        contentColor = Color.DarkGray,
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

            // 3. Tarjeta / Hoja Inferior de Detalle de Ubicación Seleccionada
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Barra de agarre / Drag handle superior
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFD1D5DB))
                            .align(Alignment.CenterHorizontally)
                    )

                    // Información de Ubicación Seleccionada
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
                                tint = VerdeOscuro,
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
                                    text = "UBICACIÓN SELECCIONADA",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeOscuro
                                )

                                Text(
                                    text = "GPS Preciso",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = busquedaUbicacion,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827),
                                maxLines = 1
                            )

                            Text(
                                text = "Coordenadas: ${"%.6f".format(latitudActual)}, ${"%.6f".format(longitudActual)}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Banner de Advertencia / Instrucción Naranja
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Color(0xFFFEF3C7), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Información",
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = "Asegúrate de que el marcador naranja esté posicionado exactamente sobre el problema ambiental para una respuesta rápida.",
                                fontSize = 12.sp,
                                color = Color(0xFF92400E),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Botones Atrás y Confirmar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { navController.popBackStack() },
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
                                Text("Atrás", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                val currentUser = auth.currentUser
                                val uid = currentUser?.uid ?: ""

                                val nuevoReporteData = hashMapOf(
                                    "titulo" to "Reporte Ciudadano",
                                    "categoria" to "residuos",
                                    "descripcion" to "Reporte registrado en la app con ubicación GPS y evidencia.",
                                    "latitud" to latitudActual,
                                    "longitud" to longitudActual,
                                    "ubicacionTexto" to busquedaUbicacion,
                                    "estado" to "PENDIENTE",
                                    "fechaText" to "Hace un momento",
                                    "timestamp" to System.currentTimeMillis(),
                                    "autorUid" to uid
                                )

                                db.collection("reportes").add(nuevoReporteData)
                                if (uid.isNotEmpty()) {
                                    db.collection("users").document(uid).update(
                                        "ecoPuntos",
                                        com.google.firebase.firestore.FieldValue.increment(50)
                                    )
                                }
                                reportConfirmado = true
                            },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerdeOscuro,
                                contentColor = Color.White
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Confirmar", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

        // Diálogo de Éxito al Confirmar Reporte
        if (reportConfirmado) {
            AlertDialog(
                onDismissRequest = { reportConfirmado = false },
                title = { Text("¡Reporte Enviado con Éxito!", fontWeight = FontWeight.Bold) },
                text = {
                    Text("Tu reporte de contaminación ha sido registrado correctamente y derivado a las autoridades ambientales. ¡Ganaste +50 EcoPuntos!")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            reportConfirmado = false
                            navController.navigate(Rutas.INICIO) {
                                popUpTo(Rutas.INICIO) { inclusive = true }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeOscuro)
                    ) {
                        Text("Volver al Inicio")
                    }
                }
            )
        }
    }
}
