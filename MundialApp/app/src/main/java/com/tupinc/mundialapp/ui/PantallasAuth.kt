package com.tupinc.mundialapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tupinc.mundialapp.data.ApiClient
import com.tupinc.mundialapp.data.LoginRequest
import com.tupinc.mundialapp.data.RegistroRequest
import com.tupinc.mundialapp.data.SesionManager
import com.tupinc.mundialapp.data.mensajeDeError
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    sesion: SesionManager,
    onLoginExitoso: () -> Unit,
    onIrARegistro: () -> Unit,
    onVolver: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    FormularioAuth(
        titulo = "Iniciar sesión",
        subtitulo = "Ingresá para comprar tus entradas",
        textoBoton = "Ingresar",
        textoAlternativa = "¿No tenés cuenta? Registrate",
        error = error,
        cargando = cargando,
        onVolver = onVolver,
        onAlternativa = onIrARegistro,
        camposExtra = null,
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        onEnviar = {
            error = null
            cargando = true
            scope.launch {
                try {
                    val respuesta = ApiClient.api.login(LoginRequest(email.trim(), password))
                    sesion.guardarSesion(respuesta.token, respuesta.usuario)
                    onLoginExitoso()
                } catch (e: Exception) {
                    error = mensajeDeError(e)
                } finally {
                    cargando = false
                }
            }
        }
    )
}

@Composable
fun RegisterScreen(
    sesion: SesionManager,
    onRegistroExitoso: () -> Unit,
    onIrALogin: () -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    FormularioAuth(
        titulo = "Crear cuenta",
        subtitulo = "Registrate para comprar entradas",
        textoBoton = "Registrarme",
        textoAlternativa = "¿Ya tenés cuenta? Iniciá sesión",
        error = error,
        cargando = cargando,
        onVolver = onVolver,
        onAlternativa = onIrALogin,
        camposExtra = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        },
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        onEnviar = {
            error = null
            cargando = true
            scope.launch {
                try {
                    val respuesta = ApiClient.api.registrar(
                        RegistroRequest(nombre.trim(), email.trim(), password)
                    )
                    sesion.guardarSesion(respuesta.token, respuesta.usuario)
                    onRegistroExitoso()
                } catch (e: Exception) {
                    error = mensajeDeError(e)
                } finally {
                    cargando = false
                }
            }
        }
    )
}

// Estructura compartida por las pantallas de login y registro
@Composable
private fun FormularioAuth(
    titulo: String,
    subtitulo: String,
    textoBoton: String,
    textoAlternativa: String,
    error: String?,
    cargando: Boolean,
    onVolver: () -> Unit,
    onAlternativa: () -> Unit,
    camposExtra: (@Composable () -> Unit)?,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onEnviar: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(24.dp)) {
                TextButton(onClick = onVolver, contentPadding = PaddingValues(0.dp)) {
                    Text("← Volver a partidos")
                }
                Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                Text(subtitulo, fontSize = 14.sp, color = Color(0xFF64748B))
                Spacer(Modifier.height(20.dp))

                camposExtra?.invoke()

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(error, color = Color(0xFFDC2626), fontSize = 14.sp)
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onEnviar,
                    enabled = !cargando && email.isNotBlank() && password.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(textoBoton, fontSize = 16.sp)
                    }
                }

                Spacer(Modifier.height(8.dp))

                TextButton(onClick = onAlternativa, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(textoAlternativa)
                }
            }
        }
    }
}
