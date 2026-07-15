package com.tupinc.mundialapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import com.tupinc.mundialapp.data.ApiClient
import com.tupinc.mundialapp.data.Partido
import com.tupinc.mundialapp.data.SesionManager
import com.tupinc.mundialapp.ui.LoginScreen
import com.tupinc.mundialapp.ui.PantallaDetalle
import com.tupinc.mundialapp.ui.PantallaMisTickets
import com.tupinc.mundialapp.ui.RegisterScreen
import java.text.SimpleDateFormat
import java.util.Locale

// Pantallas de la app (navegación simple por estado)
enum class Pantalla { Partidos, Login, Registro, Detalle, MisTickets }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sesion = SesionManager(this)
        ApiClient.inicializar(sesion)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF047857),      // verde esmeralda, como la web
                    surface = Color.White,
                    background = Color(0xFFF1F5F9)
                )
            ) {
                var pantalla by remember { mutableStateOf(Pantalla.Partidos) }
                var partidoSeleccionado by remember { mutableStateOf<Partido?>(null) }

                when (pantalla) {
                    Pantalla.Partidos -> PantallaPartidos(
                        sesion = sesion,
                        onIrALogin = { pantalla = Pantalla.Login },
                        onIrAMisTickets = { pantalla = Pantalla.MisTickets },
                        onVerPartido = { partido ->
                            partidoSeleccionado = partido
                            pantalla = Pantalla.Detalle
                        }
                    )

                    Pantalla.Login -> LoginScreen(
                        sesion = sesion,
                        onLoginExitoso = {
                            // Si venía de un partido, vuelve al detalle para terminar la compra
                            pantalla = if (partidoSeleccionado != null) Pantalla.Detalle else Pantalla.Partidos
                        },
                        onIrARegistro = { pantalla = Pantalla.Registro },
                        onVolver = { pantalla = Pantalla.Partidos }
                    )

                    Pantalla.Registro -> RegisterScreen(
                        sesion = sesion,
                        onRegistroExitoso = {
                            pantalla = if (partidoSeleccionado != null) Pantalla.Detalle else Pantalla.Partidos
                        },
                        onIrALogin = { pantalla = Pantalla.Login },
                        onVolver = { pantalla = Pantalla.Partidos }
                    )

                    Pantalla.Detalle -> PantallaDetalle(
                        partido = partidoSeleccionado!!,
                        sesion = sesion,
                        onIrALogin = { pantalla = Pantalla.Login },
                        onVerMisTickets = { pantalla = Pantalla.MisTickets },
                        onVolver = {
                            partidoSeleccionado = null
                            pantalla = Pantalla.Partidos
                        }
                    )

                    Pantalla.MisTickets -> PantallaMisTickets(
                        sesion = sesion,
                        onVolver = {
                            partidoSeleccionado = null
                            pantalla = Pantalla.Partidos
                        }
                    )
                }
            }
        }
    }
}

// Estados posibles de la carga de datos
sealed interface EstadoPartidos {
    object Cargando : EstadoPartidos
    data class Exito(val partidos: List<Partido>) : EstadoPartidos
    data class Error(val mensaje: String) : EstadoPartidos
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPartidos(
    sesion: SesionManager,
    onIrALogin: () -> Unit,
    onIrAMisTickets: () -> Unit,
    onVerPartido: (Partido) -> Unit
) {
    var estado by remember { mutableStateOf<EstadoPartidos>(EstadoPartidos.Cargando) }
    var recargar by remember { mutableStateOf(0) }
    // Estado de sesión reactivo, para que la barra se actualice al cerrar sesión
    var logueado by remember { mutableStateOf(sesion.estaLogueado()) }

    // Carga los partidos al abrir la pantalla (y al reintentar)
    LaunchedEffect(recargar) {
        estado = EstadoPartidos.Cargando
        estado = try {
            EstadoPartidos.Exito(ApiClient.api.getPartidos())
        } catch (e: Exception) {
            EstadoPartidos.Error("No se pudo conectar con el servidor.\n¿Está corriendo la API?")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("⚽ Mundial FIFA 2026", fontWeight = FontWeight.Bold)
                        Text(
                            "Partidos programados",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    if (logueado) {
                        TextButton(onClick = onIrAMisTickets) {
                            Text("Mis tickets", color = Color.White)
                        }
                        Text(
                            "👤 ${sesion.usuarioNombre ?: ""}",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        TextButton(onClick = {
                            sesion.cerrarSesion()
                            logueado = false
                        }) {
                            Text("Salir", color = Color.White)
                        }
                    } else {
                        TextButton(onClick = onIrALogin) {
                            Text("Ingresar", color = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val e = estado) {
                is EstadoPartidos.Cargando -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                is EstadoPartidos.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(e.mensaje, color = Color(0xFFDC2626))
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { recargar++ }) {
                            Text("Reintentar")
                        }
                    }
                }

                is EstadoPartidos.Exito -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(e.partidos) { partido ->
                            TarjetaPartido(partido, onClick = { onVerPartido(partido) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPartido(partido: Partido, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "${partido.rival1} vs ${partido.rival2}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Spacer(Modifier.height(6.dp))
            Text("📅 ${formatearFecha(partido.fecha)}", fontSize = 14.sp, color = Color(0xFF64748B))
            Text(
                "🏟️ ${partido.estadio.nombre} — ${partido.estadio.ciudad}",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )
            Text(
                "🎟️ Capacidad: ${"%,d".format(partido.estadio.capacidad)} · Vendidas: ${partido.entradasVendidas}",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Tocá para ver detalle y comprar →",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// La API devuelve fechas tipo "2026-06-11T20:00:00"; se muestran como "11/06/2026 20:00"
fun formatearFecha(fechaIso: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        formato.format(parser.parse(fechaIso)!!)
    } catch (e: Exception) {
        fechaIso
    }
}
