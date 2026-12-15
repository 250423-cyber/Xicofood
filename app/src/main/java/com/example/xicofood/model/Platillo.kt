package com.example.xicofood.model

data class Platillo(
    val id: Long = 0,
    val restauranteId: Long,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val disponible: Boolean = true
)
