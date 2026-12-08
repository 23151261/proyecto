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
import androidx.compose.ui.res.stringResource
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
        "otro" -> Triple(Icons.Default.Warning, Color(0xFF7C3AED), Color(0xFFF3E8FF))
        else -> Triple(Icons.Default.Warning, Color(0xFF7C3AED), Color(0xFFF3E8FF))
    }
}

@Composable
fun obtenerNombreCategoria(categoria: String): String {
    return when (categoria.lowercase()) {
        "agua" -> stringResource(R.string.cat_water)
        "residuos" -> stringResource(R.string.cat_waste)
        "deforestacion" -> stringResource(R.string.cat_deforestation)
        "aire" -> stringResource(R.string.cat_air)
        "otro" -> stringResource(R.string.cat_other_option)
        else -> stringResource(R.string.cat_other)
    }
}

@Composable
fun obtenerEtiquetaEstado(estado: String): String {
    return when (estado.uppercase()) {
        "EN CURSO" -> stringResource(R.string.status_in_progress)
        "RESUELTO" -> stringResource(R.string.status_resolved)
        else -> stringResource(R.string.status_pending)
    }
}

@Composable
fun obtenerTituloReporteLocalizado(titulo: String, categoria: String = ""): String {
    val t = titulo.trim().lowercase()
    return when {
        t.contains("fuga de agua") || t.contains("water leak") || t.contains("漏水") -> stringResource(R.string.report_title_water_leak)
        t.contains("acumulación de residuos") || t.contains("acumulacion de residuos") || t.contains("waste accumulation") || t.contains("ゴミ") -> stringResource(R.string.report_title_waste_accumulation)
        t.contains("poda de árboles") || t.contains("poda de arboles") || t.contains("tree pruning") || t.contains("剪定") -> stringResource(R.string.report_title_tree_pruning)
        t.contains("reporte ciudadano") || t.contains("citizen report") || t.contains("市民報告") -> stringResource(R.string.report_title_citizen_report)
        t.contains("reporte ambiental") || t.contains("environmental report") || t.contains("環境報告") -> stringResource(R.string.report_title_env_report)
        t.contains("inspección ambiental") || t.contains("inspeccion ambiental") || t.contains("environmental inspection") || t.contains("環境調査") -> stringResource(R.string.vm_default_inspection_title)
        else -> if (t.isNotBlank()) titulo else obtenerNombreCategoria(categoria)
    }
}

@Composable
fun obtenerResponsableLocalizado(responsable: String): String {
    return when (responsable.trim().lowercase()) {
        "cuadrilla limpieza oriente", "east cleanup crew", "東部清掃チーム" -> stringResource(R.string.brig_waste_1)
        "brigada ambiental norte", "north environmental brigade", "北部環境対策班" -> stringResource(R.string.brig_waste_2)
        "inspector municipal 04", "municipal inspector 04", "市環境検査官 04" -> stringResource(R.string.brig_waste_3)
        "unidad hídrica 02", "unidad hidrica 02", "water unit 02", "水質対策ユニット 02" -> stringResource(R.string.brig_water_1)
        "laboratorio calidad agua", "water quality lab", "水質検査ラボ" -> stringResource(R.string.brig_water_2)
        "brigada saneamiento sur", "south sanitation brigade", "南部衛生対策班" -> stringResource(R.string.brig_water_3)
        "unidad atmosférica 01", "unidad atmosferica 01", "atmospheric unit 01", "大気監視ユニット 01" -> stringResource(R.string.brig_air_1)
        "inspección industrial norte", "inspeccion industrial norte", "north industrial inspection", "北部工業検査班" -> stringResource(R.string.brig_air_2)
        "brigada control emisiones", "emission control brigade", "排出規制対策班" -> stringResource(R.string.brig_air_3)
        else -> responsable
    }
}

@Composable
fun obtenerAccionLocalizada(accion: String): String {
    return when (accion.trim().lowercase()) {
        "levantamiento fotográfico", "levantamiento fotografico", "photographic documentation", "写真による現状記録" -> stringResource(R.string.act_waste_1)
        "despliegue de cuadrilla de limpieza", "cleanup crew deployment", "清掃チームの出動" -> stringResource(R.string.act_waste_2)
        "notificación y sanción municipal", "notificacion y sancion municipal", "municipal notice and fine", "自治体からの通知と罰則" -> stringResource(R.string.act_waste_3)
        "instalación de contenedores", "instalacion de contenedores", "container installation", "回収コンテナの設置" -> stringResource(R.string.act_waste_4)
        "toma de muestras físico-químicas", "toma de muestras fisico-quimicas", "physicochemical sampling", "物理化学的サンプリング" -> stringResource(R.string.act_water_1)
        "inspección de descarga pluvial", "inspeccion de descarga pluvial", "stormwater discharge inspection", "雨水排水口の点検" -> stringResource(R.string.act_water_2)
        "clausura preventiva de vertido", "preventive discharge closure", "排水の予防的停止措置" -> stringResource(R.string.act_water_3)
        "desazolve y saneamiento", "desilting and sanitation", "浚渫と衛生改善" -> stringResource(R.string.act_water_4)
        "medición de partículas pm2.5 / pm10", "medicion de particulas pm2.5 / pm10", "pm2.5 / pm10 particle measurement", "pm2.5 / pm10 粒子測定" -> stringResource(R.string.act_air_1)
        "auditoría de filtros industriales", "auditoria de filtros industriales", "industrial filter audit", "工場フィルター監査" -> stringResource(R.string.act_air_2)
        "suspensión de quema a cielo abierto", "suspension de quema a cielo abierto", "halt open-air burning", "野焼きの中止措置" -> stringResource(R.string.act_air_3)
        "acta de inspección ambiental", "acta de inspeccion ambiental", "environmental inspection report", "環境検査報告書の作成" -> stringResource(R.string.act_air_4)
        else -> accion
    }
}

@Composable
fun obtenerEtiquetaNivel(nivel: String): String {
    val n = nivel.lowercase()
    return when {
        n.contains("5") || n.contains("héroe") || n.contains("heroe") || n.contains("hero") -> stringResource(R.string.level_5)
        n.contains("4") || n.contains("guardián") || n.contains("guardian") -> stringResource(R.string.level_4)
        n.contains("3") || n.contains("protector") -> stringResource(R.string.level_3)
        n.contains("2") || n.contains("explorador") || n.contains("explorer") -> stringResource(R.string.level_2)
        else -> stringResource(R.string.level_1)
    }
}

@Composable
fun obtenerEtiquetaRol(rol: String): String {
    return when (rol.lowercase()) {
        "autoridad" -> stringResource(R.string.role_authority)
        else -> stringResource(R.string.role_citizen)
    }
}

@Composable
fun obtenerEtiquetaPrioridad(prioridad: String): String {
    return when (prioridad.uppercase()) {
        "BAJA" -> stringResource(R.string.priority_low)
        "MEDIA" -> stringResource(R.string.priority_medium)
        "ALTA" -> stringResource(R.string.priority_high)
        "CRÍTICA" -> stringResource(R.string.priority_critical)
        else -> prioridad
    }
}

@Composable
fun obtenerEtiquetaPrioridadCorta(prioridad: String): String {
    return when (prioridad.lowercase()) {
        "alta" -> stringResource(R.string.priority_short_high)
        "media" -> stringResource(R.string.priority_short_medium)
        "baja" -> stringResource(R.string.priority_short_low)
        else -> prioridad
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
            inclusive = false
            saveState = false
        }
        launchSingleTop = true
        restoreState = false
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
            icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.nav_home)) },
            label = { Text(stringResource(R.string.nav_home), fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedIndex == 1,
            onClick = {
                if (selectedIndex != 1) navegarTabPrincipal(navController, Rutas.MAPA_LOCAL)
            },
            icon = { Icon(Icons.Default.Map, contentDescription = stringResource(R.string.nav_map)) },
            label = { Text(stringResource(R.string.nav_map), fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedIndex == 2,
            onClick = {
                if (selectedIndex != 2) navegarTabPrincipal(navController, Rutas.REPORTES)
            },
            icon = { Icon(Icons.Default.Description, contentDescription = stringResource(R.string.nav_reports)) },
            label = { Text(stringResource(R.string.nav_reports), fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedIndex == 3,
            onClick = {
                if (selectedIndex != 3) navegarTabPrincipal(navController, Rutas.PERFIL)
            },
            icon = { Icon(Icons.Default.Person, contentDescription = stringResource(R.string.nav_profile)) },
            label = { Text(stringResource(R.string.nav_profile), fontSize = 11.sp) },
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
                        contentDescription = stringResource(R.string.cd_notifications),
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
                            contentDescription = stringResource(R.string.cd_profile),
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
            title = { Text(stringResource(R.string.notif_title), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (reportesCount > 0) {
                        stringResource(R.string.notif_active_reports, reportesCount)
                    } else {
                        stringResource(R.string.notif_none)
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = { mostrarNotificaciones = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoVerdeOscuro)
                ) {
                    Text(stringResource(R.string.action_understood))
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
                        text = obtenerEtiquetaEstado(reporte.estado),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = estadoColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = obtenerTituloReporteLocalizado(reporte.titulo, reporte.categoria),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.detail_category_prefix, obtenerNombreCategoria(reporte.categoria)),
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
                        text = reporte.fechaText.ifBlank { stringResource(R.string.recent_label) },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (reporte.autorNombre.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.detail_reported_by, reporte.autorNombre),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (bitmaps.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.detail_evidence_attached),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bitmaps) { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = stringResource(R.string.detail_report_photo_cd),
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
                Text(stringResource(R.string.action_close))
            }
        }
    )
}
