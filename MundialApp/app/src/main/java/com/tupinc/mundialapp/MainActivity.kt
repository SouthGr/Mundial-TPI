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
import com.tupinc.mundialapp.data.ApiClient
import com.tupinc.mundialapp.data.Partido
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF047857),      // verde esmeralda, como la web
                    surface = Color.White,
                    background = Color(0xFFF1F5F9)
                )
            ) {
                PantallaPartidos()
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
fun PantallaPartidos() {
    var estado by remember { mutableStateOf<EstadoPartidos>(EstadoPartidos.Cargando) }
    var recargar by remember { mutableStateOf(0) }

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
                            TarjetaPartido(partido)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPartido(partido: Partido) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
