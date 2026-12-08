package com.example.proyecto

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.annotation.StringRes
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
    @StringRes val tituloTabRes: Int,
    @StringRes val tituloAnalisisRes: Int,
    @StringRes val etiquetaMapaRes: Int
) {
    RESIDUOS(R.string.esp_waste_tab, R.string.esp_waste_analysis, R.string.esp_waste_map),
    AGUA(R.string.esp_water_tab, R.string.esp_water_analysis, R.string.esp_water_map),
    AIRE(R.string.esp_air_tab, R.string.esp_air_analysis, R.string.esp_air_map)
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

fun etiquetaCortaCategoria(context: Context, categoria: String): String {
    return when (categoria.lowercase()) {
        "agua" -> context.getString(R.string.cat_short_water)
        "aire" -> context.getString(R.string.cat_short_air)
        "residuos" -> context.getString(R.string.cat_short_waste)
        "deforestacion" -> context.getString(R.string.cat_short_deforestation)
        "ruido" -> context.getString(R.string.cat_short_noise)
        "otro" -> context.getString(R.string.cat_short_other)
        else -> categoria.replaceFirstChar { it.uppercase() }.ifBlank { context.getString(R.string.cat_other) }
    }
}

fun obtenerPuntosCalientesParaCategoria(
    context: Context,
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
                titulo = if (primero.titulo.isNotBlank()) obtenerTituloReporteLocalizadoContext(context, primero.titulo, primero.categoria) else zona,
                categoriaEspacial = categoria,
                categoriaEtiqueta = context.getString(categoria.etiquetaMapaRes),
                prioridad = prioridad,
                reportesCount = lista.size,
                tendenciaText = tendenciaPct,
                tendenciaPositiva = tendenciaPct.startsWith("+"),
                latitud = primero.latitud,
                longitud = primero.longitud,
                ubicacionTexto = primero.ubicacionTexto.ifBlank { "Aguascalientes, Ags." },
                descripcion = primero.descripcion.ifBlank {
                    context.getString(R.string.hotspot_cluster_desc)
                },
                estado = primero.estado,
                fechaText = primero.fechaText,
                reporteOriginal = primero
            )
        }

    val referencia = puntosReferenciaPorCategoria(context, categoria)
    return if (reales.isNotEmpty()) {
        (reales + referencia.filter { ref -> reales.none { it.titulo.equals(ref.titulo, true) } }).take(5)
    } else {
        referencia
    }
}

fun obtenerTituloReporteLocalizadoContext(context: Context, titulo: String, categoria: String = ""): String {
    val t = titulo.trim().lowercase()
    return when {
        t.contains("fuga de agua") || t.contains("water leak") || t.contains("漏水") -> context.getString(R.string.report_title_water_leak)
        t.contains("acumulación de residuos") || t.contains("acumulacion de residuos") || t.contains("waste accumulation") || t.contains("ゴミ") -> context.getString(R.string.report_title_waste_accumulation)
        t.contains("poda de árboles") || t.contains("poda de arboles") || t.contains("tree pruning") || t.contains("剪定") -> context.getString(R.string.report_title_tree_pruning)
        t.contains("reporte ciudadano") || t.contains("citizen report") || t.contains("市民報告") -> context.getString(R.string.report_title_citizen_report)
        t.contains("reporte ambiental") || t.contains("environmental report") || t.contains("環境報告") -> context.getString(R.string.report_title_env_report)
        t.contains("inspección ambiental") || t.contains("inspeccion ambiental") || t.contains("environmental inspection") || t.contains("環境調査") -> context.getString(R.string.vm_default_inspection_title)
        else -> if (t.isNotBlank()) titulo else context.getString(R.string.cat_other)
    }
}

fun puntoCalienteDesdeReporte(context: Context, reporte: ReporteFirestore): PuntoCalienteItem {
    val cat = categoriaEspacialDeReporte(reporte.categoria)
    val prioridad = when {
        reporte.estado.equals("PENDIENTE", true) -> "Alta"
        reporte.estado.equals("EN CURSO", true) -> "Media"
        else -> "Baja"
    }
    return PuntoCalienteItem(
        id = reporte.id,
        titulo = obtenerTituloReporteLocalizadoContext(context, reporte.titulo, reporte.categoria),
        categoriaEspacial = cat,
        categoriaEtiqueta = context.getString(cat.etiquetaMapaRes),
        prioridad = prioridad,
        reportesCount = 1,
        tendenciaText = if (prioridad == "Alta") "+12%" else "-5%",
        tendenciaPositiva = prioridad == "Alta",
        latitud = reporte.latitud,
        longitud = reporte.longitud,
        ubicacionTexto = reporte.ubicacionTexto.ifBlank { "Aguascalientes, Ags." },
        descripcion = reporte.descripcion.ifBlank {
            context.getString(R.string.hotspot_citizen_desc, reporte.ubicacionTexto)
        },
        estado = reporte.estado,
        fechaText = reporte.fechaText,
        reporteOriginal = reporte
    )
}

private fun puntosReferenciaPorCategoria(context: Context, categoria: CategoriaEspacial): List<PuntoCalienteItem> {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> listOf(
            PuntoCalienteItem(
                id = "demo_res_cedazo",
                titulo = "Parque Cedazo",
                categoriaEspacial = CategoriaEspacial.RESIDUOS,
                categoriaEtiqueta = context.getString(R.string.esp_waste_map),
                prioridad = "Alta",
                reportesCount = 42,
                tendenciaText = "+12%",
                tendenciaPositiva = true,
                latitud = 21.8648,
                longitud = -102.2647,
                ubicacionTexto = "Av. Aguascalientes Oriente, Sector Sur-Oriente",
                descripcion = "Acumulación recurrente de residuos sólidos urbanos y escombro en el perímetro de acceso oriente del parque.",
                estado = "PENDIENTE",
                fechaText = context.getString(R.string.recent_label)
            ),
            PuntoCalienteItem(
                id = "demo_res_heroes",
                titulo = "Parque Héroes",
                categoriaEspacial = CategoriaEspacial.RESIDUOS,
                categoriaEtiqueta = context.getString(R.string.esp_water_map),
                prioridad = "Media",
                reportesCount = 28,
                tendenciaText = "-5%",
                tendenciaPositiva = false,
                latitud = 21.8842,
                longitud = -102.2759,
                ubicacionTexto = "Col. Héroes, Zona Centro-Oriente",
                descripcion = "Presencia de desechos plásticos y obstrucción parcial en alcantarillado pluvial tras lluvias recientes.",
                estado = "EN CURSO",
                fechaText = context.getString(R.string.recent_label)
            ),
            PuntoCalienteItem(
                id = "demo_res_industrial",
                titulo = "Zona Industrial Norte",
                categoriaEspacial = CategoriaEspacial.RESIDUOS,
                categoriaEtiqueta = context.getString(R.string.esp_air_map),
                prioridad = "Alta",
                reportesCount = 56,
                tendenciaText = "+8%",
                tendenciaPositiva = true,
                latitud = 21.9285,
                longitud = -102.2902,
                ubicacionTexto = "Corredor Industrial Norte, Carretera 45",
                descripcion = "Incremento atípico de reportes por quema de embalajes y disposición irregular en lotes baldíos.",
                estado = "PENDIENTE",
                fechaText = context.getString(R.string.recent_label)
            )
        )

        CategoriaEspacial.AGUA -> listOf(
            PuntoCalienteItem(
                id = "demo_agua_heroes",
                titulo = "Parque Héroes",
                categoriaEspacial = CategoriaEspacial.AGUA,
                categoriaEtiqueta = context.getString(R.string.esp_water_map),
                prioridad = "Alta",
                reportesCount = 34,
                tendenciaText = "+14%",
                tendenciaPositiva = true,
                latitud = 21.8842,
                longitud = -102.2759,
                ubicacionTexto = "Canal y Parque Héroes, Ribera Oriente",
                descripcion = "Reportes ciudadanos de turbidez, espuma superficial y olores en escurrimientos del canal cercano.",
                estado = "PENDIENTE",
                fechaText = context.getString(R.string.recent_label)
            ),
            PuntoCalienteItem(
                id = "demo_agua_sanpedro",
                titulo = "Ribera Sur · Río San Pedro",
                categoriaEspacial = CategoriaEspacial.AGUA,
                categoriaEtiqueta = context.getString(R.string.esp_water_map),
                prioridad = "Alta",
                reportesCount = 47,
                tendenciaText = "+9%",
                tendenciaPositiva = true,
                latitud = 21.8565,
                longitud = -102.3132,
                ubicacionTexto = "Cauce Río San Pedro, Sector Sur",
                descripcion = "Detección de descargas irregulares en margen sur y acumulación de sedimentos que reducen la oxigenación.",
                estado = "PENDIENTE",
                fechaText = context.getString(R.string.recent_label)
            ),
            PuntoCalienteItem(
                id = "demo_agua_gringos",
                titulo = "Presa Los Gringos",
                categoriaEspacial = CategoriaEspacial.AGUA,
                categoriaEtiqueta = context.getString(R.string.esp_water_analysis),
                prioridad = "Media",
                reportesCount = 19,
                tendenciaText = "-6%",
                tendenciaPositiva = false,
                latitud = 21.8794,
                longitud = -102.2535,
                ubicacionTexto = "Parque El Cedazo / Presa Los Gringos",
                descripcion = "Monitoreo preventivo por proliferación de lirio acuático y residuos arrastrados hacia la compuerta.",
                estado = "EN CURSO",
                fechaText = context.getString(R.string.recent_label)
            )
        )

        CategoriaEspacial.AIRE -> listOf(
            PuntoCalienteItem(
                id = "demo_aire_industrial",
                titulo = "Zona Industrial Norte",
                categoriaEspacial = CategoriaEspacial.AIRE,
                categoriaEtiqueta = context.getString(R.string.esp_air_map),
                prioridad = "Alta",
                reportesCount = 56,
                tendenciaText = "+15%",
                tendenciaPositiva = true,
                latitud = 21.9285,
                longitud = -102.2902,
                ubicacionTexto = "Parque Industrial del Valle, Norte",
                descripcion = "Concentración elevada de material particulado PM10 y columnas visibles de humo en horario matutino.",
                estado = "PENDIENTE",
                fechaText = context.getString(R.string.recent_label)
            ),
            PuntoCalienteItem(
                id = "demo_aire_centro",
                titulo = "Corredor Av. López Mateos",
                categoriaEspacial = CategoriaEspacial.AIRE,
                categoriaEtiqueta = context.getString(R.string.esp_air_map),
                prioridad = "Media",
                reportesCount = 31,
                tendenciaText = "+4%",
                tendenciaPositiva = true,
                latitud = 21.8818,
                longitud = -102.2958,
                ubicacionTexto = "Zona Centro, Av. Adolfo López Mateos",
                descripcion = "Congestionamiento vehicular continuo con picos de CO2 y ozono entre las 13:00 y 18:00 horas.",
                estado = "EN CURSO",
                fechaText = context.getString(R.string.recent_label)
            ),
            PuntoCalienteItem(
                id = "demo_aire_oriente",
                titulo = "Línea Verde Oriente",
                categoriaEspacial = CategoriaEspacial.AIRE,
                categoriaEtiqueta = context.getString(R.string.esp_air_map),
                prioridad = "Alta",
                reportesCount = 24,
                tendenciaText = "-3%",
                tendenciaPositiva = false,
                latitud = 21.8746,
                longitud = -102.2448,
                ubicacionTexto = "Vistas de Oriente / Línea Verde",
                descripcion = "Incidentes intermitentes de quema de pastizal y residuos en terrenos periféricos.",
                estado = "PENDIENTE",
                fechaText = context.getString(R.string.recent_label)
            )
        )
    }
}

fun indicadoresPorCategoriaEspacial(context: Context, categoria: CategoriaEspacial): List<IndicadorCategoriaItem> {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> listOf(
            IndicadorCategoriaItem(context.getString(R.string.ind_collection), 84, 0xFF0B3D2E),
            IndicadorCategoriaItem(context.getString(R.string.ind_water_purity), 62, 0xFF0C4A6E, esAgua = true)
        )
        CategoriaEspacial.AGUA -> listOf(
            IndicadorCategoriaItem(context.getString(R.string.ind_water_purity), 62, 0xFF0C4A6E, esAgua = true),
            IndicadorCategoriaItem(context.getString(R.string.ind_storm_drain), 78, 0xFF0B3D2E, esAgua = true)
        )
        CategoriaEspacial.AIRE -> listOf(
            IndicadorCategoriaItem(context.getString(R.string.ind_clean_air), 71, 0xFF0B3D2E, esAire = true),
            IndicadorCategoriaItem(context.getString(R.string.ind_emission_ctrl), 65, 0xFF0C4A6E, esAire = true)
        )
    }
}

fun recomendacionPorCategoriaEspacial(context: Context, categoria: CategoriaEspacial): String {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> context.getString(R.string.rec_waste)
        CategoriaEspacial.AGUA -> context.getString(R.string.rec_water)
        CategoriaEspacial.AIRE -> context.getString(R.string.rec_air)
    }
}

fun accionesSugeridasPorCategoria(context: Context, categoria: CategoriaEspacial): List<String> {
    return when (categoria) {
        CategoriaEspacial.RESIDUOS -> listOf(
            context.getString(R.string.act_waste_1),
            context.getString(R.string.act_waste_2),
            context.getString(R.string.act_waste_3),
            context.getString(R.string.act_waste_4)
        )
        CategoriaEspacial.AGUA -> listOf(
            context.getString(R.string.act_water_1),
            context.getString(R.string.act_water_2),
            context.getString(R.string.act_water_3),
            context.getString(R.string.act_water_4)
        )
        CategoriaEspacial.AIRE -> listOf(
            context.getString(R.string.act_air_1),
            context.getString(R.string.act_air_2),
            context.getString(R.string.act_air_3),
            context.getString(R.string.act_air_4)
        )
    }
}

fun generarFechaSugerida(diasOffset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, diasOffset)
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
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
        canvas.drawText(context.getString(R.string.pdf_title), 40f, y, titlePaint)
        y += 20f
        val fechaGen = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText(context.getString(R.string.pdf_subtitle, fechaGen), 40f, y, subtitlePaint)
        y += 14f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 24f

        val pendientes = reportes.count { it.estado.equals("PENDIENTE", true) }
        val enCurso = reportes.count { it.estado.equals("EN CURSO", true) }
        val resueltos = reportes.count { it.estado.equals("RESUELTO", true) }

        canvas.drawText(context.getString(R.string.pdf_indicators), 40f, y, sectionPaint)
        y += 20f
        canvas.drawText(context.getString(R.string.pdf_total_reports, reportes.size), 48f, y, bodyPaint); y += 16f
        canvas.drawText(context.getString(R.string.pdf_critical_pending, pendientes), 48f, y, bodyPaint); y += 16f
        canvas.drawText(context.getString(R.string.pdf_in_attention, enCurso), 48f, y, bodyPaint); y += 16f
        canvas.drawText(context.getString(R.string.pdf_resolved, resueltos), 48f, y, bodyPaint); y += 16f
        canvas.drawText(context.getString(R.string.pdf_orders_issued, ordenes.size), 48f, y, bodyPaint); y += 26f

        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 24f
        canvas.drawText(context.getString(R.string.pdf_recent_alerts), 40f, y, sectionPaint)
        y += 20f

        if (reportes.isEmpty()) {
            canvas.drawText(context.getString(R.string.pdf_no_reports), 48f, y, bodyPaint)
            y += 20f
        } else {
            reportes.take(16).forEachIndexed { idx, rep ->
                if (y > 790f) return@forEachIndexed
                val codigo = formatearCodigoReporte(rep, idx)
                val linea = "$codigo | ${etiquetaCortaCategoria(context, rep.categoria)} | ${rep.estado} | ${rep.ubicacionTexto.take(32)}"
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
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.pdf_email_subject))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.pdf_chooser_title)))
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
