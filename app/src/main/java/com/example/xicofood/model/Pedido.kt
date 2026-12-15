package com.example.xicofood.model

data class Pedido(
    val id: Long = 0,
    val clienteId: Long,
    val restauranteId: Long,
    val repartidorId: Long? = null,
    val total: Double,
    val estado: String, // "PENDIENTE", "PREPARANDO", "EN_CAMINO", "ENTREGADO"
    val direccionEntrega: String,
    val fecha: String,
    val metodoPago: String = METODO_EFECTIVO,
    val pagoCon: Double? = null
) {
    companion object {
        const val ESTADO_PENDIENTE = "PENDIENTE"
        const val ESTADO_PREPARANDO = "PREPARANDO"
        const val ESTADO_LISTO = "LISTO"
        const val ESTADO_CANCELADO = "CANCELADO"
        const val ESTADO_EN_CAMINO = "EN_CAMINO"
        const val ESTADO_ENTREGADO = "ENTREGADO"

        const val METODO_EFECTIVO = "EFECTIVO"
        const val METODO_TARJETA = "TARJETA"
    }
}
