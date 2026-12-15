package com.example.xicofood.model

data class Restaurante(
    val id: Long = 0,
    val vendedorId: Long,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val tiempoEntrega: String,
    val costoEnvio: Double,
    val verificado: Boolean = true,
    val direccion: String = ""
)
