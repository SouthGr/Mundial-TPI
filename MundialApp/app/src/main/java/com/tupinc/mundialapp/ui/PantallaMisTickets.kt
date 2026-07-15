package com.tupinc.mundialapp.ui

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
import com.tupinc.mundialapp.data.SesionManager
import com.tupinc.mundialapp.data.TicketDto
import com.tupinc.mundialapp.data.mensajeDeError
import com.tupinc.mundialapp.formatearFecha

@Composable
fun PantallaMisTickets(
    sesion: SesionManager,
    onVolver: () -> Unit
) {
    var tickets by remember { mutableStateOf<List<TicketDto>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            tickets = ApiClient.api.getTicketsDeUsuario(sesion.usuarioId)
        } catch (e: Exception) {
            error = mensajeDeError(e)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = onVolver, contentPadding = PaddingValues(0.dp)) {
            Text("← Volver a partidos")
        }
        Text("🎟️ Mis tickets", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        Spacer(Modifier.height(12.dp))

        when {
            error != null -> Text(error!!, color = Color(0xFFDC2626))

            tickets == null -> Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            tickets!!.isEmpty() -> Text(
                "Todavía no compraste ninguna entrada.",
                color = Color(0xFF64748B)
            )

            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tickets!!) { ticket ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ticket.partido, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("#${ticket.id}", color = Color(0xFF94A3B8), fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            if (ticket.fechaPartido != null) {
                                Text("📅 ${formatearFecha(ticket.fechaPartido)}", fontSize = 14.sp, color = Color(0xFF64748B))
                            }
                            Text(
                                "🏟️ ${ticket.estadio}${if (ticket.ciudad != null) " — ${ticket.ciudad}" else ""}",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            )
                            Text("📍 ${ticket.ubicacion}", fontSize = 14.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }
        }
    }
}
