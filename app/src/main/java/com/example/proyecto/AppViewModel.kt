package com.example.proyecto

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.annotation.StringRes
import androidx.core.content.FileProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReporteFirestore(
    val id: String = "",
    val titulo: String = "",
    val categoria: String = "",
    val descripcion: String = "",
    val latitud: Double = 21.8853,
    val longitud: Double = -102.2916,
    val ubicacionTexto: String = "",
    val estado: String = "PENDIENTE",
    val fechaText: String = "Reciente",
    val timestamp: Long = 0L,
    val autorUid: String = "",
    val autorNombre: String = "",
    val fotosBase64: List<String> = emptyList()
)

data class OrdenInspeccionFirestore(
    val id: String = "",
    val folio: String = "",
    val reporteId: String = "",
    val reporteTitulo: String = "",
    val categoria: String = "",
    val ubicacionTexto: String = "",
    val latitud: Double = 21.8853,
    val longitud: Double = -102.2916,
    val responsable: String = "",
    val fechaInspeccion: String = "",
    val horaInspeccion: String = "",
    val prioridad: String = "ALTA",
    val acciones: List<String> = emptyList(),
    val observaciones: String = "",
    val estado: String = "PENDIENTE",
    val timestamp: Long = 0L
)

data class UsuarioPerfilState(
    val uid: String = "",
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val barrio: String = "",
    val rol: String = "ciudadano",
    val ecoPuntos: Long = 0L,
    val nivel: String = "Nivel 1: Voluntario",
    val fechaRegistro: Long = 0L,
    val cargando: Boolean = true
)

data class ReporteBorradorState(
    val categoriaId: String? = null,
    val categoriaTitulo: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val fotosPaths: List<String> = emptyList(),
    val latitud: Double = 21.8853,
    val longitud: Double = -102.2916,
    val ubicacionTexto: String = "Aguascalientes, Ags."
)

fun calcularNivel(ecoPuntos: Long): String {
    return when {
        ecoPuntos >= 1500 -> "Nivel 5: Héroe"
        ecoPuntos >= 1000 -> "Nivel 4: Guardián"
        ecoPuntos >= 500 -> "Nivel 3: Protector"
        ecoPuntos >= 200 -> "Nivel 2: Explorador"
        else -> "Nivel 1: Voluntario"
    }
}

@StringRes
fun nivelResId(ecoPuntos: Long): Int {
    return when {
        ecoPuntos >= 1500 -> R.string.level_5
        ecoPuntos >= 1000 -> R.string.level_4
        ecoPuntos >= 500 -> R.string.level_3
        ecoPuntos >= 200 -> R.string.level_2
        else -> R.string.level_1
    }
}

fun proximoUmbralNivel(ecoPuntos: Long): Long {
    return when {
        ecoPuntos >= 1500 -> 3000L
        ecoPuntos >= 1000 -> 1500L
        ecoPuntos >= 500 -> 1000L
        ecoPuntos >= 200 -> 500L
        else -> 200L
    }
}

fun formatearFechaCorta(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

class AppViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _perfil = MutableStateFlow(UsuarioPerfilState())
    val perfil: StateFlow<UsuarioPerfilState> = _perfil.asStateFlow()

    private val _reportes = MutableStateFlow<List<ReporteFirestore>>(emptyList())
    val reportes: StateFlow<List<ReporteFirestore>> = _reportes.asStateFlow()

    private val _cargandoReportes = MutableStateFlow(true)
    val cargandoReportes: StateFlow<Boolean> = _cargandoReportes.asStateFlow()

    private val _totalVoluntarios = MutableStateFlow(0L)
    val totalVoluntarios: StateFlow<Long> = _totalVoluntarios.asStateFlow()

    private val _ordenesInspeccion = MutableStateFlow<List<OrdenInspeccionFirestore>>(emptyList())
    val ordenesInspeccion: StateFlow<List<OrdenInspeccionFirestore>> = _ordenesInspeccion.asStateFlow()

    private val _borrador = MutableStateFlow(cargarBorradorDesdeSavedState())
    val borrador: StateFlow<ReporteBorradorState> = _borrador.asStateFlow()

    private var userListener: ListenerRegistration? = null
    private var reportesListener: ListenerRegistration? = null
    private var usuariosCountListener: ListenerRegistration? = null
    private var ordenesListener: ListenerRegistration? = null

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            iniciarEscuchaFirebase(user.uid, user.email ?: "", user.displayName ?: "")
        } else {
            detenerEscuchaFirebase()
            _perfil.value = UsuarioPerfilState(cargando = false)
            _reportes.value = emptyList()
            _ordenesInspeccion.value = emptyList()
            _cargandoReportes.value = false
            _totalVoluntarios.value = 0L
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
        auth.currentUser?.let { user ->
            iniciarEscuchaFirebase(user.uid, user.email ?: "", user.displayName ?: "")
        }
    }

    private fun cargarBorradorDesdeSavedState(): ReporteBorradorState {
        return ReporteBorradorState(
            categoriaId = savedStateHandle.get<String>("draft_cat_id"),
            categoriaTitulo = savedStateHandle.get<String>("draft_cat_titulo") ?: "",
            titulo = savedStateHandle.get<String>("draft_titulo") ?: "",
            descripcion = savedStateHandle.get<String>("draft_desc") ?: "",
            fotosPaths = savedStateHandle.get<ArrayList<String>>("draft_fotos") ?: emptyList(),
            latitud = savedStateHandle.get<Double>("draft_lat") ?: 21.8853,
            longitud = savedStateHandle.get<Double>("draft_lng") ?: -102.2916,
            ubicacionTexto = savedStateHandle.get<String>("draft_ubicacion") ?: "Aguascalientes, Ags."
        )
    }

    private fun persistirBorrador(estado: ReporteBorradorState) {
        savedStateHandle["draft_cat_id"] = estado.categoriaId
        savedStateHandle["draft_cat_titulo"] = estado.categoriaTitulo
        savedStateHandle["draft_titulo"] = estado.titulo
        savedStateHandle["draft_desc"] = estado.descripcion
        savedStateHandle["draft_fotos"] = ArrayList(estado.fotosPaths)
        savedStateHandle["draft_lat"] = estado.latitud
        savedStateHandle["draft_lng"] = estado.longitud
        savedStateHandle["draft_ubicacion"] = estado.ubicacionTexto
    }

    private fun iniciarEscuchaFirebase(uid: String, authEmail: String, authDisplayName: String) {
        detenerEscuchaFirebase()

        _perfil.update {
            it.copy(
                uid = uid,
                correo = it.correo.ifBlank { authEmail },
                nombre = it.nombre.ifBlank { authDisplayName },
                cargando = true
            )
        }

        userListener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val puntos = snapshot.getLong("ecoPuntos") ?: 0L
                    val nombreDoc = snapshot.getString("nombre")?.takeIf { it.isNotBlank() }
                        ?: authDisplayName.ifBlank { authEmail.substringBefore("@").ifBlank { "Usuario" } }
                    val correoDoc = snapshot.getString("correo")?.takeIf { it.isNotBlank() } ?: authEmail
                    _perfil.value = UsuarioPerfilState(
                        uid = uid,
                        nombre = nombreDoc,
                        correo = correoDoc,
                        telefono = snapshot.getString("telefono") ?: "",
                        barrio = snapshot.getString("barrio") ?: "",
                        rol = snapshot.getString("rol") ?: "ciudadano",
                        ecoPuntos = puntos,
                        nivel = calcularNivel(puntos),
                        fechaRegistro = snapshot.getLong("fechaRegistro") ?: 0L,
                        cargando = false
                    )
                } else {
                    val nombreFallback = authDisplayName.ifBlank {
                        authEmail.substringBefore("@").ifBlank { "Usuario" }
                    }
                    _perfil.value = UsuarioPerfilState(
                        uid = uid,
                        nombre = nombreFallback,
                        correo = authEmail,
                        ecoPuntos = 0L,
                        nivel = calcularNivel(0L),
                        cargando = false
                    )
                }
            }

        _cargandoReportes.value = true
        reportesListener = db.collection("reportes")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                _cargandoReportes.value = false
                if (snapshot != null) {
                    val lista = snapshot.documents.map { doc ->
                        val rawFotos = doc.get("fotosBase64") as? List<*>
                        val fotos = rawFotos?.mapNotNull { it as? String } ?: emptyList()
                        val ts = doc.getLong("timestamp") ?: 0L
                        ReporteFirestore(
                            id = doc.id,
                            titulo = doc.getString("titulo") ?: "Reporte Ambiental",
                            categoria = doc.getString("categoria") ?: "",
                            descripcion = doc.getString("descripcion") ?: "",
                            latitud = doc.getDouble("latitud") ?: 21.8853,
                            longitud = doc.getDouble("longitud") ?: -102.2916,
                            ubicacionTexto = doc.getString("ubicacionTexto") ?: "Ubicación registrada",
                            estado = doc.getString("estado") ?: "PENDIENTE",
                            fechaText = doc.getString("fechaText") ?: formatearFechaCorta(ts),
                            timestamp = ts,
                            autorUid = doc.getString("autorUid") ?: "",
                            autorNombre = doc.getString("autorNombre") ?: "",
                            fotosBase64 = fotos
                        )
                    }
                    _reportes.value = lista
                }
            }

        usuariosCountListener = db.collection("users")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _totalVoluntarios.value = snapshot.size().toLong()
                }
            }

        ordenesListener = db.collection("ordenes_inspeccion")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val ordenes = snapshot.documents.map { doc ->
                        val rawAcciones = doc.get("acciones") as? List<*>
                        OrdenInspeccionFirestore(
                            id = doc.id,
                            folio = doc.getString("folio") ?: "ORD-${doc.id.take(5).uppercase()}",
                            reporteId = doc.getString("reporteId") ?: "",
                            reporteTitulo = doc.getString("reporteTitulo") ?: "Inspección ambiental",
                            categoria = doc.getString("categoria") ?: "",
                            ubicacionTexto = doc.getString("ubicacionTexto") ?: "",
                            latitud = doc.getDouble("latitud") ?: 21.8853,
                            longitud = doc.getDouble("longitud") ?: -102.2916,
                            responsable = doc.getString("responsable") ?: "",
                            fechaInspeccion = doc.getString("fechaInspeccion") ?: "",
                            horaInspeccion = doc.getString("horaInspeccion") ?: "",
                            prioridad = doc.getString("prioridad") ?: "ALTA",
                            acciones = rawAcciones?.mapNotNull { it as? String } ?: emptyList(),
                            observaciones = doc.getString("observaciones") ?: "",
                            estado = doc.getString("estado") ?: "PENDIENTE",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                    }
                    _ordenesInspeccion.value = ordenes
                }
            }
    }

    private fun detenerEscuchaFirebase() {
        userListener?.remove()
        reportesListener?.remove()
        usuariosCountListener?.remove()
        ordenesListener?.remove()
        userListener = null
        reportesListener = null
        usuariosCountListener = null
        ordenesListener = null
    }

    fun seleccionarCategoria(id: String?, titulo: String) {
        _borrador.update {
            val nuevo = it.copy(categoriaId = id, categoriaTitulo = titulo)
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun actualizarTitulo(titulo: String) {
        _borrador.update {
            val nuevo = it.copy(titulo = titulo)
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun actualizarDescripcion(descripcion: String) {
        _borrador.update {
            val nuevo = it.copy(descripcion = descripcion)
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun agregarFotoPath(path: String) {
        _borrador.update {
            if (it.fotosPaths.size >= 5) return@update it
            val nuevo = it.copy(fotosPaths = it.fotosPaths + path)
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun eliminarFotoEn(index: Int) {
        _borrador.update {
            if (index !in it.fotosPaths.indices) return@update it
            val lista = it.fotosPaths.toMutableList().apply { removeAt(index) }
            val nuevo = it.copy(fotosPaths = lista)
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun actualizarUbicacion(latitud: Double, longitud: Double, ubicacionTexto: String? = null) {
        _borrador.update {
            val nuevo = it.copy(
                latitud = latitud,
                longitud = longitud,
                ubicacionTexto = ubicacionTexto ?: it.ubicacionTexto
            )
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun actualizarUbicacionTexto(texto: String) {
        _borrador.update {
            val nuevo = it.copy(ubicacionTexto = texto)
            persistirBorrador(nuevo)
            nuevo
        }
    }

    fun limpiarBorrador() {
        val vacio = ReporteBorradorState()
        _borrador.value = vacio
        persistirBorrador(vacio)
    }

    fun enviarReporte(
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onError(context.getString(R.string.vm_err_session_expired))
            return
        }

        val draft = _borrador.value
        val categoriaFinal = draft.categoriaId ?: "residuos"
        val tituloFinal = draft.titulo.trim().ifBlank {
            draft.categoriaTitulo.replaceFirstChar { it.uppercase() }.ifBlank {
                context.getString(R.string.vm_default_report_title)
            }
        }
        val descripcionFinal = draft.descripcion.trim().ifBlank {
            context.getString(R.string.vm_default_incident_desc, draft.ubicacionTexto)
        }
        val ubicacionFinal = draft.ubicacionTexto.trim().ifBlank {
            "${"%.5f".format(draft.latitud)}, ${"%.5f".format(draft.longitud)}"
        }

        // Comprimir hasta 3 fotos en miniaturas Base64 para guardar en Firestore
        val fotosCodificadas = draft.fotosPaths.take(3).mapNotNull { path ->
            codificarFotoBase64(path)
        }

        val ahora = System.currentTimeMillis()
        val nombreAutor = _perfil.value.nombre.ifBlank {
            currentUser.displayName ?: currentUser.email?.substringBefore("@")
            ?: context.getString(R.string.user_default_name)
        }

        val nuevoReporteData = hashMapOf(
            "titulo" to tituloFinal,
            "categoria" to categoriaFinal,
            "descripcion" to descripcionFinal,
            "latitud" to draft.latitud,
            "longitud" to draft.longitud,
            "ubicacionTexto" to ubicacionFinal,
            "estado" to "PENDIENTE",
            "fechaText" to formatearFechaCorta(ahora),
            "timestamp" to ahora,
            "autorUid" to currentUser.uid,
            "autorNombre" to nombreAutor,
            "cantidadFotos" to draft.fotosPaths.size,
            "fotosBase64" to fotosCodificadas
        )

        db.collection("reportes")
            .add(nuevoReporteData)
            .addOnSuccessListener {
                val puntosNuevos = _perfil.value.ecoPuntos + 50L
                val actualizacionUsuario = hashMapOf(
                    "ecoPuntos" to FieldValue.increment(50L),
                    "nivel" to calcularNivel(puntosNuevos),
                    "correo" to (_perfil.value.correo.ifBlank { currentUser.email ?: "" }),
                    "nombre" to nombreAutor
                )
                db.collection("users").document(currentUser.uid)
                    .set(actualizacionUsuario, SetOptions.merge())
                limpiarBorrador()
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: context.getString(R.string.vm_err_save_report))
            }
    }

    fun actualizarPerfil(
        context: Context,
        nombre: String,
        telefono: String,
        barrio: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onError(context.getString(R.string.vm_err_no_session))
            return
        }
        val datos = hashMapOf(
            "nombre" to nombre.trim(),
            "telefono" to telefono.trim(),
            "barrio" to barrio.trim(),
            "correo" to (_perfil.value.correo.ifBlank { currentUser.email ?: "" })
        )
        db.collection("users").document(currentUser.uid)
            .set(datos, SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: context.getString(R.string.vm_err_update_profile))
            }
    }

    fun actualizarEstadoReporte(
        context: Context,
        reporteId: String,
        nuevoEstado: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (reporteId.isBlank()) {
            onError(context.getString(R.string.vm_err_invalid_report_id))
            return
        }
        db.collection("reportes").document(reporteId)
            .update("estado", nuevoEstado.uppercase())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: context.getString(R.string.vm_err_update_status))
            }
    }

    fun crearOrdenInspeccion(
        context: Context,
        folio: String,
        reporteId: String,
        reporteTitulo: String,
        categoria: String,
        ubicacionTexto: String,
        latitud: Double,
        longitud: Double,
        responsable: String,
        fechaInspeccion: String,
        horaInspeccion: String,
        prioridad: String,
        acciones: List<String>,
        observaciones: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val datos = hashMapOf(
            "folio" to folio.trim(),
            "reporteId" to reporteId,
            "reporteTitulo" to reporteTitulo.trim(),
            "categoria" to categoria.trim(),
            "ubicacionTexto" to ubicacionTexto.trim(),
            "latitud" to latitud,
            "longitud" to longitud,
            "responsable" to responsable.trim(),
            "fechaInspeccion" to fechaInspeccion.trim(),
            "horaInspeccion" to horaInspeccion.trim(),
            "prioridad" to prioridad.uppercase(),
            "acciones" to acciones,
            "observaciones" to observaciones.trim(),
            "estado" to "PENDIENTE",
            "creadoPor" to (auth.currentUser?.uid ?: ""),
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("ordenes_inspeccion").add(datos)
            .addOnSuccessListener {
                if (reporteId.isNotBlank() && !reporteId.startsWith("demo_")) {
                    db.collection("reportes").document(reporteId)
                        .update("estado", "EN CURSO")
                }
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: context.getString(R.string.vm_err_create_order))
            }
    }

    fun cerrarSesion() {
        detenerEscuchaFirebase()
        limpiarBorrador()
        auth.signOut()
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
        detenerEscuchaFirebase()
    }
}

fun crearUriFotoCamara(context: Context): Pair<Uri, String> {
    val carpeta = File(context.filesDir, "report_photos").apply { mkdirs() }
    val archivo = File(carpeta, "cam_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    return uri to archivo.absolutePath
}

fun copiarUriAArchivoLocal(context: Context, uri: Uri): String? {
    return try {
        val carpeta = File(context.filesDir, "report_photos").apply { mkdirs() }
        val destino = File(carpeta, "gal_${System.currentTimeMillis()}_${(100..999).random()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destino).use { output ->
                input.copyTo(output)
            }
        }
        if (destino.exists() && destino.length() > 0L) destino.absolutePath else null
    } catch (_: Exception) {
        null
    }
}

fun cargarThumbnailBitmap(path: String, maxDim: Int = 360): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        val maxOrig = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxOrig / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }

        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(path, opts)
    } catch (_: Exception) {
        null
    }
}

private fun codificarFotoBase64(path: String, maxDim: Int = 480, quality: Int = 55): String? {
    return try {
        val bitmap = cargarThumbnailBitmap(path, maxDim) ?: return null
        val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        val finalBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }
        val baos = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

fun decodificarBase64Bitmap(base64Str: String): Bitmap? {
    return try {
        val bytes = Base64.decode(base64Str, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}
