package com.example.xicofood.model

data class Usuario(
    val id: Long = 0,
    val nombre: String,
    val correo: String,
    val password: String,
    val telefono: String,
    val direccion: String,
    val rol: String // "CLIENTE", "VENDEDOR", "REPARTIDOR"
) {
    companion object {
        const val ROL_CLIENTE = "CLIENTE"
        const val ROL_VENDEDOR = "VENDEDOR"
        const val ROL_REPARTIDOR = "REPARTIDOR"
    }
}
