package com.example.xicofood.ui.adapter

import android.view.View
import android.widget.ImageView
import com.example.xicofood.R

internal fun fotoPlatillo(nombre: String): Int = when {
    nombre.startsWith("Café Americano", ignoreCase = true) -> R.drawable.foto_cafe
    nombre.startsWith("Pan de Dulce", ignoreCase = true) -> R.drawable.foto_pan
    nombre.startsWith("Capuchino", ignoreCase = true) -> R.drawable.foto_capuchino
    nombre.startsWith("Platillo Mole", ignoreCase = true) -> R.drawable.foto_mole
    nombre.startsWith("Picadas", ignoreCase = true) -> R.drawable.foto_picadas
    nombre.startsWith("Tamales", ignoreCase = true) -> R.drawable.foto_tamal
    nombre.startsWith("Hamburguesa", ignoreCase = true) -> R.drawable.foto_burger
    nombre.startsWith("Papas a la Francesa", ignoreCase = true) -> R.drawable.foto_papas
    nombre.startsWith("Malteada de Chocolate", ignoreCase = true) -> R.drawable.foto_malteada
    else -> 0
}

internal fun fotoRestaurante(categoria: String): Int = when {
    categoria.contains("cafetería", ignoreCase = true) -> R.drawable.foto_pan
    categoria.contains("típica", ignoreCase = true) -> R.drawable.foto_picadas
    categoria.contains("hamburguesas", ignoreCase = true) -> R.drawable.foto_burger
    else -> 0
}

internal fun ImageView.mostrarFoto(recurso: Int) {
    setImageResource(recurso)
    visibility = if (recurso == 0) View.GONE else View.VISIBLE
}
