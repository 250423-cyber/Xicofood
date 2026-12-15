package com.example.xicofood.util

import com.example.xicofood.model.Platillo

data class CartItem(
    val platillo: Platillo,
    var cantidad: Int
)

object CarritoManager {

    private val items = mutableListOf<CartItem>()
    private var restauranteId: Long? = null

    fun agregarPlatillo(platillo: Platillo): Boolean {
        // Si hay items de otro restaurante, no permite mezclar
        if (items.isNotEmpty() && restauranteId != null && restauranteId != platillo.restauranteId) {
            return false // requiere limpiar primero
        }
        restauranteId = platillo.restauranteId
        val existente = items.find { it.platillo.id == platillo.id }
        if (existente != null) {
            existente.cantidad = (existente.cantidad + 1).coerceAtMost(99)
        } else {
            items.add(CartItem(platillo, 1))
        }
        return true
    }

    fun decrementarPlatillo(platilloId: Long) {
        val existente = items.find { it.platillo.id == platilloId }
        if (existente != null) {
            if (existente.cantidad > 1) {
                existente.cantidad -= 1
            } else {
                items.remove(existente)
            }
        }
        if (items.isEmpty()) {
            restauranteId = null
        }
    }

    fun eliminarPlatillo(platilloId: Long) {
        items.removeAll { it.platillo.id == platilloId }
        if (items.isEmpty()) {
            restauranteId = null
        }
    }

    fun limpiarCarrito() {
        items.clear()
        restauranteId = null
    }

    fun obtenerItems(): List<CartItem> = items.toList()

    fun obtenerRestauranteId(): Long? = restauranteId

    fun obtenerSubtotal(): Double {
        return items.sumOf { it.platillo.precio * it.cantidad }
    }

    fun contarTotalProductos(): Int {
        return items.sumOf { it.cantidad }
    }
}
