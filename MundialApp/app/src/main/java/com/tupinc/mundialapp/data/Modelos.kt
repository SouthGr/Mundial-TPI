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
