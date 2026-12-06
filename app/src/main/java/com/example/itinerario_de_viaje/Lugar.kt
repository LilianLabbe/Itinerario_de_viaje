package com.example.itinerario_de_viaje

data class Lugar(
    val id: String,
    val nombre: String,
    val ciudad: String,
    var horas: Int,
    val descripcion: String = ""
)