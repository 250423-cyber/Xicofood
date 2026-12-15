package com.example.xicofood.model

data class DetallePedido(
    val id: Long = 0,
    val pedidoId: Long,
    val platilloId: Long,
    val cantidad: Int,
    val subtotal: Double,
    val nombrePlatillo: String = ""
)
