package com.tupinc.mundialapp.data

import android.content.Context
import android.content.SharedPreferences

// Guarda el token JWT y los datos del usuario en SharedPreferences
// para mantener la sesión iniciada entre aperturas de la app.
class SesionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("sesion_mundial", Context.MODE_PRIVATE)

    fun guardarSesion(token: String, usuario: UsuarioDto) {
        prefs.edit()
            .putString("token", token)
            .putInt("usuario_id", usuario.id)
            .putString("usuario_nombre", usuario.nombre)
            .putString("usuario_rol", usuario.rol)
            .apply()
    }

    val token: String? get() = prefs.getString("token", null)
    val usuarioId: Int get() = prefs.getInt("usuario_id", -1)
    val usuarioNombre: String? get() = prefs.getString("usuario_nombre", null)

    fun estaLogueado(): Boolean = token != null

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }
}
