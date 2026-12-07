package com.example.proyecto

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class CategoriaReporte(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val etiqueta: String,
    val icono: ImageVector,
    val colorIcono: Color,
    val fondoIlustracion: Color
)

@Composable
fun NuevoReporteScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val perfil by appViewModel.perfil.collectAsState()
    val reportes by appViewModel.reportes.collectAsState()
    val borrador by appViewModel.borrador.collectAsState()
    var mostrarAyuda by remember { mutableStateOf(false) }

    val iniciales = perfil.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    val categorias = remember {
        listOf(
            CategoriaReporte(
                id = "residuos",
                titulo = "Residuos y contaminación",
                descripcion = "Basurales a cielo abierto, falta de recolección o residuos peligrosos.",
                etiqueta = "Frecuente",
                icono = Icons.Default.Delete,
                colorIcono = Color(0xFFD97706),
                fondoIlustracion = Color(0xFFFEF3C7)
            ),
            CategoriaReporte(
                id = "agua",
                titulo = "Contaminación del agua",
                descripcion = "Vertido de líquidos, agua estancada o fugas en vía pública.",
                etiqueta = "Crítico",
                icono = Icons.Default.WaterDrop,
                colorIcono = Color(0xFF0284C7),
                fondoIlustracion = Color(0xFFE0F2FE)
            ),
            CategoriaReporte(
                id = "deforestacion",
                titulo = "Deforestación y tala",
                descripcion = "Tala indiscriminada de árboles o pérdida de espacios verdes.",
                etiqueta = "Urgente",
                icono = Icons.Default.Park,
                colorIcono = Color(0xFF15803D),
                fondoIlustracion = Color(0xFFDCFCE7)
            ),
            CategoriaReporte(
                id = "aire",
                titulo = "Calidad del aire",
                descripcion = "Emisiones de humo industriales, quema de basura o olores fuertes.",
                etiqueta = "Observación",
                icono = Icons.Default.Air,
                colorIcono = Color(0xFF4B5563),
                fondoIlustracion = Color(0xFFF3F4F6)
            )
        )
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
                titulo = "Nuevo Reporte",
                inicialesUsuario = iniciales,
                reportesCount = reportes.size,
                onPerfilClick = { navegarTabPrincipal(navController, Rutas.PERFIL) }
            )

            // Indicador de Paso (Paso 1 de 3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(EcoVerdeOscuro)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFE5E7EB))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFE5E7EB))
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Paso 1 de 3",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EcoVerdeOscuro
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color(0xFF1F2937)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "¿Qué está pasando?",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                }

                Text(
                    text = "Selecciona la categoría que mejor describa el problema ambiental para que podamos derivarlo a la autoridad correcta.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CATEGORÍAS PRINCIPALES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { mostrarAyuda = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Ayuda",
                            tint = EcoVerdeOscuro,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ayuda",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EcoVerdeOscuro
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categorias.forEach { cat ->
                        val estaSeleccionada = cat.id == borrador.categoriaId

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (estaSeleccionada) {
                                        appViewModel.seleccionarCategoria(null, "")
                                    } else {
                                        appViewModel.seleccionarCategoria(cat.id, cat.titulo)
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (estaSeleccionada) Color(0xFFF0FDF4) else Color.White
                            ),
                            border = BorderStroke(
                                width = if (estaSeleccionada) 2.dp else 1.dp,
                                color = if (estaSeleccionada) EcoVerdeOscuro else Color(0xFFF3F4F6)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(cat.fondoIlustracion),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = cat.icono,
                                        contentDescription = cat.titulo,
                                        tint = cat.colorIcono,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cat.titulo,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111827)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = cat.descripcion,
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF3F4F6)
                                    ) {
                                        Text(
                                            text = cat.etiqueta,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            modifier = Modifier.padding(
                                                horizontal = 8.dp,
                                                vertical = 3.dp
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = if (estaSeleccionada) EcoVerdeOscuro else Color.LightGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .width(160.dp)
                            .height(48.dp),
                        border = BorderStroke(1.dp, Color.LightGray),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray)
                    ) {
                        Text("Atrás", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            if (borrador.categoriaId != null) {
                                navController.navigate(Rutas.EVIDENCIA_REPORTE)
                            }
                        },
                        enabled = borrador.categoriaId != null,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EcoVerdeOscuro,
                            disabledContainerColor = Color(0xFFE5E7EB),
                            contentColor = Color.White,
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("Continuar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (mostrarAyuda) {
        AlertDialog(
            onDismissRequest = { mostrarAyuda = false },
            title = { Text("¿Cómo elegir una categoría?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "• Residuos: basura acumulada, escombro o desechos tóxicos.\n" +
                        "• Agua: fugas, aguas negras o contaminación de arroyos.\n" +
                        "• Deforestación: tala no autorizada o poda urgente.\n" +
                        "• Aire: quema de residuos, humo industrial u olores."
                )
            },
            confirmButton = {
                Button(
                    onClick = { mostrarAyuda = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoVerdeOscuro)
                ) {
                    Text("Entendido")
                }
            }
        )
    }
}
