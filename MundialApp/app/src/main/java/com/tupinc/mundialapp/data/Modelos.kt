package com.tupinc.mundialapp.data

// Modelos que espejan el JSON que devuelve la API

data class Estadio(
    val id: Int,
    val nombre: String,
    val ciudad: String,
    val capacidad: Int
)

data class Partido(
    val id: Int,
    val rival1: String,
    val rival2: String,
    val fecha: String,
    val estadio: Estadio,
    val entradasVendidas: Int
)

// ---- Autenticación ----

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String
)

data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String
)

data class AuthResponse(
    val token: String,
    val usuario: UsuarioDto
)

// Cuerpo de los errores que devuelve la API: { "mensaje": "..." }
data class ErrorResponse(
    val mensaje: String?
)

// ---- Tickets ----

data class CompraTicketRequest(
    val partidoId: Int,
    val ubicacion: String
)

// Sirve tanto para la respuesta de la compra como para el listado
// "mis tickets" (algunos campos solo vienen en el listado).
data class TicketDto(
    val id: Int,
    val partidoId: Int,
    val partido: String,
    val fechaPartido: String?,
    val estadio: String,
    val ciudad: String?,
    val ubicacion: String,
    val fechaCompra: String
)
