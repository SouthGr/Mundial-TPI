package com.tupinc.mundialapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tupinc.mundialapp.data.ApiClient
import com.tupinc.mundialapp.data.CompraTicketRequest
import com.tupinc.mundialapp.data.Partido
import com.tupinc.mundialapp.data.SesionManager
import com.tupinc.mundialapp.data.mensajeDeError
import com.tupinc.mundialapp.formatearFecha
import kotlinx.coroutines.launch

private val UBICACIONES = listOf(
    "Platea Norte", "Platea Sur", "Platea Este", "Platea Oeste", "Campo VIP"
)

@Composable
fun PantallaDetalle(
    partido: Partido,
    sesion: SesionManager,
    onIrALogin: () -> Unit,
    onVerMisTickets: () -> Unit,
    onVolver: () -> Unit
) {
    var ubicacion by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var comprando by remember { mutableStateOf(false) }
    var compraExitosa by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = onVolver, contentPadding = PaddingValues(0.dp)) {
            Text("← Volver a partidos")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    "${partido.rival1} vs ${partido.rival2}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Spacer(Modifier.height(6.dp))
                Text("📅 ${formatearFecha(partido.fecha)}", color = Color(0xFF64748B))
                Text("🏟️ ${partido.estadio.nombre} — ${partido.estadio.ciudad}", color = Color(0xFF64748B))
                Text(
                    "🎟️ Disponibles: ${"%,d".format(partido.estadio.capacidad - partido.entradasVendidas)}",
                    color = Color(0xFF64748B)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        if (compraExitosa) {
            // Confirmación de compra
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5))
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("✅ ¡Compra confirmada!", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                    Text("$ubicacion — ${partido.rival1} vs ${partido.rival2}", color = Color(0xFF065F46))
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onVerMisTickets) { Text("Ver mis tickets") }
                }
            }
        } else {
            Text("Elegí tu ubicación", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E293B))
            Spacer(Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    UBICACIONES.forEach { opcion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(selected = ubicacion == opcion, onClick = { ubicacion = opcion })
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = ubicacion == opcion, onClick = { ubicacion = opcion })
                            Text(opcion, fontSize = 15.sp)
                        }
                    }
                }
            }

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Text(error!!, color = Color(0xFFDC2626), fontSize = 14.sp)
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    // La compra requiere sesión iniciada
                    if (!sesion.estaLogueado()) {
                        onIrALogin()
                        return@Button
                    }
                    error = null
                    comprando = true
                    scope.launch {
                        try {
                            ApiClient.api.comprarTicket(
                                CompraTicketRequest(partido.id, ubicacion!!)
                            )
                            compraExitosa = true
                        } catch (e: Exception) {
                            error = mensajeDeError(e)
                        } finally {
                            comprando = false
                        }
                    }
                },
                enabled = ubicacion != null && !comprando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (comprando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Confirmar compra", fontSize = 16.sp)
                }
            }

            if (!sesion.estaLogueado()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Necesitás iniciar sesión para comprar.",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
