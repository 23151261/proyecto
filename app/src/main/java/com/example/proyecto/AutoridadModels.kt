package com.example.proyecto

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AdminScreenRoute {
    DASHBOARD,
    MAPA_ZONAS,
    DETALLE_PUNTO,
    ORDEN_INSPECCION,
    REPORTES_LISTA
}

enum class CategoriaEspacial(
    val tituloTab: String,
    val tituloAnalisis: String,
    val etiquetaMapa: String
) {
    RESIDUOS("Residuos", "Residuos Sólidos", "RESIDUOS"),
    AGUA("Agua", "Calidad del Agua", "AGUA"),
    AIRE("Aire", "Calidad del Aire", "AIRE")
}

data class PuntoCalienteItem(
    val id: String,
    val titulo: String,
    val categoriaEspacial: CategoriaEspacial,
    val categoriaEtiqueta: String,
    val prioridad: String, // "Alta", "Media", "Baja"
    val reportesCount: Int,
    val tendenciaText: String,
    val tendenciaPositiva: Boolean,
    val latitud: Double,
    val longitud: Double,
    val ubicacionTexto: String,
    val descripcion: String,
    val estado: String,
    val fechaText: String,
    val reporteOriginal: ReporteFirestore? = null
)

data class IndicadorCategoriaItem(
    val titulo: String,
    val porcentaje: Int,
    val colorHex: Long,
    val esAgua: Boolean = false,
    val esAire: Boolean = false
)

fun formatearEntero(valor: Int): String {
    return NumberFormat.getIntegerInstance(Locale.US).format(valor)
}

fun formatearCodigoReporte(reporte: ReporteFirestore, index: Int): String {
    val sufijo = reporte.id.filter { it.isDigit() }.takeLast(4)
    val numero = if (sufijo.length >= 3) sufijo else (9021 - index * 3).coerceAtLeast(1001).toString()
    return "REP-$numero"
}

fun categoriaEspacialDeReporte(categoria: String): CategoriaEspacial {
    val c = categoria.lowercase()
    return when {
        c.contains("agua") || c.contains("water") || c.contains("hídric") || c.contains("hidric") -> CategoriaEspacial.AGUA
        c.contains("aire") || c.contains("air") || c.contains("humo") || c.contains("emision") -> CategoriaEspacial.AIRE
        else -> CategoriaEspacial.RESIDUOS
    }
}

fun etiquetaCortaCategoria(categoria: String): String {
    return when (categoria.lowercase()) {
        "agua" -> "Calidad del Agua"
        "aire" -> "Contaminación Aire"
        "residuos" -> "Residuos Sólidos"
        "deforestacion" -> "Tala y Deforestación"
        "ruido" -> "Contaminación Acústica"
        else -> categoria.replaceFirstChar { it.uppercase() }.ifBlank { "Incidente Ambiental" }
    }
}

fun obtenerPuntosCalientesParaCategoria(
    categoria: CategoriaEspacial,
    reportes: List<ReporteFirestore>
): List<PuntoCalienteItem> {
    val reales = reportes
        .filter { categoriaEspacialDeReporte(it.categoria) == categoria }
        .groupBy { it.ubicacionTexto.ifBlank { it.titulo } }
        .entries
        .mapIndexed { idx, (zona, lista) ->
            val primero = lista.first()
            val pendientes = lista.count { it.estado.equals("PENDIENTE", true) }
            val prioridad = when {
                pendientes >= 2 || primero.estado.equals("PENDIENTE", true) -> "Alta"
                primero.estado.equals("EN CURSO", true) -> "Media"
                else -> "Baja"
            }
            val tendenciaPct = when (prioridad) {
                "Alta" -> "+${12 - (idx % 5)}%"
                "Media" -> "-5%"
                else -> "-8%"
            }
            PuntoCalienteItem(
                id = primero.id,
                titulo = primero.titulo.ifBlank { zona },
                categoriaEspacial = categoria,
                categoriaEtiqueta = when (categoria) {
                    CategoriaEspacial.RESIDUOS -> "RESIDUOS SÓLIDOS"
                    CategoriaEspacial.AGUA -> "CONTAMINACIÓN HÍDRICA"
                    CategoriaEspacial.AIRE -> "CALIDAD DEL AIRE"
                },
                prioridad = prioridad,
                reportesCount = lista.size,
                tendenciaText = tendenciaPct,
                tendenciaPositiva = tendenciaPct.startsWith("+"),
                latitud = primero.latitud,
                longitud = primero.longitud,
                ubicacionTexto = primero.ubicacionTexto.ifBlank { "Aguascalientes, Ags." },
                descripcion = primero.descripcion.ifBlank {
                    "Concentración de incidentes reportados por ciudadanos en esta zona."
                },
                estado = primero.estado,
                fechaText = primero.fechaText,
                reporteOriginal = primero
            )
        }

    val referencia = puntosReferenciaPorCategoria(categoria)
    return if (reales.isNotEmpty()) {
        (reales + referencia.filter { ref -> reales.none { it.titulo.equals(ref.titulo, true) } }).take(5)
    } else {
        referencia
    }
}

fun puntoCalienteDesdeReporte(reporte: ReporteFirestore): PuntoCalienteItem {
    val cat = categoriaEspacialDeReporte(reporte.categoria)
    val prioridad = when {
        reporte.estado.equals("PENDIENTE", true) -> "Alta"
        reporte.estado.equals("EN CURSO", true) -> "Media"
        else -> "Baja"
    }
    return PuntoCalienteItem(
        id = reporte.id,
        titulo = reporte.titulo,
        categoriaEspacial = cat,
        categoriaEtiqueta = when (cat) {
            CategoriaEspacial.RESIDUOS -> "RESIDUOS SÓLIDOS"
            CategoriaEspacial.AGUA -> "CONTAMINACIÓN HÍDRICA"
            CategoriaEspacial.AIRE -> "CALIDAD DEL AIRE"
        },
        prioridad = prioridad,
        reportesCount = 1,
        tendenciaText = if (prioridad == "Alta") "+12%" else "-5%",
        tendenciaPositiva = prioridad == "Alta",
        latitud = reporte.latitud,
        longitud = reporte.longitud,
        ubicacionTexto = reporte.ubicacionTexto.ifBlank { "Aguascalientes, Ags." },
        descripcion = reporte.descripcion.ifBlank {
            "Reporte ciudadano registrado en ${reporte.ubicacionTexto}."
        },
        estado = reporte.estado,
        fechaText = reporte.fechaText,
        reporteOriginal = reporte
    )
}

private fun puntosReferenciaPorCategoria(categoria: CategoriaEspacial): List<PuntoCalienteItem> {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> listOf(
            PuntoCalienteItem(
                id = "demo_res_cedazo",
                titulo = "Parque Cedazo",
                categoriaEspacial = CategoriaEspacial.RESIDUOS,
                categoriaEtiqueta = "RESIDUOS SÓLIDOS",
                prioridad = "Alta",
                reportesCount = 42,
                tendenciaText = "+12%",
                tendenciaPositiva = true,
                latitud = 21.8648,
                longitud = -102.2647,
                ubicacionTexto = "Av. Aguascalientes Oriente, Sector Sur-Oriente",
                descripcion = "Acumulación recurrente de residuos sólidos urbanos y escombro en el perímetro de acceso oriente del parque.",
                estado = "PENDIENTE",
                fechaText = "Actualizado hoy"
            ),
            PuntoCalienteItem(
                id = "demo_res_heroes",
                titulo = "Parque Héroes",
                categoriaEspacial = CategoriaEspacial.RESIDUOS,
                categoriaEtiqueta = "CONTAMINACIÓN HÍDRICA",
                prioridad = "Media",
                reportesCount = 28,
                tendenciaText = "-5%",
                tendenciaPositiva = false,
                latitud = 21.8842,
                longitud = -102.2759,
                ubicacionTexto = "Col. Héroes, Zona Centro-Oriente",
                descripcion = "Presencia de desechos plásticos y obstrucción parcial en alcantarillado pluvial tras lluvias recientes.",
                estado = "EN CURSO",
                fechaText = "Hace 3 horas"
            ),
            PuntoCalienteItem(
                id = "demo_res_industrial",
                titulo = "Zona Industrial Norte",
                categoriaEspacial = CategoriaEspacial.RESIDUOS,
                categoriaEtiqueta = "CALIDAD DEL AIRE",
                prioridad = "Alta",
                reportesCount = 56,
                tendenciaText = "+8%",
                tendenciaPositiva = true,
                latitud = 21.9285,
                longitud = -102.2902,
                ubicacionTexto = "Corredor Industrial Norte, Carretera 45",
                descripcion = "Incremento atípico de reportes por quema de embalajes y disposición irregular en lotes baldíos.",
                estado = "PENDIENTE",
                fechaText = "Hace 1 hora"
            )
        )

        CategoriaEspacial.AGUA -> listOf(
            PuntoCalienteItem(
                id = "demo_agua_heroes",
                titulo = "Parque Héroes",
                categoriaEspacial = CategoriaEspacial.AGUA,
                categoriaEtiqueta = "CONTAMINACIÓN HÍDRICA",
                prioridad = "Alta",
                reportesCount = 34,
                tendenciaText = "+14%",
                tendenciaPositiva = true,
                latitud = 21.8842,
                longitud = -102.2759,
                ubicacionTexto = "Canal y Parque Héroes, Ribera Oriente",
                descripcion = "Reportes ciudadanos de turbidez, espuma superficial y olores en escurrimientos del canal cercano.",
                estado = "PENDIENTE",
                fechaText = "Hace 45 min"
            ),
            PuntoCalienteItem(
                id = "demo_agua_sanpedro",
                titulo = "Ribera Sur · Río San Pedro",
                categoriaEspacial = CategoriaEspacial.AGUA,
                categoriaEtiqueta = "CONTAMINACIÓN HÍDRICA",
                prioridad = "Alta",
                reportesCount = 47,
                tendenciaText = "+9%",
                tendenciaPositiva = true,
                latitud = 21.8565,
                longitud = -102.3132,
                ubicacionTexto = "Cauce Río San Pedro, Sector Sur",
                descripcion = "Detección de descargas irregulares en margen sur y acumulación de sedimentos que reducen la oxigenación.",
                estado = "PENDIENTE",
                fechaText = "Hoy, 10:20"
            ),
            PuntoCalienteItem(
                id = "demo_agua_gringos",
                titulo = "Presa Los Gringos",
                categoriaEspacial = CategoriaEspacial.AGUA,
                categoriaEtiqueta = "CALIDAD DEL AGUA",
                prioridad = "Media",
                reportesCount = 19,
                tendenciaText = "-6%",
                tendenciaPositiva = false,
                latitud = 21.8794,
                longitud = -102.2535,
                ubicacionTexto = "Parque El Cedazo / Presa Los Gringos",
                descripcion = "Monitoreo preventivo por proliferación de lirio acuático y residuos arrastrados hacia la compuerta.",
                estado = "EN CURSO",
                fechaText = "Ayer"
            )
        )

        CategoriaEspacial.AIRE -> listOf(
            PuntoCalienteItem(
                id = "demo_aire_industrial",
                titulo = "Zona Industrial Norte",
                categoriaEspacial = CategoriaEspacial.AIRE,
                categoriaEtiqueta = "CALIDAD DEL AIRE",
                prioridad = "Alta",
                reportesCount = 56,
                tendenciaText = "+15%",
                tendenciaPositiva = true,
                latitud = 21.9285,
                longitud = -102.2902,
                ubicacionTexto = "Parque Industrial del Valle, Norte",
                descripcion = "Concentración elevada de material particulado PM10 y columnas visibles de humo en horario matutino.",
                estado = "PENDIENTE",
                fechaText = "Hace 30 min"
            ),
            PuntoCalienteItem(
                id = "demo_aire_centro",
                titulo = "Corredor Av. López Mateos",
                categoriaEspacial = CategoriaEspacial.AIRE,
                categoriaEtiqueta = "EMISIONES VEHICULARES",
                prioridad = "Media",
                reportesCount = 31,
                tendenciaText = "+4%",
                tendenciaPositiva = true,
                latitud = 21.8818,
                longitud = -102.2958,
                ubicacionTexto = "Zona Centro, Av. Adolfo López Mateos",
                descripcion = "Congestionamiento vehicular continuo con picos de CO2 y ozono entre las 13:00 y 18:00 horas.",
                estado = "EN CURSO",
                fechaText = "Hoy, 14:15"
            ),
            PuntoCalienteItem(
                id = "demo_aire_oriente",
                titulo = "Línea Verde Oriente",
                categoriaEspacial = CategoriaEspacial.AIRE,
                categoriaEtiqueta = "QUEMA A CIELO ABIERTO",
                prioridad = "Alta",
                reportesCount = 24,
                tendenciaText = "-3%",
                tendenciaPositiva = false,
                latitud = 21.8746,
                longitud = -102.2448,
                ubicacionTexto = "Vistas de Oriente / Línea Verde",
                descripcion = "Incidentes intermitentes de quema de pastizal y residuos en terrenos periféricos.",
                estado = "PENDIENTE",
                fechaText = "Ayer"
            )
        )
    }
}

fun indicadoresPorCategoriaEspacial(categoria: CategoriaEspacial): List<IndicadorCategoriaItem> {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> listOf(
            IndicadorCategoriaItem("Recolección", 84, 0xFF0B3D2E),
            IndicadorCategoriaItem("Pureza Agua", 62, 0xFF0C4A6E, esAgua = true)
        )
        CategoriaEspacial.AGUA -> listOf(
            IndicadorCategoriaItem("Pureza Agua", 62, 0xFF0C4A6E, esAgua = true),
            IndicadorCategoriaItem("Drenaje Pluvial", 78, 0xFF0B3D2E, esAgua = true)
        )
        CategoriaEspacial.AIRE -> listOf(
            IndicadorCategoriaItem("Aire Limpio", 71, 0xFF0B3D2E, esAire = true),
            IndicadorCategoriaItem("Control Emisiones", 65, 0xFF0C4A6E, esAire = true)
        )
    }
}

fun recomendacionPorCategoriaEspacial(categoria: CategoriaEspacial): String {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS ->
            "Se detectó un incremento atípico de reportes en la Zona Industrial Norte y Parque Cedazo. Se recomienda desplegar brigada de inspección."
        CategoriaEspacial.AGUA ->
            "Se registró un aumento de turbidez y descargas irregulares en Parque Héroes y Ribera Sur. Se recomienda inspección hidráulica y muestreo."
        CategoriaEspacial.AIRE ->
            "Se detectaron picos de material particulado en la Zona Industrial Norte. Se recomienda desplegar brigada de control de emisiones."
    }
}

fun accionesSugeridasPorCategoria(categoria: CategoriaEspacial): List<String> {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> listOf(
            "Levantamiento fotográfico",
            "Despliegue de cuadrilla de limpieza",
            "Notificación y sanción municipal",
            "Instalación de contenedores"
        )
        CategoriaEspacial.AGUA -> listOf(
            "Toma de muestras físico-químicas",
            "Inspección de descarga pluvial",
            "Clausura preventiva de vertido",
            "Desazolve y saneamiento"
        )
        CategoriaEspacial.AIRE -> listOf(
            "Medición de partículas PM2.5 / PM10",
            "Auditoría de filtros industriales",
            "Suspensión de quema a cielo abierto",
            "Acta de inspección ambiental"
        )
    }
}

fun generarFechaSugerida(diasOffset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, diasOffset)
    return SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-MX")).format(cal.time)
}

fun exportarResumenAdminPdf(
    context: Context,
    reportes: List<ReporteFirestore>,
    ordenes: List<OrdenInspeccionFirestore>
): Result<Unit> {
    return try {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#0B3D2E")
            textSize = 20f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#4B5563")
            textSize = 11f
        }
        val sectionPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#111827")
            textSize = 14f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#374151")
            textSize = 11f
        }
        val linePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#E5E7EB")
            strokeWidth = 1f
        }

        var y = 48f
        canvas.drawText("EcoRescate · Reporte Ejecutivo Ambiental", 40f, y, titlePaint)
        y += 20f
        val fechaGen = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-MX")).format(Date())
        canvas.drawText("Generado por Portal de Autoridades · $fechaGen", 40f, y, subtitlePaint)
        y += 14f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 24f

        val pendientes = reportes.count { it.estado.equals("PENDIENTE", true) }
        val enCurso = reportes.count { it.estado.equals("EN CURSO", true) }
        val resueltos = reportes.count { it.estado.equals("RESUELTO", true) }

        canvas.drawText("Resumen de Indicadores", 40f, y, sectionPaint)
        y += 20f
        canvas.drawText("• Reportes Totales: ${reportes.size}", 48f, y, bodyPaint); y += 16f
        canvas.drawText("• Críticos Pendientes: $pendientes", 48f, y, bodyPaint); y += 16f
        canvas.drawText("• En Atención: $enCurso", 48f, y, bodyPaint); y += 16f
        canvas.drawText("• Resueltos: $resueltos", 48f, y, bodyPaint); y += 16f
        canvas.drawText("• Órdenes de Inspección Emitidas: ${ordenes.size}", 48f, y, bodyPaint); y += 26f

        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 24f
        canvas.drawText("Alertas Recientes", 40f, y, sectionPaint)
        y += 20f

        if (reportes.isEmpty()) {
            canvas.drawText("Sin reportes ciudadanos registrados en el sistema.", 48f, y, bodyPaint)
            y += 20f
        } else {
            reportes.take(16).forEachIndexed { idx, rep ->
                if (y > 790f) return@forEachIndexed
                val codigo = formatearCodigoReporte(rep, idx)
                val linea = "$codigo | ${etiquetaCortaCategoria(rep.categoria)} | ${rep.estado} | ${rep.ubicacionTexto.take(32)}"
                canvas.drawText(linea, 44f, y, bodyPaint)
                y += 16f
            }
        }

        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val pdfFile = File(dir, "EcoRescate_Panel_Autoridades_${System.currentTimeMillis()}.pdf")
        FileOutputStream(pdfFile).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte Ejecutivo EcoRescate")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Exportar reporte PDF"))
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
