package com.example.proyecto

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume

val AGUASCALIENTES_CENTRO = GeoPoint(21.8853, -102.2916)

// Límites geográficos de Aguascalientes, México (zona metropolitana y alrededores)
val AGUASCALIENTES_BOUNDS = BoundingBox(
    22.02,   // Norte (San Francisco de los Romo)
    -102.16, // Este (Línea Verde / Oriente)
    21.74,   // Sur (Aeropuerto / Peñuelas)
    -102.43  // Oeste (Jesús María / Pocitos)
)

fun estaEnAguascalientes(point: GeoPoint): Boolean {
    return point.latitude in AGUASCALIENTES_BOUNDS.latSouth..AGUASCALIENTES_BOUNDS.latNorth &&
        point.longitude in AGUASCALIENTES_BOUNDS.lonWest..AGUASCALIENTES_BOUNDS.lonEast
}

val ArcGISStreetTileSource: OnlineTileSourceBase = object : OnlineTileSourceBase(
    "ArcGISWorldStreetMap",
    10,
    19,
    256,
    ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        return "$baseUrl$z/$y/$x"
    }
}

val SatelliteTileSource: OnlineTileSourceBase = object : OnlineTileSourceBase(
    "ArcGISWorldImagery",
    10,
    19,
    256,
    ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        return "$baseUrl$z/$y/$x"
    }
}

fun configurarOsmdroid(context: Context) {
    val appCtx = context.applicationContext
    val config = Configuration.getInstance()
    config.userAgentValue = "EcoRescateAguascalientes/1.0"
    val basePath = File(appCtx.cacheDir, "osmdroid_ags").apply { mkdirs() }
    val tileCache = File(basePath, "tiles").apply { mkdirs() }
    config.osmdroidBasePath = basePath
    config.osmdroidTileCache = tileCache
    config.load(appCtx, appCtx.getSharedPreferences("osmdroid_ags_prefs", Context.MODE_PRIVATE))
}

@Composable
fun rememberOsmMapViewWithLifecycle(
    initialCenter: GeoPoint = AGUASCALIENTES_CENTRO,
    initialZoom: Double = 14.0
): MapView {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val centroSeguro = remember(initialCenter) {
        if (estaEnAguascalientes(initialCenter)) initialCenter else AGUASCALIENTES_CENTRO
    }

    val mapView = remember {
        configurarOsmdroid(context)
        MapView(context).apply {
            setTileSource(ArcGISStreetTileSource)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            minZoomLevel = 11.5
            maxZoomLevel = 18.5
            setScrollableAreaLimitDouble(AGUASCALIENTES_BOUNDS)
            controller.setZoom(initialZoom.coerceIn(11.5, 18.5))
            controller.setCenter(centroSeguro)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    return mapView
}

@SuppressLint("MissingPermission")
fun obtenerUbicacionActual(
    context: Context,
    onResult: (GeoPoint?) -> Unit
) {
    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    onResult(GeoPoint(loc.latitude, loc.longitude))
                } else {
                    val tokenSource = CancellationTokenSource()
                    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                        .addOnSuccessListener { freshLoc ->
                            if (freshLoc != null) {
                                onResult(GeoPoint(freshLoc.latitude, freshLoc.longitude))
                            } else {
                                onResult(null)
                            }
                        }
                        .addOnFailureListener { onResult(null) }
                }
            }
            .addOnFailureListener { onResult(null) }
    } catch (_: SecurityException) {
        onResult(null)
    }
}

suspend fun obtenerDireccionDesdeCoordenadas(
    context: Context,
    lat: Double,
    lng: Double
): String? = withContext(Dispatchers.IO) {
    try {
        val geocoder = Geocoder(context, Locale.forLanguageTag("es-MX"))
        val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine<Address?> { cont ->
                geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        cont.resume(addresses.firstOrNull())
                    }

                    override fun onError(errorMessage: String?) {
                        cont.resume(null)
                    }
                })
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
        }
        formatearDireccion(address)
    } catch (_: Exception) {
        null
    }
}

suspend fun buscarCoordenadasPorTexto(
    context: Context,
    query: String
): Pair<GeoPoint, String>? = withContext(Dispatchers.IO) {
    try {
        val queryAgs = if (query.lowercase().contains("aguascalientes")) {
            query
        } else {
            "$query, Aguascalientes, México"
        }
        val geocoder = Geocoder(context, Locale.forLanguageTag("es-MX"))
        val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine<Address?> { cont ->
                geocoder.getFromLocationName(
                    queryAgs,
                    1,
                    AGUASCALIENTES_BOUNDS.latSouth,
                    AGUASCALIENTES_BOUNDS.lonWest,
                    AGUASCALIENTES_BOUNDS.latNorth,
                    AGUASCALIENTES_BOUNDS.lonEast,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            cont.resume(null)
                        }
                    }
                )
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(
                queryAgs,
                1,
                AGUASCALIENTES_BOUNDS.latSouth,
                AGUASCALIENTES_BOUNDS.lonWest,
                AGUASCALIENTES_BOUNDS.latNorth,
                AGUASCALIENTES_BOUNDS.lonEast
            )?.firstOrNull()
        }
        if (address != null) {
            val punto = GeoPoint(address.latitude, address.longitude)
            if (estaEnAguascalientes(punto)) {
                val texto = formatearDireccion(address) ?: query
                Pair(punto, texto)
            } else {
                null
            }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

private fun formatearDireccion(address: Address?): String? {
    if (address == null) return null
    val linea = address.getAddressLine(0)
    if (!linea.isNullOrBlank()) return linea
    val partes = listOfNotNull(address.thoroughfare, address.subLocality, address.locality)
        .filter { it.isNotBlank() }
    return if (partes.isNotEmpty()) partes.joinToString(", ") else null
}

fun crearPinDrawable(context: Context, colorFondo: Int): Drawable {
    val density = context.resources.displayMetrics.density
    val size = (34 * density).toInt().coerceAtLeast(34)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val centerX = size / 2f
    val centerY = size / 2f
    val radius = size * 0.40f

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x33000000
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, centerY + 2f, radius, shadowPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, centerY, radius, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorFondo
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, centerY, radius * 0.78f, fillPaint)

    val innerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, centerY, radius * 0.25f, innerDotPaint)

    return BitmapDrawable(context.resources, bitmap)
}
