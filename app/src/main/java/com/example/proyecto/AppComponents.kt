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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

val EcoVerdeOscuro = Color(0xFF0B3D2E)
val EcoVerdeTarjetas = Color(0xFF0D4B38)
val EcoFondoGris = Color(0xFFF8F9FA)

fun obtenerEstiloCategoria(categoria: String): Triple<ImageVector, Color, Color> {
    return when (categoria.lowercase()) {
        "agua" -> Triple(Icons.Default.WaterDrop, Color(0xFF0284C7), Color(0xFFE0F2FE))
        "residuos" -> Triple(Icons.Default.Delete, Color(0xFFD97706), Color(0xFFFEF3C7))
        "deforestacion" -> Triple(Icons.Default.Park, Color(0xFF15803D), Color(0xFFDCFCE7))
        "aire" -> Triple(Icons.Default.Air, Color(0xFF4B5563), Color(0xFFF3F4F6))
        else -> Triple(Icons.Default.Warning, Color(0xFFD97706), Color(0xFFFEF3C7))
    }
}

fun obtenerNombreCategoria(categoria: String): String {
    return when (categoria.lowercase()) {
        "agua" -> "Contaminación del agua"
        "residuos" -> "Residuos y contaminación"
        "deforestacion" -> "Deforestación y tala"
        "aire" -> "Calidad del aire"
        else -> "Incidente ambiental"
    }
}

fun obtenerEstiloEstado(estado: String): Pair<Color, Color> {
    return when (estado.uppercase()) {
        "EN CURSO" -> Pair(Color(0xFFEBF3FE), Color(0xFF1D61E7))
        "RESUELTO" -> Pair(Color(0xFFE8F5E9), Color(0xFF2E7D32))
        else -> Pair(Color(0xFFFDF3E7), Color(0xFFB86E00))
    }
}

fun navegarTabPrincipal(navController: NavController, rutaDestino: String) {
    navController.navigate(rutaDestino) {
        popUpTo(Rutas.INICIO) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun EcoBottomNavBar(
    navController: NavController,
    selectedIndex: Int
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = EcoVerdeOscuro,
        selectedTextColor = EcoVerdeOscuro,
        unselectedIconColor = Color.Gray,
        unselectedTextColor = Color.Gray,
        indicatorColor = Color(0xFFE8F5E9)
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedIndex == 0,
            onClick = {
                if (selectedIndex != 0) navegarTabPrincipal(navController, Rutas.INICIO)
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            label = { Text("Inicio", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedIndex == 1,
            onClick = {
                if (selectedIndex != 1) navegarTabPrincipal(navController, Rutas.MAPA_LOCAL)
            },
            icon = { Icon(Icons.Default.Map, contentDescription = "Mapa") },
            label = { Text("Mapa", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedIndex == 2,
            onClick = {
                if (selectedIndex != 2) navegarTabPrincipal(navController, Rutas.REPORTES)
            },
            icon = { Icon(Icons.Default.Description, contentDescription = "Reportes") },
            label = { Text("Reportes", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedIndex == 3,
            onClick = {
                if (selectedIndex != 3) navegarTabPrincipal(navController, Rutas.PERFIL)
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
            label = { Text("Perfil", fontSize = 11.sp) },
            colors = itemColors
        )
    }
}

@Composable
fun EcoTopBar(
    titulo: String,
    inicialesUsuario: String = "",
    reportesCount: Int = 0,
    onPerfilClick: () -> Unit
) {
    var mostrarNotificaciones by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(48.dp))

        Text(
            text = titulo,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                IconButton(onClick = { mostrarNotificaciones = true }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = Color(0xFF374151)
                    )
                }
                if (reportesCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.Red, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(36.dp)
                    .clickable { onPerfilClick() },
                shape = CircleShape,
                color = Color(0xFFE8F5E9),
                border = BorderStroke(1.dp, EcoVerdeOscuro)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (inicialesUsuario.isNotBlank()) {
                        Text(
                            text = inicialesUsuario,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EcoVerdeOscuro
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil",
                            tint = EcoVerdeOscuro
                        )
                    }
                }
            }
        }
    }

    if (mostrarNotificaciones) {
        AlertDialog(
            onDismissRequest = { mostrarNotificaciones = false },
            title = { Text("Actividad Reciente", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (reportesCount > 0) {
                        "Tienes $reportesCount reportes activos en seguimiento dentro de la comunidad EcoRescate."
                    } else {
                        "No hay notificaciones nuevas por el momento."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = { mostrarNotificaciones = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoVerdeOscuro)
                ) {
                    Text("Entendido")
                }
            }
        )
    }
}

@Composable
fun ReporteDetalleDialog(
    reporte: ReporteFirestore,
    onDismiss: () -> Unit
) {
    val (estadoFondo, estadoColor) = obtenerEstiloEstado(reporte.estado)
    val bitmaps = remember(reporte.fotosBase64) {
        reporte.fotosBase64.mapNotNull { decodificarBase64Bitmap(it) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = estadoFondo
                ) {
                    Text(
                        text = reporte.estado.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = estadoColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = reporte.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Categoría: ${obtenerNombreCategoria(reporte.categoria)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EcoVerdeOscuro
                )

                if (reporte.descripcion.isNotBlank()) {
                    Text(
                        text = reporte.descripcion,
                        fontSize = 13.sp,
                        color = Color(0xFF374151)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = reporte.ubicacionTexto,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = reporte.fechaText,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (reporte.autorNombre.isNotBlank()) {
                    Text(
                        text = "Reportado por: ${reporte.autorNombre}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (bitmaps.isNotEmpty()) {
                    Text(
                        text = "Evidencia adjunta:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bitmaps) { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Foto del reporte",
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EcoVerdeOscuro)
            ) {
                Text("Cerrar")
            }
        }
    )
}
