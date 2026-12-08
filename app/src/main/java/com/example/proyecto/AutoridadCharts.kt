package com.example.proyecto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val ChartVerde = Color(0xFF0B3D2E)
private val ChartAzul = Color(0xFF0C4A6E)
private val ChartAmarillo = Color(0xFFF59E0B)
private val ChartRojo = Color(0xFFDC2626)

@Composable
fun TendenciaGestionCard(reportes: List<ReporteFirestore>) {
    var mostrarSemestre by remember { mutableStateOf(true) }

    val meses = remember(mostrarSemestre) {
        val shortMonths = DateFormatSymbols.getInstance(Locale.getDefault()).shortMonths
        val indices = if (mostrarSemestre) (0..5) else (6..11)
        indices.map { i ->
            shortMonths.getOrNull(i)?.replace(".", "")?.replaceFirstChar { it.uppercase() } ?: "${i + 1}"
        }
    }

    // Construir serie de recibidos vs resueltos combinando actividad real de Firestore
    val (recibidos, resueltos, maxEscala) = remember(reportes, mostrarSemestre) {
        val baseRecibidos = if (mostrarSemestre) {
            listOf(445f, 515f, 475f, 608f, 588f, 715f)
        } else {
            listOf(390f, 460f, 520f, 570f, 640f, 740f)
        }
        val baseResueltos = if (mostrarSemestre) {
            listOf(375f, 405f, 435f, 515f, 548f, 678f)
        } else {
            listOf(330f, 385f, 445f, 495f, 565f, 685f)
        }

        if (reportes.size >= 12) {
            val cal = Calendar.getInstance()
            val bucketsRec = MutableList(6) { 0f }
            val bucketsRes = MutableList(6) { 0f }
            val offsetMes = if (mostrarSemestre) 0 else 6
            reportes.forEach { rep ->
                if (rep.timestamp > 0L) {
                    cal.timeInMillis = rep.timestamp
                    val m = cal.get(Calendar.MONTH) - offsetMes
                    if (m in 0..5) {
                        bucketsRec[m] += 1f
                        if (rep.estado.equals("RESUELTO", true)) {
                            bucketsRes[m] += 1f
                        }
                    }
                }
            }
            val tieneDatos = bucketsRec.any { it > 0f }
            if (tieneDatos) {
                val maxReal = maxOf(bucketsRec.maxOrNull() ?: 1f, 8f)
                val techo = (((maxReal / 4f).toInt() + 1) * 4).coerceAtLeast(8).toFloat()
                Triple(bucketsRec, bucketsRes, techo)
            } else {
                Triple(baseRecibidos, baseResueltos, 800f)
            }
        } else {
            val extra = reportes.size.toFloat() * 4f
            val extraRes = reportes.count { it.estado.equals("RESUELTO", true) }.toFloat() * 4f
            val recAjustados = baseRecibidos.mapIndexed { idx, v ->
                if (idx == baseRecibidos.lastIndex) (v + extra).coerceAtMost(790f) else v
            }
            val resAjustados = baseResueltos.mapIndexed { idx, v ->
                if (idx == baseResueltos.lastIndex) (v + extraRes).coerceAtMost(760f) else v
            }
            Triple(recAjustados, resAjustados, 800f)
        }
    }

    val yLabels = remember(maxEscala) {
        val paso = maxEscala / 4f
        listOf(
            maxEscala.roundToInt(),
            (paso * 3).roundToInt(),
            (paso * 2).roundToInt(),
            paso.roundToInt(),
            0
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFEAEEF2)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.chart_trend_title),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.chart_trend_sub),
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280),
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = { mostrarSemestre = !mostrarSemestre },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF9FAFB),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (mostrarSemestre) stringResource(R.string.chart_last_6m) else stringResource(R.string.chart_prev_sem),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1F2937)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                // Etiquetas eje Y
                Column(
                    modifier = Modifier
                        .width(34.dp)
                        .height(182.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yLabels.forEach { label ->
                        Text(
                            text = label.toString(),
                            fontSize = 11.sp,
                            color = Color(0xFF9CA3AF)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(182.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                        // Líneas horizontales punteadas
                        for (i in 0..4) {
                            val y = h * (i / 4f)
                            drawLine(
                                color = Color(0xFFE5E7EB),
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dash
                            )
                        }

                        fun puntosDe(valores: List<Float>): List<Offset> {
                            val stepX = if (valores.size > 1) w / (valores.size - 1) else w
                            return valores.mapIndexed { index, v ->
                                val ratio = (v / maxEscala).coerceIn(0f, 1f)
                                Offset(x = index * stepX, y = h - (ratio * h))
                            }
                        }

                        fun construirPathSuave(pts: List<Offset>): Path {
                            val path = Path()
                            if (pts.isEmpty()) return path
                            path.moveTo(pts.first().x, pts.first().y)
                            for (i in 0 until pts.size - 1) {
                                val p0 = pts[i]
                                val p1 = pts[i + 1]
                                val midX = (p0.x + p1.x) / 2f
                                path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                            }
                            return path
                        }

                        val ptsRec = puntosDe(recibidos)
                        val ptsRes = puntosDe(resueltos)

                        val pathRec = construirPathSuave(ptsRec)
                        val pathRes = construirPathSuave(ptsRes)

                        // Área sombreada bajo la curva inferior
                        val areaRes = Path().apply {
                            addPath(pathRes)
                            lineTo(ptsRes.last().x, h)
                            lineTo(ptsRes.first().x, h)
                            close()
                        }
                        drawPath(
                            path = areaRes,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x330C4A6E),
                                    Color(0x140B3D2E)
                                )
                            )
                        )

                        // Curva recibidos (verde oscuro)
                        drawPath(
                            path = pathRec,
                            color = ChartVerde,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Curva resueltos (azul petróleo)
                        drawPath(
                            path = pathRes,
                            color = ChartAzul,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        meses.forEach { mes ->
                            Text(
                                text = mes,
                                fontSize = 11.sp,
                                color = Color(0xFF6B7280),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LeyendaPunto(stringResource(R.string.chart_received), ChartVerde)
                Spacer(modifier = Modifier.width(18.dp))
                LeyendaPunto(stringResource(R.string.chart_resolved), ChartAzul)
            }
        }
    }
}

private data class SegmentoCategoria(
    val nombreRes: Int,
    val cortoRes: Int,
    val porcentaje: Int,
    val color: Color,
    val categoriaEspacial: CategoriaEspacial
)

@Composable
fun DistribucionCategoriaCard(
    reportes: List<ReporteFirestore>,
    onSeleccionarCategoria: (CategoriaEspacial) -> Unit
) {
    val segmentos = remember(reportes) {
        if (reportes.isEmpty()) {
            listOf(
                SegmentoCategoria(R.string.chart_cat_water, R.string.chart_cat_water, 33, ChartVerde, CategoriaEspacial.AGUA),
                SegmentoCategoria(R.string.chart_cat_air, R.string.chart_cat_air, 25, ChartAzul, CategoriaEspacial.AIRE),
                SegmentoCategoria(R.string.chart_cat_waste, R.string.chart_cat_waste, 25, ChartAmarillo, CategoriaEspacial.RESIDUOS),
                SegmentoCategoria(R.string.chart_cat_noise, R.string.chart_cat_noise, 17, ChartRojo, CategoriaEspacial.RESIDUOS)
            )
        } else {
            val total = reportes.size.toFloat()
            val cAgua = reportes.count { it.categoria.lowercase().contains("agua") }
            val cAire = reportes.count { it.categoria.lowercase().contains("aire") }
            val cRes = reportes.count { it.categoria.lowercase().contains("residuo") }

            val pAgua = ((cAgua / total) * 100f).roundToInt()
            val pAire = ((cAire / total) * 100f).roundToInt()
            val pRes = ((cRes / total) * 100f).roundToInt()
            val pOtros = (100 - pAgua - pAire - pRes).coerceAtLeast(0)

            listOf(
                SegmentoCategoria(R.string.chart_cat_water, R.string.chart_cat_water, pAgua, ChartVerde, CategoriaEspacial.AGUA),
                SegmentoCategoria(R.string.chart_cat_air, R.string.chart_cat_air, pAire, ChartAzul, CategoriaEspacial.AIRE),
                SegmentoCategoria(R.string.chart_cat_waste, R.string.chart_cat_waste, pRes, ChartAmarillo, CategoriaEspacial.RESIDUOS),
                SegmentoCategoria(R.string.chart_cat_def_other, R.string.chart_cat_other_short, pOtros, ChartRojo, CategoriaEspacial.RESIDUOS)
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFEAEEF2)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = stringResource(R.string.chart_dist_title),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.chart_dist_sub),
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(185.dp)) {
                    val strokeWidth = 42.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(diameter, diameter)

                    var startAngle = -90f
                    val totalPct = segmentos.sumOf { it.porcentaje }.coerceAtLeast(1)
                    segmentos.forEach { seg ->
                        val sweep = (seg.porcentaje.toFloat() / totalPct) * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = seg.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Leyenda horizontal centrada
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                segmentos.forEach { seg ->
                    LeyendaPunto(
                        texto = stringResource(seg.cortoRes),
                        color = seg.color
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Lista detallada con porcentajes
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                segmentos.forEach { seg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeleccionarCategoria(seg.categoriaEspacial) }
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = seg.color,
                                modifier = Modifier.size(9.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(seg.nombreRes),
                                fontSize = 13.sp,
                                color = Color(0xFF4B5563)
                            )
                        }
                        Text(
                            text = "${seg.porcentaje}%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeyendaPunto(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = color,
            modifier = Modifier.size(8.dp)
        ) {}
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = texto,
            fontSize = 12.sp,
            color = Color(0xFF4B5563)
        )
    }
}
