package com.lmproduce.lmfamilycontrol.dpc

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Receptor de administración de dispositivo (DPC).
 *
 * Es el componente oficial que Android exige para que una app pueda ser
 * Device Owner o Profile Owner. Por sí solo NO da poderes: el
 * aprovisionamiento se hace fuera de la app (QR de aprovisionamiento o adb
 * en un dispositivo supervisado recién restablecido de fábrica).
 *
 * Cuando la app SÍ es Device/Profile Owner, el bloqueo real de aplicaciones
 * se implementa en [SupervisionManager] con DevicePolicyManager
 * (setApplicationHidden / setPackagesSuspended). Sin ese estado, la app no
 * bloquea nada y la interfaz lo dice claramente.
 */
class LmDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "Administración de dispositivo ACTIVADA en este equipo.")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.i(TAG, "Administración de dispositivo DESACTIVADA en este equipo.")
    }

    override fun onPasswordChanged(context: Context, intent: Intent) {
        super.onPasswordChanged(context, intent)
        Log.i(TAG, "La contraseña del dispositivo cambió.")
    }

    private companion object {
        const val TAG = "LmFamilyDPC"
    }
}
