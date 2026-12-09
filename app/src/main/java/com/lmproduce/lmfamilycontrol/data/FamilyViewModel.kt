package com.lmproduce.lmfamilycontrol.data

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Estado de sesión y sincronización REAL con Firestore (Fase 2, alcance beta).
 *
 * Colecciones (ver docs/arquitectura.md):
 * - users/{uid}          → nombre, correo, foto, rol, familyId, ultimoAcceso
 * - families/{familyId}  → creadoPor, creadoEn
 * - pairingCodes/{code}  → familyId, creadoPor, expiraEn, usado
 * - devices/{deviceId}   → familyId, nombre, uidCuenta, ultimaConexion, creadoEn
 *
 * Sin sesión iniciada NO se muestra ningún dato de familia: las pantallas
 * posteriores al login leen estos flujos, que quedan vacíos hasta que
 * Firebase responde de verdad. Nada de datos demo tras el login.
 */
class FamilyViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    private val prefs = application.getSharedPreferences("lm_family", Context.MODE_PRIVATE)

    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user

    /** "padre" | "supervisado" | null (sin elegir todavía). */
    private val _role = MutableStateFlow<String?>(null)
    val role: StateFlow<String?> = _role

    private val _familyId = MutableStateFlow<String?>(null)
    val familyId: StateFlow<String?> = _familyId

    private val _deviceId = MutableStateFlow<String?>(null)
    val deviceId: StateFlow<String?> = _deviceId

    private val _devices = MutableStateFlow<List<DeviceInfo>>(emptyList())
    val devices: StateFlow<List<DeviceInfo>> = _devices

    /** Último código de emparejamiento generado por el padre/madre. */
    private val _pairingCode = MutableStateFlow<String?>(null)
    val pairingCode: StateFlow<String?> = _pairingCode

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private var devicesListener: ListenerRegistration? = null
    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _user.value = firebaseAuth.currentUser
        if (firebaseAuth.currentUser != null) {
            viewModelScope.launch { restoreSession() }
        }
    }

    init {
        _user.value = auth.currentUser
        _familyId.value = prefs.getString("familyId", null)
        _deviceId.value = prefs.getString("deviceId", null)
        _role.value = prefs.getString("rol", null)
        auth.addAuthStateListener(authListener)
        if (auth.currentUser != null) {
            viewModelScope.launch { restoreSession() }
        }
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        devicesListener?.remove()
        super.onCleared()
    }

    fun clearMessage() {
        _message.value = null
    }

    // ------------------------------------------------------------------
    // Sesión
    // ------------------------------------------------------------------

    /** Tras un login correcto: crea o actualiza users/{uid}. */
    suspend fun onSignedIn(user: FirebaseUser) {
        _user.value = user
        val data = hashMapOf<String, Any?>(
            "nombre" to (user.displayName ?: ""),
            "correo" to (user.email ?: ""),
            "foto" to user.photoUrl?.toString(),
            "ultimoAcceso" to FieldValue.serverTimestamp()
        )
        try {
            db.collection("users").document(user.uid).set(data, com.google.firebase.firestore.SetOptions.merge()).await()
        } catch (e: Exception) {
            _message.value = "Sesión iniciada, pero no se pudo guardar tu perfil: ${e.message}"
        }
        restoreSession()
    }

    /** Recupera rol/familia guardados (documento de usuario + preferencias). */
    private suspend fun restoreSession() {
        val current = auth.currentUser ?: return
        try {
            val doc = db.collection("users").document(current.uid).get().await()
            val rol = doc.getString("rol")
            var fam = doc.getString("familyId") ?: prefs.getString("familyId", null)
            if (rol != null) {
                _role.value = rol
                prefs.edit().putString("rol", rol).apply()
            }
            if (fam == null && rol == "padre") {
                // El padre/madre puede recuperar su familia si creó una antes.
                val snap = db.collection("families")
                    .whereEqualTo("creadoPor", current.uid)
                    .limit(1)
                    .get().await()
                if (!snap.isEmpty) fam = snap.documents.first().id
            }
            if (fam != null) {
                setFamily(fam)
            }
            // Si este equipo es un dispositivo supervisado ya enlazado,
            // cada apertura de la app actualiza su última conexión.
            if (_role.value == "supervisado" && _deviceId.value != null) {
                touchDeviceConnection()
            }
        } catch (e: Exception) {
            _message.value = "No se pudo recuperar tu familia: ${e.message}"
        }
    }

    /** El usuario eligió rol en la pantalla de roles: se guarda en Firestore. */
    fun setRole(rol: String) {
        _role.value = rol
        prefs.edit().putString("rol", rol).apply()
        val current = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(current.uid)
                    .set(hashMapOf("rol" to rol), com.google.firebase.firestore.SetOptions.merge())
                    .await()
            } catch (e: Exception) {
                _message.value = "No se pudo guardar tu rol: ${e.message}"
            }
        }
    }

    fun signOut() {
        devicesListener?.remove()
        devicesListener = null
        _devices.value = emptyList()
        _familyId.value = null
        _deviceId.value = null
        _role.value = null
        _pairingCode.value = null
        prefs.edit().clear().apply()
        auth.signOut()
        _user.value = null
    }

    // ------------------------------------------------------------------
    // Familia y emparejamiento
    // ------------------------------------------------------------------

    private fun setFamily(familyId: String) {
        _familyId.value = familyId
        prefs.edit().putString("familyId", familyId).apply()
        auth.currentUser?.let { current ->
            viewModelScope.launch {
                try {
                    db.collection("users").document(current.uid)
                        .set(hashMapOf("familyId" to familyId), com.google.firebase.firestore.SetOptions.merge())
                        .await()
                } catch (_: Exception) {
                    // El familyId ya quedó local; el documento se reintenta al crear/unirse.
                }
            }
        }
        listenDevices(familyId)
    }

    /** Escucha en vivo los dispositivos de la familia (panel y lista reales). */
    private fun listenDevices(familyId: String) {
        devicesListener?.remove()
        devicesListener = db.collection("devices")
            .whereEqualTo("familyId", familyId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _message.value = "Error leyendo dispositivos: ${error.message}"
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { doc ->
                    DeviceInfo(
                        deviceId = doc.id,
                        role = Role.SUPERVISED,
                        label = doc.getString("nombre") ?: "Dispositivo",
                        model = doc.getString("nombre") ?: "Dispositivo",
                        androidVersion = doc.getString("androidVersion") ?: "",
                        lastSeenMillis = doc.getTimestamp("ultimaConexion")?.toDate()?.time ?: 0L,
                        supervisionActive = doc.getBoolean("supervisionActiva") ?: false
                    )
                } ?: emptyList()
                _devices.value = list
            }
    }

    /**
     * Padre/madre: crea la familia (si aún no tiene) y genera un código de
     * emparejamiento de 6 dígitos que caduca en 10 minutos.
     */
    fun createFamilyAndCode() {
        val current = auth.currentUser
        if (current == null) {
            _message.value = "Primero inicia sesión con Google."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            try {
                var fam = _familyId.value
                if (fam == null) {
                    val ref = db.collection("families").document()
                    ref.set(
                        hashMapOf(
                            "creadoPor" to current.uid,
                            "creadoEn" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    fam = ref.id
                    setFamily(fam)
                }
                val code = generatePairingCode()
                val expires = Timestamp(java.util.Date(System.currentTimeMillis() + 10 * 60 * 1000))
                db.collection("pairingCodes").document(code).set(
                    hashMapOf(
                        "familyId" to fam,
                        "creadoPor" to current.uid,
                        "expiraEn" to expires,
                        "usado" to false
                    )
                ).await()
                _pairingCode.value = code
                _message.value = "Código listo: compártelo con el dispositivo supervisado. Caduca en 10 minutos."
            } catch (e: Exception) {
                _message.value = "No se pudo crear el código: ${e.message}"
            } finally {
                _busy.value = false
            }
        }
    }

    private suspend fun generatePairingCode(): String {
        repeat(6) {
            val candidate = Random.nextInt(0, 1_000_000).toString().padStart(6, '0')
            val doc = db.collection("pairingCodes").document(candidate).get().await()
            if (!doc.exists()) return candidate
        }
        // Último recurso: código con marca de tiempo (muy improbable de chocar).
        return (System.currentTimeMillis() % 1_000_000).toString().padStart(6, '0')
    }

    /**
     * Dispositivo supervisado: canjea el código. Si es válido y no ha caducado,
     * crea su documento en devices/ y guarda familyId/deviceId en el equipo.
     */
    fun joinWithCode(code: String) {
        val current = auth.currentUser
        if (current == null) {
            _message.value = "Primero inicia sesión con Google."
            return
        }
        if (code.length != 6) {
            _message.value = "El código debe tener 6 dígitos."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            try {
                val codeRef = db.collection("pairingCodes").document(code)
                val codeDoc = codeRef.get().await()
                if (!codeDoc.exists()) {
                    _message.value = "Ese código no existe. Revisa los 6 dígitos."
                    return@launch
                }
                if (codeDoc.getBoolean("usado") == true) {
                    _message.value = "Ese código ya fue usado. Pide uno nuevo en el panel."
                    return@launch
                }
                val expires = codeDoc.getTimestamp("expiraEn")?.toDate()?.time ?: 0L
                if (expires < System.currentTimeMillis()) {
                    _message.value = "Ese código ya caducó. Pide uno nuevo en el panel."
                    return@launch
                }
                val fam = codeDoc.getString("familyId")
                if (fam.isNullOrBlank()) {
                    _message.value = "Ese código no está enlazado a ninguna familia."
                    return@launch
                }
                val deviceRef = db.collection("devices").document()
                val deviceData = hashMapOf<String, Any?>(
                    "familyId" to fam,
                    "nombre" to Build.MODEL,
                    "androidVersion" to Build.VERSION.RELEASE,
                    "uidCuenta" to current.uid,
                    "ultimaConexion" to FieldValue.serverTimestamp(),
                    "creadoEn" to FieldValue.serverTimestamp()
                )
                val batch = db.batch()
                batch.set(deviceRef, deviceData)
                batch.update(codeRef, "usado", true)
                batch.set(
                    db.collection("users").document(current.uid),
                    mapOf("rol" to "supervisado", "familyId" to fam),
                    com.google.firebase.firestore.SetOptions.merge()
                )
                batch.commit().await()

                _deviceId.value = deviceRef.id
                prefs.edit()
                    .putString("deviceId", deviceRef.id)
                    .putString("familyId", fam)
                    .putString("rol", "supervisado")
                    .apply()
                _role.value = "supervisado"
                setFamily(fam)
                _message.value = "¡Dispositivo enlazado a la familia! Ya aparece en el panel del padre/madre."
            } catch (e: Exception) {
                _message.value = "No se pudo emparejar: ${e.message}"
            } finally {
                _busy.value = false
            }
        }
    }

    /** Actualiza devices/{deviceId}.ultimaConexion (apertura de la app). */
    fun touchDeviceConnection() {
        val deviceId = _deviceId.value ?: return
        if (auth.currentUser == null) return
        viewModelScope.launch {
            try {
                db.collection("devices").document(deviceId)
                    .update("ultimaConexion", FieldValue.serverTimestamp())
                    .await()
            } catch (_: Exception) {
                // Sin conexión o sin documento: se reintenta en la próxima apertura.
            }
        }
    }
}
